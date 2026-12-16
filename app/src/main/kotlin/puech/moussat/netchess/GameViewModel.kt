package puech.moussat.netchess

import android.app.Application
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import chess.engine.Color
import chess.engine.Game
import chess.engine.GameStatus
import chess.engine.Level
import chess.engine.Move
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Mode(val label: String) { TWO_PLAYER("Two players"), VS_COMPUTER("Vs computer") }

enum class TimeControl(val label: String, val baseSec: Int, val incSec: Int) {
    NONE("No clock", 0, 0),
    BLITZ_3_2("3 + 2", 180, 2),
    BLITZ_5("5 + 0", 300, 0),
    RAPID_10("10 + 0", 600, 0),
    RAPID_15_10("15 + 10", 900, 10),
    CLASSIC_30("30 + 0", 1800, 0);

    val enabled: Boolean get() = baseSec > 0
}

data class GameSettings(
    val mode: Mode = Mode.VS_COMPUTER,
    /** The side the human plays in [Mode.VS_COMPUTER]. */
    val humanColor: Color = Color.WHITE,
    val level: Level = Level.CASUAL,
    val timeControl: TimeControl = TimeControl.NONE,
)

data class GameResult(val winner: Color?, val reason: String) {
    val title: String
        get() = when (winner) {
            Color.WHITE -> "White wins"
            Color.BLACK -> "Black wins"
            null -> "Draw"
        }
}

