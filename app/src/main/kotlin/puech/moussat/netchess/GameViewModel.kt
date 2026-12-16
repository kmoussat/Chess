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
import chess.engine.MateSolver
import chess.engine.Move
import chess.engine.PieceType
import chess.engine.Pgn
import chess.engine.Position
import chess.engine.Puzzle
import chess.engine.Searcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Mode(val label: String) { TWO_PLAYER("Two players"), VS_COMPUTER("Vs computer"), PUZZLE("Puzzles") }

enum class PuzzleKind(val label: String) { DAILY("Daily puzzle"), MATE1("Mate in 1"), MATE2("Mate in 2") }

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
    /** The side the human plays in [Mode.VS_COMPUTER] and [Mode.PUZZLE]. */
    val humanColor: Color = Color.WHITE,
    val level: Level = Level.CASUAL,
    val timeControl: TimeControl = TimeControl.NONE,
    val puzzleKind: PuzzleKind = PuzzleKind.DAILY,
)

data class GameResult(val winner: Color?, val reason: String) {
    val title: String
        get() = when {
            reason == "puzzle solved" -> "Puzzle solved!"
            winner == Color.WHITE -> "White wins"
            winner == Color.BLACK -> "Black wins"
            else -> "Draw"
        }
    val pgn: String get() = when (winner) { Color.WHITE -> "1-0"; Color.BLACK -> "0-1"; null -> "1/2-1/2" }
}

enum class EventKind { MOVE, CAPTURE, CASTLE, CHECK, END, WRONG }

/** Fired for every live move so the screen can animate it and play a sound. */
data class MoveEvent(val serial: Int, val kind: EventKind, val move: Move?, val animate: Boolean)

data class ReviewEntry(val ply: Int, val san: String, val mover: Color, val lossCp: Int, val label: String, val evalAfter: Int)

data class ReviewState(
    val running: Boolean,
    val progress: Float,
    val entries: List<ReviewEntry>,
    val evals: List<Int>,
)

