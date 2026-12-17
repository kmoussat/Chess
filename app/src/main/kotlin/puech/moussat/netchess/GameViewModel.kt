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
import puech.moussat.netchess.ui.A11y
import puech.moussat.netchess.ui.ColorVision
import chess.engine.Game
import chess.engine.GameStatus
import chess.engine.Level
import chess.engine.MateSolver
import chess.engine.Move
import chess.engine.PieceType
import chess.engine.Pgn
import chess.engine.Position
import chess.engine.Puzzle
import chess.engine.PuzzleLevel
import chess.engine.PuzzleThemes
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

enum class Mode {
    TWO_PLAYER, VS_COMPUTER, PUZZLE;

    val label: String get() = when (this) {
        TWO_PLAYER -> Str.t(R.string.vm_mode_two_players)
        VS_COMPUTER -> Str.t(R.string.vm_mode_vs_computer)
        PUZZLE -> Str.t(R.string.vm_mode_puzzles)
    }
}

enum class PuzzleKind {
    DAILY, THEMED;

    val label: String get() = when (this) {
        DAILY -> Str.t(R.string.vm_puzzle_kind_daily)
        THEMED -> Str.t(R.string.vm_puzzle_kind_themed)
    }

    companion object {
        /** Old saves stored "MATE1"/"MATE2"; they open as the daily puzzle now. */
        fun parse(s: String): PuzzleKind = entries.firstOrNull { it.name == s } ?: DAILY
    }
}

enum class TimeControl(val baseSec: Int, val incSec: Int) {
    NONE(0, 0),
    BLITZ_3_2(180, 2),
    BLITZ_5(300, 0),
    RAPID_10(600, 0),
    RAPID_15_10(900, 10),
    CLASSIC_30(1800, 0);

    /** "No clock", or "minutes + increment" (e.g. "3 + 2"). */
    val label: String get() = if (this == NONE) Str.t(R.string.vm_time_none) else "${baseSec / 60} + $incSec"

    val enabled: Boolean get() = baseSec > 0
}

data class GameSettings(
    val mode: Mode = Mode.VS_COMPUTER,
    /** The side the human plays in [Mode.VS_COMPUTER] and [Mode.PUZZLE]. */
    val humanColor: Color = Color.WHITE,
    val level: Level = Level.CASUAL,
    val timeControl: TimeControl = TimeControl.NONE,
    val puzzleKind: PuzzleKind = PuzzleKind.DAILY,
    val puzzleTheme: String = "mateIn1",
    val puzzleLevel: PuzzleLevel = PuzzleLevel.ANY,
)

data class GameResult(val winner: Color?, val reason: String) {
    val title: String
        get() = when {
            reason == "puzzle solved" -> Str.t(R.string.vm_result_puzzle_solved)
            winner == Color.WHITE -> Str.t(R.string.vm_result_white_wins)
            winner == Color.BLACK -> Str.t(R.string.vm_result_black_wins)
            else -> Str.t(R.string.vm_result_draw)
        }
    /** Display text for [reason] (which stays an English key for saving and comparing); unknown reasons are shown as they are. */
    val reasonText: String
        get() = when (reason) {
            "resignation" -> Str.t(R.string.vm_reason_resignation)
            "agreement" -> Str.t(R.string.vm_reason_agreement)
            "time out" -> Str.t(R.string.vm_reason_time_out)
            "time out, no mating material" -> Str.t(R.string.vm_reason_time_out_no_material)
            "checkmate" -> Str.t(R.string.vm_reason_checkmate)
            "stalemate" -> Str.t(R.string.vm_reason_stalemate)
            "insufficient material" -> Str.t(R.string.vm_reason_insufficient_material)
            "fifty-move rule" -> Str.t(R.string.vm_reason_fifty_move)
            "threefold repetition" -> Str.t(R.string.vm_reason_threefold)
            "puzzle solved" -> Str.t(R.string.vm_reason_puzzle_solved)
            else -> reason
        }
    val pgn: String get() = when (winner) { Color.WHITE -> "1-0"; Color.BLACK -> "0-1"; null -> "1/2-1/2" }
}

enum class Screen { MENU, GAME, GAMES, LEARN, GUIDE, ENDGAMES, OPENINGS, ACHIEVEMENTS }

