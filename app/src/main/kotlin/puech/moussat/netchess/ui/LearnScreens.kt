package puech.moussat.netchess.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chess.engine.Color
import chess.engine.GameStatus
import chess.engine.GreatGame
import chess.engine.GreatGames
import chess.engine.Lesson
import chess.engine.LessonStep
import chess.engine.Lessons
import chess.engine.Move
import chess.engine.PieceGuide
import chess.engine.PieceInfo
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import kotlinx.coroutines.delay
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.MoveEvent
import puech.moussat.netchess.R
import puech.moussat.netchess.Str
import puech.moussat.netchess.buildMoveEvent
import puech.moussat.netchess.previewState

// ---------- shared pieces ----------

/** One column on a phone, two or more on a tablet. */
@Composable
internal fun AdaptiveGrid(content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        GridCells.Adaptive(340.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp), content = content,
    )
}

/** A grid item that spans every column (section headers, big cards). */
internal fun LazyGridScope.fullItem(key: Any? = null, content: @Composable LazyGridItemScope.() -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, content = content)

@Composable
internal fun ScreenScaffold(vm: GameViewModel, theme: BoardTheme, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DecorLayer(theme, vm.look.decorations, vm.look.animations, Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 14.dp, vertical = 8.dp), content = content)
    }
}

@Composable
internal fun TopBar(title: String, subtitle: String?, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(IconKind.BACK, 40.dp, onClick = onBack)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
internal fun RoundIcon(kind: IconKind, size: Dp, enabled: Boolean = true, strong: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).alpha(if (enabled) 1f else 0.35f)
            .background(if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        ChessIcon(kind, if (strong) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer, size * 0.56f)
    }
}

@Composable
internal fun TextCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), content = content,
    )
}

/** A read-only (or task-driven) board for lessons, replays and the piece guide. */
@Composable
internal fun TeachBoard(
    position: Position, vm: GameViewModel, theme: BoardTheme, painters: PiecePainters, modifier: Modifier,
    lastMove: Move? = null, marks: Set<Int> = emptySet(), arrow: Move? = null, selected: Int? = null,
    flipped: Boolean = false, event: MoveEvent? = null, interactive: Boolean = false,
    onSquare: (Int) -> Unit = {}, onDragStart: (Int) -> Boolean = { false }, onDrop: (Int, Int) -> Unit = { _, _ -> },
) {
    val look: AppSettings = vm.look
    val check = if (position.inCheck()) position.kingSquare(position.turn) else null
    val state = previewState(position, lastMove).copy(targets = marks, hint = arrow, selected = selected, flipped = flipped, checkSquare = check)
    FramedBoard(theme, look, modifier) {
        BoardView(state, painters, theme, look, event, onSquare, onDragStart, onDrop, Modifier.fillMaxWidth(), interactive = interactive)
    }
}

internal fun sq(name: String) = Sq.parse(name)

// ---------- great games (cinematic mode) ----------

@Composable
fun GamesScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler { if (openId != null) openId = null else vm.openMenu() }
    val game = openId?.let { GreatGames.byId(it) }
    ScreenScaffold(vm, theme) {
        if (game == null) GameList(vm, onOpen = { openId = it.id }, onBack = vm::openMenu)
        else GamePlayer(game, vm, theme, onBack = { openId = null })
    }
}

@Composable
private fun GameList(vm: GameViewModel, onOpen: (GreatGame) -> Unit, onBack: () -> Unit) {
    TopBar(Str.t(R.string.learn_games_title), Str.t(R.string.learn_games_subtitle), onBack)
    AdaptiveGrid {
        val groups = GreatGames.all.groupBy { it.category }
        for ((cat, games) in groups) {
            fullItem("h-$cat") { Text(cat, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp)) }
            gridItems(games, key = { it.id }) { g ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)).clickable { onOpen(g) }.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(g.title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        ChessIcon(IconKind.PLAY, MaterialTheme.colorScheme.primary, 22.dp)
                    }
                    Text(
                        Str.t(R.string.learn_game_players, g.white, g.black) + if (g.year > 0) " · ${g.year}" else "",
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(g.blurb, fontSize = 13.sp, maxLines = 3)
                }
            }
        }
    }
}

