package puech.moussat.netchess.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chess.engine.Color
import chess.engine.DrillGoal
import chess.engine.Endgame
import chess.engine.EndgameGen
import chess.engine.Endgames
import chess.engine.Game
import chess.engine.GameStatus
import chess.engine.Move
import chess.engine.OpeningLine
import chess.engine.OpeningLines
import chess.engine.Pgn
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Searcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.MoveEvent
import puech.moussat.netchess.R
import puech.moussat.netchess.Str
import puech.moussat.netchess.buildMoveEvent

// ---------- endgame trainer ----------

@Composable
fun EndgamesScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler { if (openId != null) openId = null else vm.openMenu() }
    val endgame = openId?.let { Endgames.byId(it) }
    ScreenScaffold(vm, theme) {
        if (endgame == null) {
            TopBar(Str.t(R.string.train_end_title), Str.t(R.string.train_end_subtitle), vm::openMenu)
            AdaptiveGrid {
                gridItems(Endgames.all, key = { it.id }) { e ->
                    val solved = vm.stat("end.${e.id}.solved") ?: 0
                    val best = vm.stat("end.${e.id}.best")
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)).clickable { openId = e.id }.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(e.title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            Stars(e.difficulty, MaterialTheme.colorScheme.primary, 10.dp)
                        }
                        Text(e.summary, fontSize = 13.sp)
                        Text(
                            if (solved == 0) Str.t(R.string.train_end_not_solved) else Str.plural(R.plurals.train_end_solved, solved) + (best?.let { " · " + Str.plural(R.plurals.train_end_best, it) } ?: ""),
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else EndgameDrill(endgame, vm, theme, onBack = { openId = null })
    }
}

@Composable
private fun EndgameDrill(endgame: Endgame, vm: GameViewModel, theme: BoardTheme, onBack: () -> Unit) {
    val painters = rememberPiecePainters()
    val ctx = LocalContext.current
    val sounds = remember { SoundPlayer(ctx) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    val scope = rememberCoroutineScope()

    var seed by rememberSaveable(endgame.id) { mutableLongStateOf(System.nanoTime()) }
    var fixedIndex by rememberSaveable(endgame.id) { mutableIntStateOf(0) }
    var attempt by rememberSaveable(endgame.id) { mutableIntStateOf(0) }
    val start = remember(endgame.id, seed, fixedIndex) {
        endgame.kind?.let { EndgameGen.random(it, java.util.Random(seed)) } ?: Position.fromFen(endgame.positions[fixedIndex].fen)
    }
    val game = remember(start, attempt) { Game(start) }
    var tick by remember(start, attempt) { mutableIntStateOf(0) }
    var outcome by remember(start, attempt) { mutableStateOf<Pair<Boolean, String>?>(null) }
    var thinking by remember(start, attempt) { mutableStateOf(false) }
    var selected by remember(start, attempt) { mutableStateOf<Int?>(null) }
    var hint by remember(start, attempt) { mutableStateOf<Move?>(null) }
    var event by remember(start, attempt) { mutableStateOf<MoveEvent?>(null) }
    var showCard by remember(start, attempt) { mutableStateOf(true) }
    var serial by remember { mutableIntStateOf(0) }
    LaunchedEffect(event?.serial) { event?.let { if (vm.look.sound) sounds.play(it.kind) } }

    val human = start.turn
    @Suppress("UNUSED_EXPRESSION") tick // read so the board refreshes after every ply
    val position = game.position
    val flipped = human == Color.BLACK

    fun finish(win: Boolean, message: String) {
        outcome = win to message
        showCard = true
        if (win) {
            vm.recordStat("end.${endgame.id}.solved", 1, increment = true)
            if (endgame.goal == DrillGoal.MATE) vm.recordStat("end.${endgame.id}.best", (game.moves.size + 1) / 2, lowerIsBetter = true)
        }
    }

    /** Looks at the position after a ply and decides whether the drill is over. Returns true if it is. */
    fun evaluate(lastMove: Move?, byHuman: Boolean): Boolean {
        val st = game.status()
        val movesUsed = (game.moves.size + 1) / 2
        if (endgame.goal == DrillGoal.PROMOTE && byHuman && lastMove?.promotion != null) {
            finish(true, Str.plural(R.plurals.train_end_promoted, movesUsed)); return true
        }
        if (st == GameStatus.CHECKMATE) {
            if (game.turn != human) finish(true, Str.plural(R.plurals.train_end_checkmate_in, movesUsed)) else finish(false, Str.t(R.string.train_end_checkmated))
            return true
        }
        if (st.isOver) {
            finish(false, if (st == GameStatus.STALEMATE) Str.t(R.string.train_end_stalemate) else Str.t(R.string.train_end_draw))
            return true
        }
        game.claimableDraw()?.let { finish(false, Str.t(R.string.train_end_claimable_draw, it.label)); return true }
        if (endgame.goal == DrillGoal.PROMOTE && game.position.board.none { it?.type == PieceType.PAWN && it.color == human }) {
            finish(false, Str.t(R.string.train_end_pawn_lost)); return true
        }
        return false
    }

    fun computerReply() {
        val g = game
        scope.launch {
            thinking = true
            delay(350)
            val pos = g.position
            val move = withContext(Dispatchers.Default) { Searcher(5, 1200).bestMove(pos, g.historyHashes()) }
            if (g !== game || move == null || outcome != null) { thinking = false; return@launch }
            val before = g.position
            g.play(move)
            serial++
            event = buildMoveEvent(serial, before, move, g.position, g.status().isOver)
            tick++
            thinking = false
            evaluate(move, false)
        }
    }

    fun humanMove(move: Move) {
        val before = game.position
        if (!game.play(move)) return
        serial++
        event = buildMoveEvent(serial, before, move, game.position, game.status().isOver)
        selected = null
        hint = null
        tick++
        if (!evaluate(move, true)) computerReply()
    }

    fun canMove() = outcome == null && !thinking && game.turn == human
    fun attemptMove(from: Int, to: Int) {
        val moves = game.legalMovesFrom(from).filter { it.to == to }
        if (moves.isEmpty()) { selected = if (game.legalMovesFrom(to).isNotEmpty()) to else null; return }
        humanMove(moves.firstOrNull { it.promotion == PieceType.QUEEN } ?: moves[0])
    }
    val tap: (Int) -> Unit = { s ->
        if (canMove()) {
            val from = selected
            if (from != null && from != s && game.legalMovesFrom(from).any { it.to == s }) attemptMove(from, s)
            else selected = if (game.legalMovesFrom(s).isNotEmpty() && s != from) s else null
        }
    }
    val dragStart: (Int) -> Boolean = { s -> if (canMove() && game.legalMovesFrom(s).isNotEmpty()) { selected = s; true } else false }
    val drop: (Int, Int) -> Unit = { f, t -> if (canMove()) { if (f != t) attemptMove(f, t) else selected = f } }

    fun requestHint() {
        if (!canMove()) return
        val pos = game.position
        val hist = game.historyHashes()
        scope.launch {
            thinking = true
            val m = withContext(Dispatchers.Default) { Searcher(6, 2500).bestMove(pos, hist) }
            thinking = false
            if (outcome == null && game.position === pos) hint = m
        }
    }
    fun undo() {
        if (thinking || game.moves.isEmpty()) return
        game.undo()
        if (game.turn != human && game.moves.isNotEmpty()) game.undo()
        outcome = null; hint = null; selected = null; event = null; tick++
    }

    val title = endgame.title
    TopBar(title, if (endgame.goal == DrillGoal.MATE) Str.t(R.string.train_end_goal_mate) else Str.t(R.string.train_end_goal_promote), onBack)
    val marks = selected?.let { s -> game.legalMovesFrom(s).map { it.to }.toSet() } ?: emptySet()
    val lastMove = game.lastMove
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val boardBlock: @Composable (Modifier) -> Unit = { m ->
            TeachBoard(
                position, vm, theme, painters, m, lastMove = lastMove, marks = if (vm.look.showLegalMoves) marks else emptySet(), arrow = hint,
                selected = selected, flipped = flipped, event = event, interactive = outcome == null,
                onSquare = tap, onDragStart = dragStart, onDrop = drop,
            )
        }
        val side: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextCard(Modifier.weight(1f, fill = false)) {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val prefix = if (endgame.positions.isNotEmpty()) Str.t(R.string.train_end_position_of, fixedIndex + 1, endgame.positions.size) + "  ·  " else ""
                        Text(prefix + Str.t(R.string.train_move_n, game.moves.size / 2 + 1) + if (thinking) "  ·  " + Str.t(R.string.train_thinking) else "", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        endgame.intro.forEach { Text(it, fontSize = 14.sp) }
                        if (endgame.positions.isNotEmpty()) Text(endgame.positions[fixedIndex].hint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    TrainAction(IconKind.BULB, Str.t(R.string.train_action_hint), !thinking && outcome == null) { requestHint() }
                    TrainAction(IconKind.UNDO, Str.t(R.string.train_action_undo), game.moves.isNotEmpty() && !thinking) { undo() }
                    TrainAction(IconKind.FLIP, Str.t(R.string.train_action_restart), true) { if (!thinking) attempt++ }
                    TrainAction(IconKind.PLUS, if (endgame.kind != null) Str.t(R.string.train_action_new) else Str.t(R.string.train_action_next), true) {
                        if (!thinking) { if (endgame.kind != null) seed = System.nanoTime() else fixedIndex = (fixedIndex + 1) % endgame.positions.size }
                    }
                }
            }
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                boardBlock(Modifier.width(minOf(maxH - 8.dp, maxW * 0.55f)).align(Alignment.CenterVertically))
                side(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                boardBlock(Modifier.fillMaxWidth().widthIn(max = 720.dp))
                side(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }

    outcome?.let { (win, message) ->
        if (showCard) AlertDialog(
            onDismissRequest = { showCard = false },
            title = { Text(if (win) Str.t(R.string.train_end_well_done) else Str.t(R.string.train_end_not_this_time)) },
            text = { Text(message) },
            confirmButton = {
                TextButton({
                    if (win) { if (endgame.kind != null) seed = System.nanoTime() else fixedIndex = (fixedIndex + 1) % endgame.positions.size } else attempt++
                }) { Text(if (win) (if (endgame.kind != null) Str.t(R.string.train_end_another_position) else Str.t(R.string.train_end_next_position)) else Str.t(R.string.train_end_try_again)) }
            },
            dismissButton = { TextButton({ showCard = false }) { Text(Str.t(R.string.train_end_view_board)) } },
        )
    }
}

@Composable
private fun TrainAction(icon: IconKind, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        RoundIcon(icon, 46.dp, enabled, onClick = onClick)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------- opening trainer ----------

@Composable
fun OpeningsScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var practice by rememberSaveable { mutableStateOf(false) }
    BackHandler { if (openId != null) { openId = null; practice = false } else vm.openMenu() }
    val line = openId?.let { OpeningLines.byId(it) }
    ScreenScaffold(vm, theme) {
        if (line == null) {
            TopBar(Str.t(R.string.train_open_title), Str.t(R.string.train_open_subtitle), vm::openMenu)
            AdaptiveGrid {
                fullItem {
                    FilledTonalButton({ val l = OpeningLines.all.random(); openId = l.id; practice = true }, Modifier.fillMaxWidth()) { Text(Str.t(R.string.train_open_random_drill)) }
                }
                for (side in listOf(Color.WHITE, Color.BLACK)) {
                    fullItem("h-$side") {
                        Text(if (side == Color.WHITE) Str.t(R.string.train_open_play_as_white) else Str.t(R.string.train_open_play_as_black), fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    }
                    gridItems(OpeningLines.all.filter { it.youPlay == side }, key = { it.id }) { o ->
                        val best = vm.stat("open.${o.id}")
                        Column(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)).clickable { openId = o.id; practice = false }.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(o.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Stars(o.difficulty, MaterialTheme.colorScheme.primary, 10.dp)
                            }
                            Text(o.family, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(o.idea, fontSize = 13.sp, maxLines = 2)
                            if (best != null) Text(Str.t(R.string.train_open_best_accuracy, best), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else OpeningTrainer(line, vm, theme, practice, onMode = { practice = it }, onBack = { openId = null; practice = false }, onOpen = { openId = it; practice = false })
    }
}

@Composable
private fun OpeningTrainer(
    line: OpeningLine, vm: GameViewModel, theme: BoardTheme, practice: Boolean,
    onMode: (Boolean) -> Unit, onBack: () -> Unit, onOpen: (String) -> Unit,
) {
    val painters = rememberPiecePainters()
    val ctx = LocalContext.current
    val sounds = remember { SoundPlayer(ctx) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    val scope = rememberCoroutineScope()
    val book = remember(line.id) { line.game() }
    val total = book.moves.size
    val flipped = line.youPlay == Color.BLACK
    var run by remember(line.id, practice) { mutableIntStateOf(0) }

    // study state
    var studyPly by rememberSaveable(line.id) { mutableIntStateOf(0) }
    var studyForward by remember { mutableStateOf(false) }

    // practice state
    val game = remember(line.id, practice, run) { Game() }
    var tick by remember(line.id, practice, run) { mutableIntStateOf(0) }
    var selected by remember(line.id, practice, run) { mutableStateOf<Int?>(null) }
    var message by remember(line.id, practice, run) { mutableStateOf<String?>(null) }
    var hint by remember(line.id, practice, run) { mutableStateOf<Move?>(null) }
    var mistakesHere by remember(line.id, practice, run) { mutableIntStateOf(0) }
    var correct by remember(line.id, practice, run) { mutableIntStateOf(0) }
    var asked by remember(line.id, practice, run) { mutableIntStateOf(0) }
    var finished by remember(line.id, practice, run) { mutableStateOf(false) }
    var waiting by remember(line.id, practice, run) { mutableStateOf(false) }
    var event by remember(line.id, practice, run) { mutableStateOf<MoveEvent?>(null) }
    var serial by remember { mutableIntStateOf(0) }
    LaunchedEffect(event?.serial) { event?.let { if (vm.look.sound) sounds.play(it.kind) } }

    fun playBook(ply: Int) {
        val before = game.position
        val m = book.moves[ply]
        game.play(m)
        serial++
        event = buildMoveEvent(serial, before, m, game.position, false)
        tick++
    }
    fun checkEnd() {
        if (game.moves.size >= total) {
            finished = true
            val pct = if (asked == 0) 100 else correct * 100 / asked
            vm.recordStat("open.${line.id}", pct, lowerIsBetter = false)
            vm.recordStat("open.${line.id}.done", 1, increment = true)
        }
    }
    fun opponentTurn() {
        if (game.moves.size >= total) { checkEnd(); return }
        val g = game
        scope.launch {
            waiting = true
            delay(550)
            if (g === game && game.moves.size < total && game.turn != line.youPlay) { playBook(game.moves.size) }
            waiting = false
            if (g === game) checkEnd()
        }
    }
    LaunchedEffect(line.id, practice, run) {
        // when Black practises, White's first move is played by the computer
        if (practice && line.youPlay == Color.BLACK && game.moves.isEmpty()) opponentTurn()
    }

    @Suppress("UNUSED_EXPRESSION") tick
    fun canMove() = practice && !finished && !waiting && game.turn == line.youPlay && game.moves.size < total
    fun tryMove(from: Int, to: Int) {
        val moves = game.legalMovesFrom(from).filter { it.to == to }
        if (moves.isEmpty()) { selected = if (game.legalMovesFrom(to).isNotEmpty()) to else null; return }
        val expected = book.moves[game.moves.size]
        val pick = moves.firstOrNull { it == expected }
        selected = null
        if (pick != null) {
            asked++
            if (mistakesHere == 0) correct++
            mistakesHere = 0; hint = null; message = line.noteAt(game.moves.size + 1, book.san[game.moves.size])
            playBook(game.moves.size)
            if (game.moves.size >= total) checkEnd() else opponentTurn()
        } else {
            mistakesHere++
            val bookSan = book.san[game.moves.size]
            when {
                mistakesHere == 1 -> message = Str.t(R.string.train_open_not_book)
                mistakesHere == 2 -> { message = Str.t(R.string.train_open_look_arrow); hint = expected }
                else -> {
                    asked++
                    message = Str.t(R.string.train_open_book_move_is, bookSan)
                    mistakesHere = 0; hint = null
                    playBook(game.moves.size)
                    if (game.moves.size >= total) checkEnd() else opponentTurn()
                }
            }
        }
    }
    val tap: (Int) -> Unit = { s ->
        if (canMove()) {
            val from = selected
            if (from != null && from != s && game.legalMovesFrom(from).any { it.to == s }) tryMove(from, s)
            else selected = if (game.legalMovesFrom(s).isNotEmpty() && s != from) s else null
        }
    }
    val dragStart: (Int) -> Boolean = { s -> if (canMove() && game.legalMovesFrom(s).isNotEmpty()) { selected = s; true } else false }
    val drop: (Int, Int) -> Unit = { f, t -> if (canMove()) { if (f != t) tryMove(f, t) else selected = f } }

    TopBar(line.name, if (line.youPlay == Color.WHITE) Str.t(R.string.train_open_you_play_white) else Str.t(R.string.train_open_you_play_black), onBack)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        FilterChip(!practice, { onMode(false) }, label = { Text(Str.t(R.string.train_open_mode_study)) })
        FilterChip(practice, { onMode(true) }, label = { Text(Str.t(R.string.train_open_mode_practice)) })
    }

    val position = if (practice) game.position else book.positionAt(studyPly)
    val lastMove = if (practice) game.lastMove else if (studyPly > 0) book.moves[studyPly - 1] else null
    val studyEvent = if (!practice && studyForward && lastMove != null) buildMoveEvent(line.id.hashCode() * 31 + studyPly, book.positionAt(studyPly - 1), lastMove, position, false) else null
    LaunchedEffect(studyEvent?.serial) { studyEvent?.let { if (vm.look.sound) sounds.play(it.kind) } }
    val marks = if (practice) selected?.let { s -> game.legalMovesFrom(s).map { it.to }.toSet() } ?: emptySet() else emptySet()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val boardBlock: @Composable (Modifier) -> Unit = { m ->
            TeachBoard(
                position, vm, theme, painters, m, lastMove = lastMove, marks = if (vm.look.showLegalMoves) marks else emptySet(), arrow = if (practice) hint else null,
                selected = if (practice) selected else null, flipped = flipped, event = if (practice) event else studyEvent, interactive = practice && !finished,
                onSquare = tap, onDragStart = dragStart, onDrop = drop,
            )
        }
        val side: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextCard(Modifier.weight(1f, fill = false)) {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!practice) {
                            val san = if (studyPly > 0) book.san[studyPly - 1] else null
                            Text(if (studyPly == 0) Str.t(R.string.train_open_the_idea) else "${(studyPly + 1) / 2}${if (studyPly % 2 == 1) "." else "…"} $san", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            Text(if (studyPly == 0) line.idea else (line.noteAt(studyPly, san ?: "") ?: Str.t(R.string.train_open_natural_move)), fontSize = 14.sp)
                            if (studyPly == total) Text(Str.t(R.string.train_open_end_of_line), fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("${Str.t(R.string.train_move_n, game.moves.size / 2 + 1)}  ·  ${if (waiting) Str.t(R.string.train_open_status_opponent) else if (game.turn == line.youPlay) Str.t(R.string.train_open_status_your_move) else ""}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            Text(if (line.youPlay == Color.WHITE) Str.t(R.string.train_open_play_book_white) else Str.t(R.string.train_open_play_book_black), fontSize = 14.sp)
                            message?.let { Text(it, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (hint != null || message == Str.t(R.string.train_open_not_book)) CheckRed else MaterialTheme.colorScheme.primary) }
                            if (asked > 0) Text(Str.t(R.string.train_open_accuracy_so_far, correct * 100 / asked), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (!practice) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        RoundIcon(IconKind.SKIP_BACK, 44.dp, studyPly > 0) { studyForward = false; studyPly = 0 }
                        RoundIcon(IconKind.STEP_BACK, 44.dp, studyPly > 0) { studyForward = false; studyPly-- }
                        RoundIcon(IconKind.STEP_FWD, 56.dp, studyPly < total, strong = true) { studyForward = true; studyPly++ }
                        RoundIcon(IconKind.SKIP_FWD, 44.dp, studyPly < total) { studyForward = false; studyPly = total }
                    }
                    Button({ onMode(true) }, Modifier.fillMaxWidth()) { Text(Str.t(R.string.train_open_practise_line), fontWeight = FontWeight.Bold) }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        TrainAction(IconKind.BULB, Str.t(R.string.train_action_hint), canMove()) { hint = book.moves[game.moves.size]; mistakesHere = maxOf(mistakesHere, 1) }
                        TrainAction(IconKind.FLIP, Str.t(R.string.train_action_restart), true) { run++ }
                        TrainAction(IconKind.BOOK, Str.t(R.string.train_action_study), true) { onMode(false) }
                    }
                }
            }
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                boardBlock(Modifier.width(minOf(maxH - 8.dp, maxW * 0.55f)).align(Alignment.CenterVertically))
                side(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                boardBlock(Modifier.fillMaxWidth().widthIn(max = 720.dp))
                side(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }

    if (practice && finished) {
        val pct = if (asked == 0) 100 else correct * 100 / asked
        val next = OpeningLines.all.getOrNull(OpeningLines.all.indexOfFirst { it.id == line.id } + 1)
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (pct == 100) Str.t(R.string.train_open_perfect) else Str.t(R.string.train_open_line_complete)) },
            text = { Text(Str.t(R.string.train_open_accuracy_result, pct, correct, asked)) },
            confirmButton = { TextButton({ run++ }) { Text(Str.t(R.string.train_open_practise_again)) } },
            dismissButton = {
                Row {
                    TextButton({ vm.playFromPosition(game.position.toFen()) }) { Text(Str.t(R.string.train_open_play_on)) }
                    if (next != null) TextButton({ onOpen(next.id) }) { Text(Str.t(R.string.train_open_next_opening)) }
                    TextButton(onBack) { Text(Str.t(R.string.train_open_all)) }
                }
            },
        )
    }
}