enum class MenuSort {
    DIFFICULTY, RECENT, PROGRESS;

    val label: String get() = when (this) {
        DIFFICULTY -> Str.t(R.string.vm_sort_difficulty)
        RECENT -> Str.t(R.string.vm_sort_recent)
        PROGRESS -> Str.t(R.string.vm_sort_most_moves)
    }
}

/** How paused games are grouped in the main menu, hardest first. */
enum class Category {
    MASTER, STRONG, CLUB, CASUAL, BEGINNER,
    TWO_PLAYERS, PUZZLES;

    val label: String get() = when (this) {
        MASTER -> Str.t(R.string.vm_cat_master)
        STRONG -> Str.t(R.string.vm_cat_strong)
        CLUB -> Str.t(R.string.vm_cat_club)
        CASUAL -> Str.t(R.string.vm_cat_casual)
        BEGINNER -> Str.t(R.string.vm_cat_beginner)
        TWO_PLAYERS -> Str.t(R.string.vm_cat_two_players)
        PUZZLES -> Str.t(R.string.vm_cat_puzzles)
    }
}

/** A game that was set aside and can be resumed from the main menu. */
data class SavedGame(
    val id: Long,
    val mode: Mode,
    val level: Level?,
    val humanColor: Color,
    val timeControl: TimeControl,
    val puzzleKind: PuzzleKind,
    val puzzleId: String,
    val startFen: String,
    val moves: String,
    val whiteMs: Long,
    val blackMs: Long,
    val savedAt: Long,
) {
    val category: Category
        get() = when (mode) {
            Mode.TWO_PLAYER -> Category.TWO_PLAYERS
            Mode.PUZZLE -> Category.PUZZLES
            Mode.VS_COMPUTER -> when (level) {
                Level.MASTER -> Category.MASTER
                Level.STRONG -> Category.STRONG
                Level.CLUB -> Category.CLUB
                Level.BEGINNER -> Category.BEGINNER
                else -> Category.CASUAL
            }
        }
    val plies: Int get() = if (moves.isBlank()) 0 else moves.trim().split(' ').size

    fun toLine(): String = listOf(
        id, mode.name, level?.name ?: "", humanColor.name, timeControl.name, puzzleKind.name, puzzleId, startFen, moves, whiteMs, blackMs, savedAt,
    ).joinToString("\t")

    companion object {
        fun fromLine(line: String): SavedGame? = runCatching {
            val f = line.split('\t')
            SavedGame(
                f[0].toLong(), Mode.valueOf(f[1]), f[2].takeIf { it.isNotEmpty() }?.let { Level.valueOf(it) }, Color.valueOf(f[3]),
                TimeControl.valueOf(f[4]), PuzzleKind.parse(f[5]), f[6], f[7], f.getOrElse(8) { "" }, f[9].toLong(), f[10].toLong(), f[11].toLong(),
            )
        }.getOrNull()
    }
}

enum class EventKind { MOVE, CAPTURE, CASTLE, CHECK, END, WRONG }

/** Fired for every live move so the screen can animate it and play a sound. */
data class MoveEvent(
    val serial: Int,
    val kind: EventKind,
    val move: Move?,
    val animate: Boolean,
    val captured: chess.engine.Piece? = null,
    val capturedSq: Int = -1,
)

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
    val puzzle: Puzzle?,
    val drawOfferPending: Boolean,
    val puzzleSolvedCount: Int,
    /** A draw the side to move can claim now (threefold repetition or fifty-move rule), or null. */
    val claim: String?,
) {
    val viewing: Boolean get() = viewPly != null
}

class GameViewModel(app: Application) : AndroidViewModel(app) {
    init { Str.init(app) }