@Composable
private fun GamePlayer(game: GreatGame, vm: GameViewModel, theme: BoardTheme, onBack: () -> Unit) {
    val painters = rememberPiecePainters()
    val iconPainters = rememberPiecePainters()
    val ctx = LocalContext.current
    val sounds = remember { SoundPlayer(ctx) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    val parsed = remember(game.id) { game.game() }
    val total = parsed.moves.size
    var ply by rememberSaveable(game.id) { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var speed by rememberSaveable { mutableIntStateOf(1) }
    var forward by remember { mutableStateOf(false) }

    val note = game.notes[ply]
    LaunchedEffect(playing, ply, speed) {
        if (!playing) return@LaunchedEffect
        val base = longArrayOf(2600, 1700, 800)[speed]
        val perChar = longArrayOf(70, 45, 20)[speed]
        delay(base + (note?.length ?: 0) * perChar)
        if (ply < total) { forward = true; ply++ } else playing = false
    }
    fun go(target: Int, step: Boolean) { forward = step; ply = target.coerceIn(0, total) }

    val position = parsed.positionAt(ply)
    val lastMove = if (ply > 0) parsed.moves[ply - 1] else null
    val event = if (forward && lastMove != null) {
        val after = position
        val over = ply == total && after.legalMoves().isEmpty()
        buildMoveEvent(game.id.hashCode() * 131 + ply, parsed.positionAt(ply - 1), lastMove, after, over)
    } else null
    LaunchedEffect(event?.serial) { if (event != null && vm.look.sound) sounds.play(event.kind) }

    LaunchedEffect(ply == total && total > 0) { if (ply == total && total > 0) vm.recordStat("watched.${game.id}", 1, lowerIsBetter = false) }
    val san = if (ply > 0) parsed.san[ply - 1] else null
    val moveLabel = if (ply == 0) Str.t(R.string.learn_game_start) else "${(ply + 1) / 2}${if (ply % 2 == 1) "." else "…"} $san"
    val text = when {
        ply == 0 -> game.blurb
        ply == total -> (note?.let { it + "\n\n" } ?: "") + Str.t(R.string.learn_game_result, game.result, game.takeaway)
        else -> note ?: ""
    }

    TopBar(game.title, Str.t(R.string.learn_game_players, game.white, game.black) + if (game.year > 0) " · ${game.year}" else "", onBack)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val board: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(game.black, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                TeachBoard(position, vm, theme, painters, Modifier.fillMaxWidth(), lastMove = lastMove, event = event)
                Text(game.white, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
        val commentary: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextCard(Modifier.weight(1f, fill = false).heightIn(min = 96.dp)) {
                    Crossfade(ply, label = "note") {
                        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(moveLabel, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            if (text.isNotEmpty()) Text(text, fontSize = 14.sp)
                        }
                    }
                }
                Slider(ply.toFloat(), { go(it.toInt(), false) }, valueRange = 0f..total.toFloat(), modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    RoundIcon(IconKind.SKIP_BACK, 44.dp, ply > 0) { playing = false; go(0, false) }
                    RoundIcon(IconKind.STEP_BACK, 44.dp, ply > 0) { playing = false; go(ply - 1, false) }
                    RoundIcon(if (playing) IconKind.PAUSE else IconKind.PLAY, 60.dp, strong = true) {
                        if (!playing && ply >= total) go(0, false)
                        playing = !playing
                    }
                    RoundIcon(IconKind.STEP_FWD, 44.dp, ply < total) { playing = false; go(ply + 1, true) }
                    RoundIcon(IconKind.SKIP_FWD, 44.dp, ply < total) { playing = false; go(total, false) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(Str.t(R.string.learn_game_speed_slow), Str.t(R.string.learn_game_speed_normal), Str.t(R.string.learn_game_speed_fast)).forEachIndexed { i, label ->
                        FilterChip(speed == i, { speed = i }, label = { Text(label) })
                    }
                    Spacer(Modifier.weight(1f))
                    FilledTonalButton({ vm.playFromPosition(position.toFen()) }, enabled = ply in 1 until total || ply == 0) { Text(Str.t(R.string.learn_game_play_on)) }
                }
            }
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                board(Modifier.width(minOf(maxH - 8.dp, maxW * 0.5f)).align(Alignment.CenterVertically))
                commentary(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                board(Modifier.fillMaxWidth().widthIn(max = 720.dp))
                commentary(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}

// ---------- learning mode ----------

@Composable
fun LearnScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    var lessonId by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler { if (lessonId != null) lessonId = null else vm.openMenu() }
    val lesson = lessonId?.let { Lessons.byId(it) }
    ScreenScaffold(vm, theme) {
        if (lesson == null) {
            TopBar(Str.t(R.string.learn_title), Str.plural(R.plurals.learn_lessons_completed, Lessons.all.size, vm.lessonsDone.size, Lessons.all.size), vm::openMenu)
            LinearProgressIndicator(progress = { vm.lessonsDone.size.toFloat() / Lessons.all.size }, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp))
            AdaptiveGrid {
                items(Lessons.all.size) { i ->
                    val l = Lessons.all[i]
                    val done = l.id in vm.lessonsDone
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)).clickable { lessonId = l.id }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(38.dp).clip(CircleShape).background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) ChessIcon(IconKind.CHECK, MaterialTheme.colorScheme.onPrimary, 22.dp)
                            else Text("${i + 1}", fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(l.title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(l.summary, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(Str.plural(R.plurals.learn_steps, l.steps.size), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else LessonPlayer(lesson, vm, theme, onList = { lessonId = null }, onNext = { id -> lessonId = id })
    }
}

@Composable
private fun LessonPlayer(lesson: Lesson, vm: GameViewModel, theme: BoardTheme, onList: () -> Unit, onNext: (String?) -> Unit) {
    val painters = rememberPiecePainters()
    val ctx = LocalContext.current
    val sounds = remember { SoundPlayer(ctx) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    var index by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var finished by rememberSaveable(lesson.id) { mutableStateOf(false) }
    val step = lesson.steps[index]

    // task state, reset for every step
    var pos by remember(lesson.id, index) { mutableStateOf(Position.fromFen(step.fen)) }
    var selected by remember(lesson.id, index) { mutableStateOf<Int?>(null) }
    var done by remember(lesson.id, index) { mutableStateOf(step is LessonStep.Info) }
    var wrong by remember(lesson.id, index) { mutableIntStateOf(0) }
    var message by remember(lesson.id, index) { mutableStateOf<String?>(null) }
    var event by remember(lesson.id, index) { mutableStateOf<MoveEvent?>(null) }
    var lastMove by remember(lesson.id, index) { mutableStateOf<Move?>(null) }
    var serial by remember { mutableIntStateOf(0) }
    LaunchedEffect(event?.serial) { event?.let { if (vm.look.sound) sounds.play(it.kind) } }

    fun accepted(m: Move): Boolean = step is LessonStep.Task && (step.anyLegal || m.uci in step.accept)
    fun apply(m: Move) {
        val before = pos
        val after = before.makeMove(m)
        serial++
        event = buildMoveEvent(lesson.id.hashCode() * 977 + index * 31 + serial, before, m, after, over = false)
        lastMove = m
        pos = after
        selected = null
        done = true
        message = (step as LessonStep.Task).success
    }
    fun attempt(from: Int, to: Int) {
        val task = step as? LessonStep.Task ?: return
        if (done) return
        val moves = pos.legalMovesFrom(from).filter { it.to == to }
        if (moves.isEmpty()) {
            selected = if (pos.legalMovesFrom(to).isNotEmpty()) to else null
            return
        }
        val pick = moves.firstOrNull { accepted(it) && it.promotion == chess.engine.PieceType.QUEEN } ?: moves.firstOrNull { accepted(it) }
        if (pick != null) apply(pick)
        else {
            wrong++
            selected = null
            message = if (wrong >= 2) task.hint else Str.t(R.string.learn_not_quite)
        }
    }
    val tapSquare: (Int) -> Unit = { s ->
        if (step is LessonStep.Task && !done) {
            val from = selected
            if (from != null && from != s && pos.legalMovesFrom(from).any { it.to == s }) attempt(from, s)
            else selected = if (pos.legalMovesFrom(s).isNotEmpty() && s != from) s else null
        }
    }
    val dragStart: (Int) -> Boolean = { s ->
        if (step is LessonStep.Task && !done && pos.legalMovesFrom(s).isNotEmpty()) { selected = s; true } else false
    }
    val drop: (Int, Int) -> Unit = { from, to -> if (from != to) attempt(from, to) else selected = from }

    val marks: Set<Int> = when (step) {
        is LessonStep.Info -> step.marks.map { sq(it) }.toSet()
        is LessonStep.Task -> selected?.let { s -> pos.legalMovesFrom(s).map { it.to }.toSet() } ?: emptySet()
    }
    val arrow: Move? = when (step) {
        is LessonStep.Info -> step.arrow?.let { Move(sq(it.first), sq(it.second)) }
        is LessonStep.Task -> if (wrong >= 2 && !done) step.accept.firstOrNull()?.let { Move.fromUci(it) }
            ?: pos.legalMoves().firstOrNull() else null
    }
    val flipped = Position.fromFen(step.fen).turn == Color.BLACK

    TopBar(lesson.title, Str.t(R.string.learn_step_of, index + 1, lesson.steps.size), onList)
    LinearProgressIndicator(progress = { (index + 1f) / lesson.steps.size }, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp))

    if (finished) {
        val next = Lessons.all.getOrNull(Lessons.all.indexOfFirst { it.id == lesson.id } + 1)
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                ChessIcon(IconKind.CHECK, MaterialTheme.colorScheme.onPrimary, 56.dp)
            }
            Spacer(Modifier.height(16.dp))
            Text(Str.t(R.string.learn_lesson_complete), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text(lesson.title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            if (next != null) Button({ onNext(next.id) }, Modifier.fillMaxWidth().widthIn(max = 360.dp)) { Text(Str.t(R.string.learn_next_lesson, next.title), fontWeight = FontWeight.Bold) }
            FilledTonalButton(onList, Modifier.fillMaxWidth().widthIn(max = 360.dp)) { Text(Str.t(R.string.learn_all_lessons)) }
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val boardBlock: @Composable (Modifier) -> Unit = { m ->
            TeachBoard(
                pos, vm, theme, painters, m, lastMove = lastMove, marks = marks, arrow = arrow, selected = selected,
                flipped = flipped, event = event, interactive = step is LessonStep.Task && !done,
                onSquare = tapSquare, onDragStart = dragStart, onDrop = drop,
            )
        }
        val textBlock: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TextCard(Modifier.weight(1f, fill = false)) {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (step is LessonStep.Task) Text(Str.t(R.string.learn_your_turn), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Text(step.text, fontSize = 15.sp)
                        message?.let {
                            Text(it, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (done) MaterialTheme.colorScheme.primary else CheckRed)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton({ if (index > 0) index-- }, enabled = index > 0) { Text(Str.t(R.string.learn_back)) }
                    Spacer(Modifier.weight(1f))
                    if (step is LessonStep.Task && !done) TextButton({ done = true; message = Str.t(R.string.learn_skipped) }) { Text(Str.t(R.string.learn_skip)) }
                    Button({
                        if (index < lesson.steps.size - 1) index++ else { vm.markLessonDone(lesson.id); finished = true }
                    }, enabled = done) { Text(if (index < lesson.steps.size - 1) Str.t(R.string.learn_next) else Str.t(R.string.learn_finish), fontWeight = FontWeight.Bold) }
                }
            }
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                boardBlock(Modifier.width(minOf(maxH - 8.dp, maxW * 0.55f)).align(Alignment.CenterVertically))
                textBlock(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                boardBlock(Modifier.fillMaxWidth().widthIn(max = 720.dp))
                textBlock(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}

// ---------- piece guide ----------

@Composable
fun GuideScreen(vm: GameViewModel) {
    val theme = Themes.resolve(vm.look)
    BackHandler { vm.openMenu() }
    val painters = rememberPiecePainters()
    var selected by rememberSaveable { mutableStateOf(PieceType.PAWN.name) }
    val info = PieceGuide.of(PieceType.valueOf(selected))
    ScreenScaffold(vm, theme) {
        TopBar(Str.t(R.string.learn_guide_title), Str.t(R.string.learn_guide_subtitle), vm::openMenu)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PieceGuide.all.forEach { p -> FilterChip(selected == p.type.name, { selected = p.type.name }, label = { Text(p.name) }) }
        }
        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
            val demo: @Composable (Modifier) -> Unit = { m -> GuideDemo(info, vm, theme, painters, m) }
            val details: @Composable (Modifier) -> Unit = { m -> GuideDetails(info, m) }
            if (landscape) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    demo(Modifier.width(minOf(maxH - 8.dp, maxW * 0.5f)).align(Alignment.CenterVertically))
                    details(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    demo(Modifier.fillMaxWidth().widthIn(max = 680.dp))
                    details(Modifier.fillMaxWidth().weight(1f))
                }
            }
        }
    }
}

@Composable
private fun GuideDemo(info: PieceInfo, vm: GameViewModel, theme: BoardTheme, painters: PiecePainters, modifier: Modifier) {
    val start = remember(info.type) { Position.fromFen(info.demoFen) }
    val from = sq(info.square)
    val moves = remember(info.type) { start.legalMovesFrom(from) }
    var shown by remember(info.type) { mutableStateOf(start) }
    var event by remember(info.type) { mutableStateOf<MoveEvent?>(null) }
    var last by remember(info.type) { mutableStateOf<Move?>(null) }
    LaunchedEffect(info.type) {
        var n = 0
        var serial = info.type.ordinal * 1000
        while (true) {
            delay(900)
            val m = moves[n % moves.size]
            n++
            val after = start.makeMove(m)
            serial++
            event = buildMoveEvent(serial, start, m, after, false)
            last = m
            shown = after
            delay(1300)
            shown = start
            event = null
            last = null
        }
    }
    TeachBoard(shown, vm, theme, painters, modifier, lastMove = last, marks = if (shown === start) moves.map { it.to }.toSet() else emptySet(), selected = from.takeIf { shown === start }, event = event)
}

@Composable
private fun GuideDetails(info: PieceInfo, modifier: Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(info.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Box(Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text(info.points, fontWeight = FontWeight.Bold)
            }
        }
        InfoBlock(Str.t(R.string.learn_guide_how_it_moves), info.moves)
        InfoBlock(Str.t(R.string.learn_guide_special), info.special)
        InfoBlock(Str.t(R.string.learn_guide_tip), info.tip)
        Text(Str.t(R.string.learn_guide_dots_note), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoBlock(title: String, body: String) {
    TextCard {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Text(body, fontSize = 14.sp)
    }
}

/** Shown when a piece is long-pressed during a game. */
@Composable
fun PieceInfoDialog(type: PieceType, onClose: () -> Unit) {
    val info = PieceGuide.of(type)
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("${info.name}  ·  ${info.points}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(info.moves)
                Text(info.special, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Str.t(R.string.learn_guide_tip_line, info.tip), fontWeight = FontWeight.SemiBold)
            }
        },
        confirmButton = { TextButton(onClose) { Text(Str.t(R.string.learn_guide_close)) } },
    )
}