data class HistoryEntry(
    val time: Long,
    val mode: Mode,
    val level: Level?,
    val humanColor: Color,
    val winner: Color?,
    val reason: String,
    val moves: String,
) {
    val plies: Int get() = if (moves.isBlank()) 0 else moves.trim().split(' ').size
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
    val viewPly: Int?,
    val totalPlies: Int,
    val hint: Move?,
    val evalCp: Int?,
    val opening: String?,
    val notice: String?,
    val puzzleMateIn: Int?,
    val drawOfferPending: Boolean,
    val puzzleSolvedCount: Int,
) {
    val viewing: Boolean get() = viewPly != null
}

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("chess", Context.MODE_PRIVATE)
    private val historyFile = File(app.filesDir, "history.tsv")
    private val puzzles: List<Puzzle> by lazy {
        runCatching { Puzzle.parseAll(app.assets.open("puzzles.txt").bufferedReader().readText()) }.getOrDefault(emptyList())
    }

    private var game = Game()
    private var settings = GameSettings()
    private var selected: Int? = null
    private var manualFlip = false
    private var promotion: Pair<Int, Int>? = null
    private var override: GameResult? = null
    private var resultDismissed = false
    private var recorded = false
    private var aiJob: Job? = null
    private var hintJob: Job? = null
    private var evalJob: Job? = null
    private var reviewJob: Job? = null
    private var noticeJob: Job? = null
    private var puzzle: Puzzle? = null
    private var viewPly: Int? = null
    private var hint: Move? = null
    private var hintAtPly = -1
    private var evalFor: String? = null
    private var evalCp: Int? = null
    private var notice: String? = null
    private var drawOffer = false
    private var clockRunning = false
    private var lastTick = 0L
    private var serial = 0

    var whiteMs by mutableLongStateOf(0L); private set
    var blackMs by mutableLongStateOf(0L); private set
    var look by mutableStateOf(AppSettings.load(prefs)); private set
    var event by mutableStateOf<MoveEvent?>(null); private set
    var review by mutableStateOf<ReviewState?>(null); private set
    var ui by mutableStateOf(buildUi()); private set

    init {
        restore()
        refresh()
        viewModelScope.launch { tickLoop() }
        maybeAiMove()
        maybeEval()
    }

    // ---------- app settings ----------

    fun updateApp(transform: (AppSettings) -> AppSettings) {
        look = transform(look)
        val e = prefs.edit()
        look.save(e)
        e.apply()
        maybeEval()
        refresh()
    }

    // ---------- user actions ----------

    fun onSquareTapped(sq: Int) {
        val s = ui
        if (!canInteract(s)) return
        val from = selected
        if (from != null) {
            val moves = game.legalMovesFrom(from).filter { it.to == sq }
            if (moves.isNotEmpty()) {
                moveChosen(from, sq, moves)
                return
            }
        }
        selected = if (game.legalMovesFrom(sq).isNotEmpty() && sq != from) sq else null
        refresh()
    }

    /** Called when a drag starts on [sq]; returns true if that piece can be dragged. */
    fun onDragStart(sq: Int): Boolean {
        if (!canInteract(ui)) return false
        if (game.legalMovesFrom(sq).isEmpty()) return false
        selected = sq
        refresh()
        return true
    }

    fun onDrop(from: Int, to: Int) {
        if (!canInteract(ui)) return
        val moves = game.legalMovesFrom(from).filter { it.to == to }
        if (moves.isNotEmpty() && from != to) moveChosen(from, to, moves) else {
            selected = from
            refresh()
        }
    }

    private fun canInteract(s: UiState) =
        !(s.thinking || s.result != null || s.promotion != null || s.viewing || s.drawOfferPending) && isHumanTurn()

    private fun moveChosen(from: Int, to: Int, moves: List<Move>) {
        if (moves.size > 1 && moves.any { it.promotion != null }) {
            promotion = from to to
            refresh()
        } else {
            selected = null
            playHuman(moves[0])
        }
    }

    fun choosePromotion(type: PieceType) {
        val p = promotion ?: return
        promotion = null
        selected = null
        playHuman(Move(p.first, p.second, type))
    }

    fun cancelPromotion() {
        promotion = null
        refresh()
    }

    private fun playHuman(move: Move) {
        if (settings.mode == Mode.PUZZLE) puzzleMove(move) else commit(move)
    }

    fun newGame(newSettings: GameSettings) {
        if (newSettings.mode == Mode.PUZZLE) {
            startPuzzle(newSettings)
            return
        }
        resetSession(newSettings, Game())
        puzzle = null
        whiteMs = newSettings.timeControl.baseSec * 1000L
        blackMs = whiteMs
        save()
        refresh()
        maybeAiMove()
    }

    fun nextPuzzle() = startPuzzle(settings.copy(mode = Mode.PUZZLE))

    private fun startPuzzle(s: GameSettings) {
        val pool = when (s.puzzleKind) {
            PuzzleKind.DAILY -> puzzles
            PuzzleKind.MATE1 -> puzzles.filter { it.mateIn == 1 }
            PuzzleKind.MATE2 -> puzzles.filter { it.mateIn == 2 }
        }
        if (pool.isEmpty()) {
            showNotice("No puzzles available")
            return
        }
        val solved = solvedIds()
        val p = if (s.puzzleKind == PuzzleKind.DAILY) {
            pool[((System.currentTimeMillis() / 86_400_000L) % pool.size).toInt()]
        } else {
            (pool.filter { it.id !in solved }.ifEmpty { pool }).random()
        }
        loadPuzzle(p, s)
    }

    private fun loadPuzzle(p: Puzzle, s: GameSettings) {
        puzzle = p
        val pos = p.position
        val ns = s.copy(mode = Mode.PUZZLE, humanColor = pos.turn, timeControl = TimeControl.NONE)
        resetSession(ns, Game(pos))
        save()
        refresh()
    }

    private fun resetSession(newSettings: GameSettings, newGame: Game) {
        cancelJobs()
        settings = newSettings
        game = newGame
        selected = null
        promotion = null
        override = null
        resultDismissed = false
        manualFlip = false
        viewPly = null
        hint = null
        drawOffer = false
        recorded = false
        review = null
        evalCp = null
        evalFor = null
        event = null
        maybeEval()
    }

    private fun cancelJobs() {
        aiJob?.cancel(); aiJob = null
        hintJob?.cancel(); hintJob = null
        reviewJob?.cancel(); reviewJob = null
    }

    fun undo() {
        if (game.moves.isEmpty()) return
        cancelJobs()
        viewPly = null
        override = null
        resultDismissed = false
        recorded = false
        selected = null
        promotion = null
        hint = null
        drawOffer = false
        game.undo()
        val oneSided = settings.mode != Mode.TWO_PLAYER
        if (oneSided && game.moves.isNotEmpty() && game.turn != settings.humanColor) game.undo()
        event = null
        save()
        refresh()
        maybeAiMove()
        maybeEval()
    }

    fun flipBoard() {
        manualFlip = !manualFlip
        save()
        refresh()
    }

    fun resign() {
        if (override != null || game.status().isOver) return
        val loser = if (settings.mode == Mode.TWO_PLAYER) game.turn else settings.humanColor
        cancelJobs()
        endWith(GameResult(loser.opposite, "resignation"))
    }

    private fun endWith(r: GameResult) {
        override = r
        resultDismissed = false
        event = MoveEvent(++serial, EventKind.END, null, false)
        save()
        refresh()
    }

    fun dismissResult() {
        resultDismissed = true
        refresh()
    }

    fun currentSettings(): GameSettings = settings

    // ---------- draw offers ----------

    fun offerDraw() {
        if (ui.result != null || game.moves.isEmpty() || settings.mode == Mode.PUZZLE) return
        if (settings.mode == Mode.TWO_PLAYER) {
            drawOffer = true
            refresh()
            return
        }
        val pos = game.position
        val computer = settings.humanColor.opposite
        viewModelScope.launch {
            val white = withContext(Dispatchers.Default) { Searcher(3, 1200).scoreForWhite(pos) }
            val computerScore = if (computer == Color.WHITE) white else -white
            if (computerScore <= 40) endWith(GameResult(null, "agreement"))
            else showNotice("The computer declined the draw")
        }
    }

    fun answerDraw(accept: Boolean) {
        drawOffer = false
        if (accept) endWith(GameResult(null, "agreement")) else {
            showNotice("Draw declined")
            refresh()
        }
    }

    // ---------- replay ----------

    fun viewAt(ply: Int) {
        val total = game.moves.size
        viewPly = if (ply >= total) null else ply.coerceAtLeast(0)
        selected = null
        promotion = null
        refresh()
        maybeEval()
    }

    fun stepView(delta: Int) {
        val cur = viewPly ?: game.moves.size
        viewAt(cur + delta)
    }

    // ---------- hints ----------

    fun requestHint() {
        if (ui.result != null || ui.viewing || ui.thinking || !isHumanTurn() || hintJob != null) return
        val pos = game.position
        if (settings.mode == Mode.PUZZLE) {
            val p = puzzle ?: return
            val remaining = p.mateIn - game.moves.size / 2
            val m = MateSolver.mateMoves(pos, remaining).firstOrNull()
            hint = m
            hintAtPly = game.moves.size
            refresh()
            return
        }
        showNotice("Thinking…")
        hintJob = viewModelScope.launch {
            val m = withContext(Dispatchers.Default) { Searcher(5, 2500).bestMove(pos) }
            hintJob = null
            if (game.position === pos) {
                hint = m
                hintAtPly = game.moves.size
            }
            notice = null
            refresh()
        }
    }

    // ---------- analysis ----------

    private fun maybeEval() {
        if (!look.evalBar) {
            evalCp = null
            evalFor = null
            return
        }
        val pos = displayPosition()
        val key = pos.toFen()
        if (evalFor == key && evalCp != null) return
        evalJob?.cancel()
        evalJob = viewModelScope.launch {
            val cp = withContext(Dispatchers.Default) { Searcher(3, 700).scoreForWhite(pos) }
            evalFor = key
            evalCp = cp
            refresh()
        }
    }

    fun startReview() {
        if (game.moves.isEmpty()) return
        val g = Game.fromMoves(game.serializeMoves(), game.startPosition)
        reviewJob?.cancel()
        review = ReviewState(true, 0f, emptyList(), emptyList())
        reviewJob = viewModelScope.launch {
            val positions = (0..g.moves.size).map { g.positionAt(it) }
            val deep = Searcher(3, 450)
            val shallow = Searcher(2, 300)
            val evals = ArrayList<Int>()      // depth 3, White's point of view, for every position
            val after = ArrayList<Int>()      // depth 2 for positions 1..n (the position after each move)
            for ((i, p) in positions.withIndex()) {
                val (d3, d2) = withContext(Dispatchers.Default) {
                    deep.scoreForWhite(p) to (if (i > 0) shallow.scoreForWhite(p) else 0)
                }
                evals.add(d3.coerceIn(-1500, 1500))
                if (i > 0) after.add(d2.coerceIn(-1500, 1500))
                review = ReviewState(true, (i + 1f) / positions.size, emptyList(), evals.toList())
            }
            // Compare equal total depth: the best the mover had (depth 3 before the move) against the
            // value of the position reached (depth 2 after it), so horizon parity does not skew the loss.
            val entries = g.moves.indices.map { i ->
                val mover = g.positionAt(i).turn
                val sign = if (mover == Color.WHITE) 1 else -1
                val before = evals[i] * sign
                val reached = after[i] * sign
                var loss = (before - reached - 30).coerceAtLeast(0)
                if (before >= 900 && reached >= 900) loss = 0
                val label = when {
                    loss >= 350 -> "??"
                    loss >= 200 -> "?"
                    loss >= 120 -> "?!"
                    else -> ""
                }
                ReviewEntry(i + 1, g.san[i], mover, loss, label, evals[i + 1])
            }
            review = ReviewState(false, 1f, entries, evals)
        }
    }

    fun closeReview() {
        reviewJob?.cancel()
        review = null
    }

    // ---------- PGN / FEN / history ----------

    fun pgnText(): String {
        val vs = settings.mode == Mode.VS_COMPUTER
        val human = "Player"
        val computer = "Computer (${settings.level.label})"
        val white = if (vs && settings.humanColor == Color.BLACK) computer else if (vs) human else "White"
        val black = if (vs && settings.humanColor == Color.WHITE) computer else if (vs) human else "Black"
        val date = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
        return Pgn.export(game, white, black, gameResult()?.pgn ?: "*", date = date)
    }

    fun fenText(): String = displayPosition().toFen()

    fun importText(text: String): Boolean {
        val g = Pgn.parse(text) ?: return false
        resetSession(GameSettings(Mode.TWO_PLAYER, Color.WHITE, settings.level, TimeControl.NONE), g)
        puzzle = null
        whiteMs = 0; blackMs = 0
        save()
        refresh()
        return true
    }

    fun history(): List<HistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return historyFile.readLines().mapNotNull { line ->
            runCatching {
                val f = line.split('\t')
                HistoryEntry(
                    f[0].toLong(), Mode.valueOf(f[1]), f[2].takeIf { it.isNotEmpty() }?.let { Level.valueOf(it) },
                    Color.valueOf(f[3]), f[4].takeIf { it.isNotEmpty() }?.let { Color.valueOf(it) }, f[5], f.getOrElse(6) { "" },
                )
            }.getOrNull()
        }.reversed()
    }

    fun loadFromHistory(e: HistoryEntry) {
        val g = Game.fromMoves(e.moves)
        resetSession(GameSettings(Mode.TWO_PLAYER, e.humanColor, e.level ?: settings.level, TimeControl.NONE), g)
        puzzle = null
        recorded = true
        if (!g.status().isOver) override = GameResult(e.winner, e.reason)
        resultDismissed = true
        save()
        refresh()
    }

    fun clearHistory() {
        historyFile.delete()
        refresh()
    }

    private fun record(r: GameResult) {
        if (settings.mode == Mode.PUZZLE || game.moves.isEmpty()) return
        val line = listOf(
            System.currentTimeMillis(), settings.mode.name, if (settings.mode == Mode.VS_COMPUTER) settings.level.name else "",
            settings.humanColor.name, r.winner?.name ?: "", r.reason, game.serializeMoves(),
        ).joinToString("\t")
        val lines = (if (historyFile.exists()) historyFile.readLines() else emptyList()) + line
        historyFile.writeText(lines.takeLast(300).joinToString("\n") + "\n")
    }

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
                cancelJobs()
                endWith(GameResult(loser.opposite, "time out"))
            }
        }
    }

    // ---------- internals ----------

    private fun isHumanTurn() = settings.mode == Mode.TWO_PLAYER || game.turn == settings.humanColor

    private fun displayPosition(): Position = viewPly?.let { game.positionAt(it) } ?: game.position

    private fun commit(move: Move) {
        val mover = game.turn
        val before = game.position
        val capture = before.isCapture(move)
        val castle = before[move.from]?.type == PieceType.KING && kotlin.math.abs(move.to - move.from) == 2
        if (!game.play(move)) {
            refresh()
            return
        }
        val status = game.status()
        val kind = when {
            status.isOver -> EventKind.END
            status == GameStatus.CHECK -> EventKind.CHECK
            castle -> EventKind.CASTLE
            capture -> EventKind.CAPTURE
            else -> EventKind.MOVE
        }
        event = MoveEvent(++serial, kind, move, true)
        hint = null
        // increment is awarded once the clock is running for that side
        if (settings.timeControl.incSec > 0 && game.moves.size > 2) {
            val inc = settings.timeControl.incSec * 1000L
            if (mover == Color.WHITE) whiteMs += inc else blackMs += inc
        }
        resultDismissed = false
        save()
        refresh()
        maybeAiMove()
        maybeEval()
    }

    private fun puzzleMove(move: Move) {
        val p = puzzle ?: return
        val remaining = p.mateIn - game.moves.size / 2
        val good = MateSolver.mateMoves(game.position, remaining)
        if (move !in good) {
            event = MoveEvent(++serial, EventKind.WRONG, null, false)
            showNotice("Not the right move – try again")
            refresh()
            return
        }
        commit(move)
        if (game.status() == GameStatus.CHECKMATE) {
            markSolved(p.id)
            override = GameResult(settings.humanColor, "puzzle solved")
            resultDismissed = false
            save()
            refresh()
            return
        }
        val left = remaining - 1
        viewModelScope.launch {
            delay(450)
            val reply = MateSolver.bestDefense(game.position, left)
            if (reply != null) commit(reply)
        }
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

    private fun showNotice(text: String) {
        notice = text
        noticeJob?.cancel()
        noticeJob = viewModelScope.launch {
            delay(2500)
            notice = null
            refresh()
        }
        refresh()
    }

    private fun boardFlipped(): Boolean {
        val base = settings.mode != Mode.TWO_PLAYER && settings.humanColor == Color.BLACK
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
        val r = gameResult()
        if (r != null && !recorded) {
            recorded = true
            record(r)
        }
        if (hint != null && hintAtPly != game.moves.size) hint = null
        ui = buildUi()
    }

    private fun buildUi(): UiState {
        val viewing = viewPly
        val pos = if (viewing != null) game.positionAt(viewing) else game.position
        val status = if (viewing != null) GameStatus.ONGOING else game.status()
        val result = gameResult()
        val live = viewing == null
        val targets = if (live) selected?.let { s -> game.legalMovesFrom(s).map { it.to }.toSet() } ?: emptySet() else emptySet()
        val lastMove = if (viewing != null) (if (viewing > 0) game.moves[viewing - 1] else null) else game.lastMove
        val puzzleLeft = puzzle?.let { it.mateIn - game.moves.size / 2 }
        return UiState(
            position = pos,
            lastMove = lastMove,
            status = status,
            selected = if (live) selected else null,
            targets = targets,
            checkSquare = if (live && (status == GameStatus.CHECK || status == GameStatus.CHECKMATE)) pos.kingSquare(pos.turn)
            else if (!live && pos.inCheck()) pos.kingSquare(pos.turn) else null,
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
            viewPly = viewing,
            totalPlies = game.moves.size,
            hint = if (live) hint else null,
            evalCp = if (look.evalBar) evalCp else null,
            opening = game.openingName(),
            notice = notice,
            puzzleMateIn = if (settings.mode == Mode.PUZZLE) puzzleLeft else null,
            drawOfferPending = drawOffer,
            puzzleSolvedCount = solvedIds().size,
        )
    }

    // ---------- persistence ----------

    private fun solvedIds(): Set<Int> = (prefs.getString("solved", "") ?: "").split(',').mapNotNull { it.toIntOrNull() }.toSet()

    private fun markSolved(id: Int) {
        prefs.edit().putString("solved", (solvedIds() + id).joinToString(",")).apply()
    }

    private fun save() {
        prefs.edit()
            .putString("moves", game.serializeMoves())
            .putString("startFen", game.startPosition.toFen())
            .putString("mode", settings.mode.name)
            .putString("color", settings.humanColor.name)
            .putString("level", settings.level.name)
            .putString("tc", settings.timeControl.name)
            .putString("pk", settings.puzzleKind.name)
            .putInt("puzzleId", puzzle?.id ?: -1)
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
            puzzleKind = parse("pk") { PuzzleKind.valueOf(it) } ?: PuzzleKind.DAILY,
        )
        val start = parse("startFen") { Position.fromFen(it) } ?: Position.initial()
        game = Game.fromMoves(prefs.getString("moves", "") ?: "", start)
        val pid = prefs.getInt("puzzleId", -1)
        if (settings.mode == Mode.PUZZLE) puzzle = puzzles.firstOrNull { it.id == pid }
        whiteMs = prefs.getLong("whiteMs", settings.timeControl.baseSec * 1000L)
        blackMs = prefs.getLong("blackMs", settings.timeControl.baseSec * 1000L)
        manualFlip = prefs.getBoolean("manualFlip", false)
        val reason = prefs.getString("overrideReason", "") ?: ""
        if (reason.isNotEmpty()) {
            val w = prefs.getString("overrideWinner", "") ?: ""
            override = GameResult(if (w.isEmpty()) null else Color.valueOf(w), reason)
            resultDismissed = true
        }
        recorded = gameResult() != null // a game that was already over when the app started has been recorded
    }
}

/** A static state for non-interactive previews (settings screen). */
fun previewState(pos: Position, last: Move?): UiState = UiState(
    position = pos, lastMove = last, status = GameStatus.ONGOING, selected = null, targets = emptySet(), checkSquare = null,
    san = emptyList(), thinking = false, flipped = false, promotion = null, result = null, showResult = false,
    capturedByWhite = emptyList(), capturedByBlack = emptyList(), balance = 0, canUndo = false, settings = GameSettings(),
    viewPly = null, totalPlies = 0, hint = null, evalCp = null, opening = null, notice = null, puzzleMateIn = null,
    drawOfferPending = false, puzzleSolvedCount = 0,
)