/** Everything the board and panels need, rebuilt after each change (clocks are kept separate). */
data class UiState(
    val position: Position,
    val lastMove: Move?,
    val status: GameStatus,
    val selected: Int?,
    val targets: Set<Int>,
    val checkSquare: Int?,
    val san: List<String>,
    val thinking: Boolean,
    val flipped: Boolean,
    val promotion: Pair<Int, Int>?,
    val result: GameResult?,
    val showResult: Boolean,
    val capturedByWhite: List<PieceType>,
    val capturedByBlack: List<PieceType>,
    /** Material balance in pawns; positive favours White. */
    val balance: Int,
    val canUndo: Boolean,
    val settings: GameSettings,
)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("chess", Context.MODE_PRIVATE)

    private var game = Game()
    private var settings = GameSettings()
    private var selected: Int? = null
    private var manualFlip = false
    private var promotion: Pair<Int, Int>? = null
    private var override: GameResult? = null
    private var resultDismissed = false
    private var aiJob: Job? = null
    private var clockRunning = false
    private var lastTick = 0L

    var whiteMs by mutableLongStateOf(0L); private set
    var blackMs by mutableLongStateOf(0L); private set
    var ui by mutableStateOf(buildUi()); private set

    init {
        restore()
        refresh()
        viewModelScope.launch { tickLoop() }
        maybeAiMove()
    }

    // ---------- user actions ----------

    fun onSquareTapped(sq: Int) {
        val s = ui
        if (s.thinking || s.result != null || s.promotion != null) return
        if (!isHumanTurn()) return
        val from = selected
        if (from != null) {
            val moves = game.legalMovesFrom(from).filter { it.to == sq }
            if (moves.isNotEmpty()) {
                if (moves.size > 1 && moves.any { it.promotion != null }) {
                    promotion = from to sq
                    refresh()
                } else {
                    selected = null
                    commit(moves[0])
                }
                return
            }
        }
        selected = if (game.legalMovesFrom(sq).isNotEmpty() && sq != from) sq else null
        refresh()
    }

    fun choosePromotion(type: PieceType) {
        val p = promotion ?: return
        promotion = null
        selected = null
        commit(Move(p.first, p.second, type))
    }

    fun cancelPromotion() {
        promotion = null
        refresh()
    }

    fun newGame(newSettings: GameSettings) {
        aiJob?.cancel()
        aiJob = null
        settings = newSettings
        game = Game()
        selected = null
        promotion = null
        override = null
        resultDismissed = false
        manualFlip = false
        whiteMs = newSettings.timeControl.baseSec * 1000L
        blackMs = whiteMs
        save()
        refresh()
        maybeAiMove()
    }

    fun undo() {
        if (game.moves.isEmpty()) return
        aiJob?.cancel()
        aiJob = null
        override = null
        resultDismissed = false
        selected = null
        promotion = null
        game.undo()
        if (settings.mode == Mode.VS_COMPUTER && game.turn != settings.humanColor) game.undo()
        save()
        refresh()
        maybeAiMove()
    }

    fun flipBoard() {
        manualFlip = !manualFlip
        save()
        refresh()
    }

    fun resign() {
        if (override != null || game.status().isOver) return
        val loser = if (settings.mode == Mode.VS_COMPUTER) settings.humanColor else game.turn
        aiJob?.cancel()
        aiJob = null
        override = GameResult(loser.opposite, "resignation")
        resultDismissed = false
        save()
        refresh()
    }

    fun dismissResult() {
        resultDismissed = true
        refresh()
    }

    fun currentSettings(): GameSettings = settings

    // ---------- clock lifecycle ----------

    fun resumeClock() {
        clockRunning = true
        lastTick = SystemClock.elapsedRealtime()
    }

    fun pauseClock() {
        clockRunning = false
        save()
    }

    private suspend fun tickLoop() {
        while (true) {
            delay(100)
            val now = SystemClock.elapsedRealtime()
            val dt = now - lastTick
            lastTick = now
            if (!clockRunning || !settings.timeControl.enabled) continue
            if (override != null || game.status().isOver) continue
            if (game.moves.size < 2) continue // the clock starts once both sides have moved
            if (game.turn == Color.WHITE) whiteMs = (whiteMs - dt).coerceAtLeast(0) else blackMs = (blackMs - dt).coerceAtLeast(0)
            if (whiteMs == 0L || blackMs == 0L) {
                val loser = if (whiteMs == 0L) Color.WHITE else Color.BLACK
                aiJob?.cancel()
                aiJob = null
                override = GameResult(loser.opposite, "time out")
                resultDismissed = false
                save()
                refresh()
            }
        }
    }

    // ---------- internals ----------

    private fun isHumanTurn() = settings.mode == Mode.TWO_PLAYER || game.turn == settings.humanColor

    private fun commit(move: Move) {
        val mover = game.turn
        if (!game.play(move)) {
            refresh()
            return
        }
        // increment is awarded once the clock is running for that side
        if (settings.timeControl.incSec > 0 && game.moves.size > 2) {
            val inc = settings.timeControl.incSec * 1000L
            if (mover == Color.WHITE) whiteMs += inc else blackMs += inc
        }
        resultDismissed = false
        save()
        refresh()
        maybeAiMove()
    }

    private fun maybeAiMove() {
        if (settings.mode != Mode.VS_COMPUTER || override != null) return
        if (game.status().isOver || game.turn == settings.humanColor || aiJob != null) return
        val position = game.position
        val plies = game.moves.size
        val level = settings.level
        aiJob = viewModelScope.launch {
            refresh() // shows the "thinking" indicator
            val started = SystemClock.elapsedRealtime()
            val move = withContext(Dispatchers.Default) { level.searcher().bestMove(position) }
            val wait = 350 - (SystemClock.elapsedRealtime() - started)
            if (wait > 0) delay(wait)
            aiJob = null
            if (move != null && game.moves.size == plies && override == null) commit(move) else refresh()
        }
        refresh()
    }

    private fun boardFlipped(): Boolean {
        val base = settings.mode == Mode.VS_COMPUTER && settings.humanColor == Color.BLACK
        return base != manualFlip
    }

    private fun gameResult(): GameResult? {
        override?.let { return it }
        return when (game.status()) {
            GameStatus.CHECKMATE -> GameResult(game.turn.opposite, "checkmate")
            GameStatus.STALEMATE -> GameResult(null, "stalemate")
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> GameResult(null, "insufficient material")
            GameStatus.DRAW_FIFTY_MOVES -> GameResult(null, "fifty-move rule")
            GameStatus.DRAW_REPETITION -> GameResult(null, "threefold repetition")
            else -> null
        }
    }

    private fun refresh() {
        ui = buildUi()
    }

    private fun buildUi(): UiState {
        val pos = game.position
        val status = game.status()
        val result = gameResult()
        val targets = selected?.let { s -> game.legalMovesFrom(s).map { it.to }.toSet() } ?: emptySet()
        return UiState(
            position = pos,
            lastMove = game.lastMove,
            status = status,
            selected = selected,
            targets = targets,
            checkSquare = if (status == GameStatus.CHECK || status == GameStatus.CHECKMATE) pos.kingSquare(pos.turn) else null,
            san = game.san.toList(),
            thinking = aiJob != null,
            flipped = boardFlipped(),
            promotion = promotion,
            result = result,
            showResult = result != null && !resultDismissed,
            capturedByWhite = game.capturedBy(Color.WHITE),
            capturedByBlack = game.capturedBy(Color.BLACK),
            balance = game.materialBalance() / 100,
            canUndo = game.moves.isNotEmpty(),
            settings = settings,
        )
    }

    // ---------- persistence ----------

    private fun save() {
        prefs.edit()
            .putString("moves", game.serializeMoves())
            .putString("mode", settings.mode.name)
            .putString("color", settings.humanColor.name)
            .putString("level", settings.level.name)
            .putString("tc", settings.timeControl.name)
            .putLong("whiteMs", whiteMs)
            .putLong("blackMs", blackMs)
            .putBoolean("manualFlip", manualFlip)
            .putString("overrideWinner", override?.winner?.name ?: "")
            .putString("overrideReason", override?.reason ?: "")
            .apply()
    }

    private fun restore() {
        fun <T> parse(key: String, f: (String) -> T): T? = prefs.getString(key, null)?.let { runCatching { f(it) }.getOrNull() }
        settings = GameSettings(
            mode = parse("mode") { Mode.valueOf(it) } ?: Mode.VS_COMPUTER,
            humanColor = parse("color") { Color.valueOf(it) } ?: Color.WHITE,
            level = parse("level") { Level.valueOf(it) } ?: Level.CASUAL,
            timeControl = parse("tc") { TimeControl.valueOf(it) } ?: TimeControl.NONE,
        )
        game = Game.fromMoves(prefs.getString("moves", "") ?: "")
        whiteMs = prefs.getLong("whiteMs", settings.timeControl.baseSec * 1000L)
        blackMs = prefs.getLong("blackMs", settings.timeControl.baseSec * 1000L)
        manualFlip = prefs.getBoolean("manualFlip", false)
        val reason = prefs.getString("overrideReason", "") ?: ""
        if (reason.isNotEmpty()) {
            val w = prefs.getString("overrideWinner", "") ?: ""
            override = GameResult(if (w.isEmpty()) null else Color.valueOf(w), reason)
            resultDismissed = true
        }
    }
}

fun squareLabel(sq: Int) = Sq.name(sq)