    private val prefs = app.getSharedPreferences("chess", Context.MODE_PRIVATE)
    private val historyFile = File(app.filesDir, "history.tsv")
    private val libraryFile = File(app.filesDir, "library.tsv")
    private val puzzles: List<Puzzle> by lazy {
        runCatching { Puzzle.parseAll(app.assets.open("puzzles.tsv").bufferedReader().readText()) }.getOrDefault(emptyList())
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
    private var drawJob: Job? = null
    private var puzzleJob: Job? = null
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
    private var currentId = System.currentTimeMillis()
    private var puzzleDaily = false

    var whiteMs by mutableLongStateOf(0L); private set
    var blackMs by mutableLongStateOf(0L); private set
    var look by mutableStateOf(AppSettings.load(prefs)); private set
    var event by mutableStateOf<MoveEvent?>(null); private set
    var review by mutableStateOf<ReviewState?>(null); private set
    var ui by mutableStateOf(buildUi()); private set
    var screen by mutableStateOf(Screen.MENU); private set
    var library by mutableStateOf<List<SavedGame>>(emptyList()); private set
    var menuSort by mutableStateOf(MenuSort.DIFFICULTY); private set

    init {
        applyColorVision()
        restore()
        library = loadLibrary()
        menuSort = runCatching { MenuSort.valueOf(prefs.getString("menuSort", "") ?: "") }.getOrDefault(MenuSort.DIFFICULTY)
        refresh()
        viewModelScope.launch { tickLoop() }
        maybeAiMove()
        maybeEval()
    }

    // ---------- main menu and paused games ----------

    fun openMenu() {
        screen = Screen.MENU
        save()
    }

    fun continueCurrent() {
        screen = Screen.GAME
        lastTick = SystemClock.elapsedRealtime()
        maybeAiMove()
    }

    /** Opens the day's puzzle straight away (used by the home-screen widget). */
    fun openDailyPuzzle() {
        startFromMenu(GameSettings(Mode.PUZZLE, Color.WHITE, settings.level, settings.timeControl, PuzzleKind.DAILY))
    }

    fun startFromMenu(s: GameSettings) {
        newGame(s)
        screen = Screen.GAME
        lastTick = SystemClock.elapsedRealtime()
    }

    fun openScreen(s: Screen) {
        screen = s
        save()
    }

    /** Starts a game against the computer from [fen], playing the side to move (used by "play from here"). */
    fun playFromPosition(fen: String) {
        val pos = runCatching { Position.fromFen(fen) }.getOrNull() ?: return
        resetSession(GameSettings(Mode.VS_COMPUTER, pos.turn, settings.level, TimeControl.NONE), Game(pos))
        puzzle = null
        whiteMs = 0; blackMs = 0
        save()
        refresh()
        screen = Screen.GAME
        lastTick = SystemClock.elapsedRealtime()
        maybeAiMove()
    }

    /** Trainer progress (solved counts, best move counts, best accuracy), stored as key=value pairs. */
    var trainStats by mutableStateOf(
        (prefs.getString("trainStats", "") ?: "").split(';').mapNotNull {
            val kv = it.split('='); if (kv.size == 2) kv[1].toIntOrNull()?.let { v -> kv[0] to v } else null
        }.toMap(),
    ); private set

    fun stat(key: String): Int? = trainStats[key]

    // ---------- daily streak ----------

    private fun today(): Int = Daily.today()

    /** Days (as epoch days) on which the daily puzzle was solved. */
    var dailyDays by mutableStateOf(
        (prefs.getString("dailyDays", "") ?: "").split(',').mapNotNull { it.toIntOrNull() }.toSet(),
    ); private set

    /** Consecutive days ending today, or yesterday if today's puzzle is still open. */
    fun currentStreak(): Int = Daily.streak(dailyDays, today())

    fun dailySolvedToday(): Boolean = today() in dailyDays

    fun last14Days(): List<Boolean> = (13 downTo 0).map { today() - it in dailyDays }

    private fun markDailySolved() {
        val t = today()
        if (t in dailyDays) return
        dailyDays = (dailyDays + t).filter { it >= t - 400 }.toSet()
        prefs.edit().putString("dailyDays", dailyDays.joinToString(",")).apply()
        recordStat("streak.best", currentStreak(), lowerIsBetter = false)
        DailyWidgetProvider.updateAll(getApplication())
    }

    // ---------- achievements ----------

    /** Achievements waiting to be announced by the banner (ids). */
    var unlockQueue by mutableStateOf<List<String>>(emptyList()); private set

    fun statsView() = StatsView(trainStats, lessonsDone.size, trainStats["streak.best"] ?: 0)

    fun isUnlocked(id: String) = (trainStats["ach.$id"] ?: 0) > 0

    fun dismissUnlock() { unlockQueue = unlockQueue.drop(1) }

    private var checking = false

    /** Compares progress with every achievement and unlocks new ones. [silent] unlocks without a banner. */
    fun checkAchievements(silent: Boolean = false) {
        if (checking) return
        checking = true
        try {
            val sv = statsView()
            val fresh = Achievements.all.filter { !isUnlocked(it.id) && it.value(sv) >= it.target }
            if (fresh.isEmpty()) return
            val stamp = (today()).coerceAtLeast(1)
            trainStats = trainStats + fresh.associate { "ach.${it.id}" to stamp }
            prefs.edit().putString("trainStats", trainStats.entries.joinToString(";") { "${it.key}=${it.value}" }).apply()
            if (!silent) unlockQueue = unlockQueue + fresh.map { it.id }
        } finally { checking = false }
    }

    private fun updateGameStats(r: GameResult) {
        if (settings.mode == Mode.PUZZLE || game.moves.size < 2) return
        recordStat("games.played", 1, increment = true)
        val vs = settings.mode == Mode.VS_COMPUTER
        if (r.winner == null) {
            if (vs) recordStat("games.draw", 1, increment = true)
        } else if (vs && r.winner == settings.humanColor) {
            recordStat("games.won", 1, increment = true)
            recordStat("won.${settings.level.name}", 1, increment = true)
        }
        if (r.reason == "checkmate" && (!vs || r.winner == settings.humanColor)) recordStat("mates", 1, increment = true)
    }

    /** Stores [value] for [key]; with [lowerIsBetter] only improvements replace an old value. */
    fun recordStat(key: String, value: Int, lowerIsBetter: Boolean? = null, increment: Boolean = false) {
        val old = trainStats[key]
        val new = when {
            increment -> (old ?: 0) + value
            old == null -> value
            lowerIsBetter == true -> minOf(old, value)
            lowerIsBetter == false -> maxOf(old, value)
            else -> value
        }
        trainStats = trainStats + (key to new)
        prefs.edit().putString("trainStats", trainStats.entries.joinToString(";") { "${it.key}=${it.value}" }).apply()
        if (!key.startsWith("ach.")) checkAchievements()
    }

    var lessonsDone by mutableStateOf(
        (prefs.getString("lessonsDone", "") ?: "").split(',').filter { it.isNotEmpty() }.toSet(),
    ); private set

    init {
        // runs after the stat properties above exist: progress made before achievements existed counts quietly
        if (!prefs.getBoolean("achBaseline", false)) {
            // backfill counters from data saved before they existed
            val add = HashMap<String, Int>()
            val solved = solvedIds().size
            if (solved > 0) add["puzzles.solved"] = solved
            for (e in history()) {
                add.merge("games.played", 1, Int::plus)
                if (e.mode == Mode.VS_COMPUTER) {
                    if (e.winner == null) add.merge("games.draw", 1, Int::plus)
                    else if (e.winner == e.humanColor) {
                        add.merge("games.won", 1, Int::plus)
                        e.level?.let { add.merge("won.${it.name}", 1, Int::plus) }
                    }
                }
            }
            val missing = add.filterKeys { trainStats[it] == null }
            if (missing.isNotEmpty()) {
                trainStats = trainStats + missing
                prefs.edit().putString("trainStats", trainStats.entries.joinToString(";") { "${it.key}=${it.value}" }).apply()
            }
            checkAchievements(silent = true)
            prefs.edit().putBoolean("achBaseline", true).apply()
        }
    }

    fun markLessonDone(id: String) {
        lessonsDone = lessonsDone + id
        prefs.edit().putString("lessonsDone", lessonsDone.joinToString(",")).apply()
        checkAchievements()
    }

    fun changeMenuSort(sort: MenuSort) {
        menuSort = sort
        prefs.edit().putString("menuSort", sort.name).apply()
    }

    /** The game on the board right now, if it is worth continuing (moves played, not finished). */
    fun currentSnapshot(): SavedGame? {
        if (override != null || game.moves.size <= (if (settings.mode == Mode.PUZZLE) 1 else 0) || game.status().isOver) return null
        return SavedGame(
            currentId, settings.mode, if (settings.mode == Mode.VS_COMPUTER) settings.level else null, settings.humanColor,
            settings.timeControl, settings.puzzleKind, puzzle?.id ?: "-", game.startPosition.toFen(), game.serializeMoves(),
            whiteMs, blackMs, System.currentTimeMillis(),
        )
    }

    /** Sets the current game aside as a paused game (used before anything replaces it). */
    private fun parkCurrent() {
        val snap = currentSnapshot() ?: return
        library = (library.filter { it.id != snap.id } + snap).takeLast(100)
        saveLibrary()
    }

    fun resumeGame(id: Long) {
        val sg = library.firstOrNull { it.id == id } ?: return
        library = library.filter { it.id != id }
        saveLibrary()
        val start = runCatching { Position.fromFen(sg.startFen) }.getOrDefault(Position.initial())
        val saved = if (sg.mode == Mode.PUZZLE) puzzles.firstOrNull { it.id == sg.puzzleId } else null
        // a puzzle that is no longer in the set (an old save) carries on as a free game
        val mode = if (sg.mode == Mode.PUZZLE && saved == null) Mode.TWO_PLAYER else sg.mode
        resetSession(GameSettings(mode, sg.humanColor, sg.level ?: settings.level, sg.timeControl, sg.puzzleKind), Game.fromMoves(sg.moves, start))
        currentId = sg.id
        puzzle = saved
        whiteMs = sg.whiteMs
        blackMs = sg.blackMs
        save()
        refresh()
        screen = Screen.GAME
        lastTick = SystemClock.elapsedRealtime()
        maybeAiMove()
    }

    fun deleteSaved(id: Long) {
        library = library.filter { it.id != id }
        saveLibrary()
    }

    private fun loadLibrary(): List<SavedGame> =
        if (libraryFile.exists()) libraryFile.readLines().mapNotNull { SavedGame.fromLine(it) } else emptyList()

    private fun saveLibrary() {
        libraryFile.writeText(library.joinToString("\n") { it.toLine() } + if (library.isEmpty()) "" else "\n")
    }

    // ---------- app settings ----------

    fun updateApp(transform: (AppSettings) -> AppSettings) {
        look = transform(look)
        applyColorVision()
        DailyWidgetProvider.updateAll(getApplication())
        val e = prefs.edit()
        look.save(e)
        e.apply()
        applyLauncherIcon()
        DailyWidgetProvider.updateAll(getApplication())
        maybeEval()
        refresh()
    }

    private fun applyColorVision() {
        A11y.vision = runCatching { ColorVision.valueOf(look.colorVision) }.getOrDefault(ColorVision.OFF)
    }

    /** Switches the launcher icon alias to match the theme (or back to the classic icon). */
    private fun applyLauncherIcon() {
        val ctx = getApplication<Application>()
        val pm = ctx.packageManager
        val wanted = if (look.themedIcon && look.themeId != "custom") look.themeId else "classical"
        for (id in listOf("classical", "oldtimes", "minimal", "hightech", "xmas", "halloween", "paddys", "summer", "forest", "candy", "midnight", "ocean")) {
            val cn = android.content.ComponentName(ctx.packageName, "puech.moussat.netchess.Icon" + id.replaceFirstChar { it.uppercase() })
            val state = if (id == wanted) android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED else android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            val current = pm.getComponentEnabledSetting(cn)
            val already = current == state || (current == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && id == "classical" && state == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
            if (!already) runCatching { pm.setComponentEnabledSetting(cn, state, android.content.pm.PackageManager.DONT_KILL_APP) }
        }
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

    fun nextPuzzle() = startPuzzle(settings.copy(mode = Mode.PUZZLE), forceRandom = true)

    private fun startPuzzle(s: GameSettings, forceRandom: Boolean = false) {
        if (puzzles.isEmpty()) {
            showNotice(Str.t(R.string.vm_notice_no_puzzles))
            return
        }
        puzzleDaily = s.puzzleKind == PuzzleKind.DAILY && !forceRandom
        val p = if (puzzleDaily) {
            Daily.puzzleOfDay(puzzles, today())!!
        } else {
            val pool = if (s.puzzleKind == PuzzleKind.THEMED) {
                val byTheme = puzzles.filter { s.puzzleTheme in it.themes }
                byTheme.filter { it.rating in s.puzzleLevel }.ifEmpty { byTheme }
            } else puzzles
            val solved = solvedIds()
            (pool.filter { it.id !in solved }.ifEmpty { pool }.ifEmpty { puzzles }).random()
        }
        loadPuzzle(p, s)
    }

    private fun loadPuzzle(p: Puzzle, s: GameSettings) {
        puzzle = p
        // the opponent's move that sets the puzzle up is already on the board, so it shows as the last move
        val ns = s.copy(mode = Mode.PUZZLE, humanColor = p.userColor, timeControl = TimeControl.NONE)
        resetSession(ns, Game.fromMoves(p.moves[0].uci, Position.fromFen(p.fen)))
        save()
        refresh()
    }

    private fun resetSession(newSettings: GameSettings, newGame: Game) {
        parkCurrent()
        cancelJobs()
        currentId = System.currentTimeMillis()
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
        if (review?.running == true) review = null
        drawJob?.cancel(); drawJob = null
        puzzleJob?.cancel(); puzzleJob = null
    }

    fun undo() {
        if (game.moves.size <= (if (settings.mode == Mode.PUZZLE) 1 else 0)) return
        cancelJobs()
        viewPly = null
        override = null
        resultDismissed = false
        recorded = false
        selected = null
        promotion = null
        hint = null
        drawOffer = false
        // a flagged clock must not re-flag at once: give the side a few seconds back
        if (settings.timeControl.enabled) {
            if (whiteMs == 0L) whiteMs = 10_000
            if (blackMs == 0L) blackMs = 10_000
        }
        game.undo()
        val oneSided = settings.mode != Mode.TWO_PLAYER
        if (oneSided && game.moves.size > (if (settings.mode == Mode.PUZZLE) 1 else 0) && game.turn != settings.humanColor) game.undo()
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
        val plies = game.moves.size
        drawJob?.cancel()
        drawJob = viewModelScope.launch {
            val white = withContext(Dispatchers.Default) { Searcher(3, 1200).scoreForWhite(pos) }
            drawJob = null
            if (game.moves.size != plies || override != null) return@launch
            val computerScore = if (computer == Color.WHITE) white else -white
            if (computerScore <= 40) endWith(GameResult(null, "agreement"))
            else showNotice(Str.t(R.string.vm_notice_computer_declined_draw))
        }
    }

    /** Claims a draw by threefold repetition or the fifty-move rule (FIDE Laws 9.2 and 9.3). */
    fun claimDraw() {
        val c = game.claimableDraw() ?: return
        cancelJobs()
        endWith(GameResult(null, "${c.label} (claimed)"))
    }

    fun answerDraw(accept: Boolean) {
        drawOffer = false
        if (accept) endWith(GameResult(null, "agreement")) else {
            showNotice(Str.t(R.string.vm_notice_draw_declined))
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
            hint = p.solution.getOrNull(game.moves.size - 1)
            hintAtPly = game.moves.size
            refresh()
            return
        }
        showNotice(Str.t(R.string.vm_notice_thinking))
        val hintHistory = game.historyHashes()
        hintJob = viewModelScope.launch {
            val m = withContext(Dispatchers.Default) { Searcher(5, 2500).bestMove(pos, hintHistory) }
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
        evalJob?.cancel()
        if (evalFor == key && evalCp != null) return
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
        recorded = true // imported games are not part of the played-games history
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
        if (game.startPosition.toFen() != Position.START_FEN) return // history only stores standard games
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
            if (!clockRunning || screen != Screen.GAME || !settings.timeControl.enabled) continue
            if (override != null || game.status().isOver) continue
            if (game.moves.size < 2) continue // the clock starts once both sides have moved
            if (game.turn == Color.WHITE) whiteMs = (whiteMs - dt).coerceAtLeast(0) else blackMs = (blackMs - dt).coerceAtLeast(0)
            if (whiteMs == 0L || blackMs == 0L) {
                val loser = if (whiteMs == 0L) Color.WHITE else Color.BLACK
                cancelJobs()
                // FIDE 6.9: if the opponent could never checkmate, the game is drawn instead of lost
                if (game.position.canPossiblyCheckmate(loser.opposite)) endWith(GameResult(loser.opposite, "time out"))
                else endWith(GameResult(null, "time out, no mating material"))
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
        if (move.promotion != null && (settings.mode != Mode.VS_COMPUTER || mover == settings.humanColor)) recordStat("promotions", 1, increment = true)
        val status = game.status()
        val kind = when {
            status.isOver -> EventKind.END
            status == GameStatus.CHECK -> EventKind.CHECK
            castle -> EventKind.CASTLE
            capture -> EventKind.CAPTURE
            else -> EventKind.MOVE
        }
        val epSq = if (before[move.from]?.type == PieceType.PAWN && before[move.to] == null && chess.engine.Sq.file(move.from) != chess.engine.Sq.file(move.to))
            chess.engine.Sq.make(chess.engine.Sq.file(move.to), chess.engine.Sq.rank(move.from)) else -1
        val capSq = if (epSq >= 0) epSq else move.to
        event = MoveEvent(++serial, kind, move, true, if (capture) before[capSq] else null, if (capture) capSq else -1)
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
        val index = game.moves.size - 1 // the opponent's set-up move is already played
        val expected = p.solution.getOrNull(index) ?: return
        val after = game.position.makeMove(move)
        val mates = after.inCheck() && after.legalMoves().isEmpty()
        if (move != expected && !mates) {
            event = MoveEvent(++serial, EventKind.WRONG, null, false)
            showNotice(Str.t(R.string.vm_notice_wrong_move))
            refresh()
            return
        }
        commit(move)
        if (game.status() == GameStatus.CHECKMATE || index + 1 >= p.solution.size) {
            markSolved(p.id)
            recordStat("puzzles.solved", 1, increment = true)
            for (t in p.themes) recordStat("puzzles.theme.$t", 1, increment = true)
            for (n in 1..3) if ("mateIn$n" in p.themes) recordStat("puzzles.m$n", 1, increment = true)
            if (p.level == PuzzleLevel.HARD) recordStat("puzzles.hard", 1, increment = true)
            if (puzzleDaily) markDailySolved()
            override = GameResult(settings.humanColor, "puzzle solved")
            resultDismissed = false
            save()
            refresh()
            return
        }
        val plies = game.moves.size
        puzzleJob?.cancel()
        puzzleJob = viewModelScope.launch {
            delay(450)
            puzzleJob = null
            if (game.moves.size != plies) return@launch
            p.solution.getOrNull(index + 1)?.let { commit(it) }
        }
    }

    private fun maybeAiMove() {
        if (settings.mode != Mode.VS_COMPUTER || override != null) return
        if (game.status().isOver || game.turn == settings.humanColor || aiJob != null) return
        val position = game.position
        val plies = game.moves.size
        val level = settings.level
        val history = game.historyHashes()
        val canClaim = game.claimableDraw() != null
        val computer = game.turn
        aiJob = viewModelScope.launch {
            refresh() // shows the "thinking" indicator
            val started = SystemClock.elapsedRealtime()
            if (canClaim) {
                // the computer claims a repetition/fifty-move draw unless it is clearly better
                val white = withContext(Dispatchers.Default) { Searcher(3, 800).scoreForWhite(position) }
                val mine = if (computer == Color.WHITE) white else -white
                if (mine <= 50 && game.moves.size == plies && override == null) {
                    aiJob = null
                    claimDraw()
                    return@launch
                }
            }
            val move = withContext(Dispatchers.Default) { level.searcher().bestMove(position, history) }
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
            updateGameStats(r)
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
            canUndo = game.moves.size > (if (settings.mode == Mode.PUZZLE) 1 else 0),
            settings = settings,
            viewPly = viewing,
            totalPlies = game.moves.size,
            hint = if (live) hint else null,
            evalCp = if (look.evalBar) evalCp else null,
            opening = game.openingName(),
            notice = notice,
            puzzle = if (settings.mode == Mode.PUZZLE) puzzle else null,
            drawOfferPending = drawOffer,
            puzzleSolvedCount = solvedIds().size,
            claim = if (live && result == null) game.claimableDraw()?.label else null,
        )
    }

    // ---------- persistence ----------

    private fun solvedIds(): Set<String> = (prefs.getString("solvedP", "") ?: "").split(',').filter { it.isNotEmpty() }.toSet()

    private fun markSolved(id: String) {
        prefs.edit().putString("solvedP", (solvedIds() + id).joinToString(",")).apply()
    }

    private fun save() {
        prefs.edit()
            .putString("moves", game.serializeMoves())
            .putLong("currentId", currentId)
            .putString("startFen", game.startPosition.toFen())
            .putString("mode", settings.mode.name)
            .putString("color", settings.humanColor.name)
            .putString("level", settings.level.name)
            .putString("tc", settings.timeControl.name)
            .putString("pk", settings.puzzleKind.name)
            .putString("pt", settings.puzzleTheme)
            .putString("pl", settings.puzzleLevel.name)
            .putString("puzzleId2", puzzle?.id ?: "")
            .putBoolean("puzzleDaily", puzzleDaily)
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
            puzzleKind = parse("pk") { PuzzleKind.parse(it) } ?: PuzzleKind.DAILY,
            puzzleTheme = prefs.getString("pt", null) ?: "mateIn1",
            puzzleLevel = parse("pl") { PuzzleLevel.valueOf(it) } ?: PuzzleLevel.ANY,
        )
        val start = parse("startFen") { Position.fromFen(it) } ?: Position.initial()
        game = Game.fromMoves(prefs.getString("moves", "") ?: "", start)
        val pid = prefs.getString("puzzleId2", "") ?: ""
        puzzleDaily = prefs.getBoolean("puzzleDaily", false)
        if (settings.mode == Mode.PUZZLE) {
            puzzle = puzzles.firstOrNull { it.id == pid }
            if (puzzle == null) settings = settings.copy(mode = Mode.TWO_PLAYER) // saved with the old puzzle set
        }
        whiteMs = prefs.getLong("whiteMs", settings.timeControl.baseSec * 1000L)
        blackMs = prefs.getLong("blackMs", settings.timeControl.baseSec * 1000L)
        manualFlip = prefs.getBoolean("manualFlip", false)
        val reason = prefs.getString("overrideReason", "") ?: ""
        if (reason.isNotEmpty()) {
            val w = prefs.getString("overrideWinner", "") ?: ""
            override = GameResult(if (w.isEmpty()) null else Color.valueOf(w), reason)
            resultDismissed = true
        }
        currentId = prefs.getLong("currentId", System.currentTimeMillis())
        recorded = gameResult() != null // a game that was already over when the app started has been recorded
    }
}

/** A static state for non-interactive previews (settings screen). */
fun previewState(pos: Position, last: Move?): UiState = UiState(
    position = pos, lastMove = last, status = GameStatus.ONGOING, selected = null, targets = emptySet(), checkSquare = null,
    san = emptyList(), thinking = false, flipped = false, promotion = null, result = null, showResult = false,
    capturedByWhite = emptyList(), capturedByBlack = emptyList(), balance = 0, canUndo = false, settings = GameSettings(),
    viewPly = null, totalPlies = 0, hint = null, evalCp = null, opening = null, notice = null, puzzle = null,
    drawOfferPending = false, puzzleSolvedCount = 0, claim = null,
)

/** Builds the animation/sound event for a move played from [before], for screens that replay moves. */
fun buildMoveEvent(serial: Int, before: Position, move: Move, after: Position, over: Boolean): MoveEvent {
    val capture = before.isCapture(move)
    val castle = before[move.from]?.type == PieceType.KING && kotlin.math.abs(move.to - move.from) == 2
    val epSq = if (before[move.from]?.type == PieceType.PAWN && before[move.to] == null &&
        chess.engine.Sq.file(move.from) != chess.engine.Sq.file(move.to)
    ) chess.engine.Sq.make(chess.engine.Sq.file(move.to), chess.engine.Sq.rank(move.from)) else -1
    val capSq = if (epSq >= 0) epSq else move.to
    val kind = when {
        over -> EventKind.END
        after.inCheck() -> EventKind.CHECK
        castle -> EventKind.CASTLE
        capture -> EventKind.CAPTURE
        else -> EventKind.MOVE
    }
    return MoveEvent(serial, kind, move, true, if (capture) before[capSq] else null, if (capture) capSq else -1)
}
