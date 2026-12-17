package puech.moussat.netchess.ui

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as GColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chess.engine.Color
import chess.engine.Game
import chess.engine.Piece
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import kotlinx.coroutines.delay
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.Category
import puech.moussat.netchess.GameSettings
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.MenuSort
import puech.moussat.netchess.Mode
import puech.moussat.netchess.PuzzleKind
import puech.moussat.netchess.R
import puech.moussat.netchess.SavedGame
import puech.moussat.netchess.Screen
import puech.moussat.netchess.Str

private val categoryColor = mapOf(
    Category.MASTER to GColor(0xFF7E57C2), Category.STRONG to GColor(0xFFE53935), Category.CLUB to GColor(0xFFFB8C00),
    Category.CASUAL to GColor(0xFF1E88E5), Category.BEGINNER to GColor(0xFF43A047),
    Category.TWO_PLAYERS to GColor(0xFF00897B), Category.PUZZLES to GColor(0xFFFFB300),
)

/** Root of the app: crossfades between the animated main menu and the game. */
@Composable
fun ChessApp(vm: GameViewModel) {
    Box(Modifier.fillMaxSize()) {
    androidx.compose.animation.Crossfade(vm.screen, animationSpec = tween(300), label = "screen") { screen ->
        when (screen) {
            Screen.MENU -> MainMenu(vm)
            Screen.GAME -> GameScreen(vm)
            Screen.GAMES -> GamesScreen(vm)
            Screen.LEARN -> LearnScreen(vm)
            Screen.GUIDE -> GuideScreen(vm)
            Screen.ENDGAMES -> EndgamesScreen(vm)
            Screen.OPENINGS -> OpeningsScreen(vm)
            Screen.ACHIEVEMENTS -> AchievementsScreen(vm)
        }
    }
    AchievementBanner(vm)
    }
}

/** Two menu buttons side by side; stacked one per row when the text is large. */
@Composable
private fun PairRow(stack: Boolean, a: @Composable (Modifier) -> Unit, b: @Composable (Modifier) -> Unit) {
    if (stack) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { a(Modifier.fillMaxWidth()); b(Modifier.fillMaxWidth()) }
    } else {
        Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            a(Modifier.weight(1f).fillMaxHeight()); b(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun Staggered(index: Int, appeared: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = appeared,
        enter = fadeIn(tween(450, delayMillis = 350 + index * 90)) +
            slideInVertically(tween(450, delayMillis = 350 + index * 90)) { it / 3 },
    ) { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainMenu(vm: GameViewModel) {
    val look = vm.look
    val theme = Themes.resolve(look)
    val painters = rememberPiecePainters()
    // separate painter instances per size: a vector painter shared between sizes in one frame can ghost
    val thumbPainters = rememberPiecePainters()
    val settingsPainters = rememberPiecePainters()
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    var showNew by remember { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<SavedGame?>(null) }
    val current = remember(vm.ui, vm.screen) { vm.currentSnapshot() }
    val stack = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    val bg = MaterialTheme.colorScheme.background

    Box(Modifier.fillMaxSize().background(bg)) {
        DecorLayer(theme, look.decorations, look.animations, Modifier.fillMaxSize())
        val left: LazyListScope.() -> Unit = {
            item { Logo(theme, painters, appeared) }

            item {
                Column(Modifier.widthIn(max = 520.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (current != null) Staggered(0, appeared) {
                        SavedCard(current, theme, thumbPainters, highlight = true, title = Str.t(R.string.menu_continue), onClick = vm::continueCurrent, onDelete = null)
                    }
                    Staggered(1, appeared) {
                        MenuButton(IconKind.PLUS, Str.t(R.string.menu_new_game), Str.t(R.string.menu_new_game_subtitle), strong = true) { showNew = true }
                    }
                    Staggered(2, appeared) {
                        PairRow(stack, { m -> MenuButton(IconKind.PUZZLE, Str.t(R.string.menu_daily_puzzle), vm.currentStreak().let { s -> if (vm.dailySolvedToday()) Str.plural(R.plurals.menu_solved_today_streak, s) else if (s > 0) Str.plural(R.plurals.menu_keep_streak, s) else Str.t(R.string.menu_start_streak) }, strong = false, modifier = m) {
                                vm.startFromMenu(GameSettings(Mode.PUZZLE, Color.WHITE, vm.currentSettings().level, vm.currentSettings().timeControl, PuzzleKind.DAILY))
                            } }, { m -> MenuButton(IconKind.BOOK, Str.t(R.string.menu_learn), null, strong = false, modifier = m) { vm.openScreen(Screen.LEARN) } })
                    }
                    Staggered(3, appeared) {
                        PairRow(stack, { m -> MenuButton(IconKind.FILM, Str.t(R.string.menu_great_games), null, strong = false, modifier = m) { vm.openScreen(Screen.GAMES) } }, { m -> MenuButton(IconKind.INFO, Str.t(R.string.menu_piece_guide), null, strong = false, modifier = m) { vm.openScreen(Screen.GUIDE) } })
                    }
                    Staggered(4, appeared) {
                        PairRow(stack, { m -> MenuButton(IconKind.FLAG, Str.t(R.string.menu_endgame_trainer), null, strong = false, modifier = m) { vm.openScreen(Screen.ENDGAMES) } }, { m -> MenuButton(IconKind.ROUTE, Str.t(R.string.menu_opening_trainer), null, strong = false, modifier = m) { vm.openScreen(Screen.OPENINGS) } })
                    }
                    Staggered(5, appeared) {
                        PairRow(stack, { m -> MenuButton(IconKind.CLOCK, Str.t(R.string.menu_history), null, strong = false, modifier = m) { showHistory = true } }, { m -> MenuButton(IconKind.TROPHY, Str.t(R.string.menu_trophies), null, strong = false, modifier = m) { vm.openScreen(Screen.ACHIEVEMENTS) } })
                    }
                }
            }

        }
        val right: LazyListScope.() -> Unit = {
            // paused games
            item {
                Staggered(6, appeared) {
                    Column(Modifier.widthIn(max = 520.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(Str.t(R.string.menu_paused_games), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        if (vm.library.isEmpty()) {
                            Text(
                                Str.t(R.string.menu_paused_empty),
                                fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MenuSort.entries.forEach { s ->
                                    FilterChip(vm.menuSort == s, { vm.changeMenuSort(s) }, label = { Text(s.label) })
                                }
                            }
                        }
                    }
                }
            }

            val sorted = when (vm.menuSort) {
                MenuSort.DIFFICULTY -> vm.library.sortedWith(compareBy<SavedGame> { it.category.ordinal }.thenByDescending { it.savedAt })
                MenuSort.RECENT -> vm.library.sortedByDescending { it.savedAt }
                MenuSort.PROGRESS -> vm.library.sortedByDescending { it.plies }
            }
            var lastCat: Category? = null
            for (g in sorted) {
                val showHeader = vm.menuSort == MenuSort.DIFFICULTY && g.category != lastCat
                lastCat = g.category
                if (showHeader) item(key = "h-${g.category}") {
                    val count = sorted.count { it.category == g.category }
                    Row(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(A11y.category(g.category)))
                        Spacer(Modifier.width(8.dp))
                        CategoryMark(g.category, MaterialTheme.colorScheme.onBackground, 11.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(g.category.label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("$count", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item(key = g.id) {
                    Box(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                        SavedCard(g, theme, thumbPainters, highlight = false, title = null, onClick = { vm.resumeGame(g.id) }, onDelete = { confirmDelete = g })
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= 840.dp
            if (wide) {
                // tablet: the menu on the left, the paused games on the right
                Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(
                        Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) { left() }
                    LazyColumn(
                        Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 12.dp, end = 24.dp, top = 72.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) { right() }
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) { left(); right() }
            }
        }
        Box(Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp)) {
            RoundIcon(IconKind.PALETTE, 44.dp) { showSettings = true }
        }
    }

    if (showNew) NewGameDialog(vm.currentSettings(), onDismiss = { showNew = false }) {
        showNew = false
        vm.startFromMenu(it)
    }
    if (showSettings) SettingsDialog(vm.look, theme, settingsPainters, vm::updateApp) { showSettings = false }
    if (showHistory) HistoryDialog(vm, onClose = { showHistory = false })
    confirmDelete?.let { g ->
        ConfirmDialog(Str.t(R.string.menu_delete_paused_title), Str.plural(R.plurals.menu_delete_paused_message, (g.plies + 1) / 2, g.category.label.lowercase(), (g.plies + 1) / 2), Str.t(R.string.menu_delete),
            { vm.deleteSaved(g.id); confirmDelete = null }, { confirmDelete = null })
    }
}

/** The animated logo: pieces pop in one after another, the title types in, and the knight keeps floating. */
@Composable
private fun Logo(theme: BoardTheme, painters: PiecePainters, appeared: Boolean) {
    val row = listOf(PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN, PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK)
    val float = rememberInfiniteTransition(label = "float")
    val bob by float.animateFloat(-1f, 1f, infiniteRepeatable(tween(2200, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    val title = Str.t(R.string.app_name)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 60.dp)) {
        // a row of pieces popping in with a spring, staggered, then gently bobbing in a wave
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            row.forEachIndexed { i, type ->
                val s = remember { Animatable(0f) }
                LaunchedEffect(appeared) {
                    if (appeared) {
                        delay(i * 70L)
                        s.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
                    }
                }
                val color = if (i % 2 == 0) Color.WHITE else Color.BLACK
                Box(
                    Modifier.graphicsLayer {
                        scaleX = s.value; scaleY = s.value
                        translationY = -kotlin.math.sin((bob * 3.14f) + i * 0.8f) * 5f * density * s.value
                        alpha = s.value.coerceIn(0f, 1f)
                    },
                ) { PieceIcon(Piece.of(color, type), painters, theme, 38.dp) }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row {
            title.forEachIndexed { i, ch ->
                val a = remember { Animatable(0f) }
                LaunchedEffect(appeared) {
                    if (appeared) {
                        delay(500L + i * 110L)
                        a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow))
                    }
                }
                Text(
                    ch.toString(),
                    fontSize = 56.sp, fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.graphicsLayer {
                        alpha = a.value.coerceIn(0f, 1f)
                        translationY = (1f - a.value) * 40f * density
                        scaleX = 0.6f + 0.4f * a.value; scaleY = 0.6f + 0.4f * a.value
                    },
                )
            }
        }
        Text(
            Str.t(R.string.menu_tagline),
            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alpha(if (appeared) 1f else 0f),
        )
    }
}

@Composable
private fun MenuButton(icon: IconKind, title: String, subtitle: String?, strong: Boolean, modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit) {
    val bg = if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    val fg = if (strong) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
    Row(
        modifier.shadow(if (strong) 8.dp else 2.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(bg).clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChessIcon(icon, fg, 30.dp)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = fg.copy(alpha = 0.8f))
        }
    }
}

/** Thumbnail of a position. Uses text glyphs rather than vector pieces: crisp at tiny sizes and cheap to draw. */
@Composable
private fun MiniBoard(position: Position, theme: BoardTheme, @Suppress("UNUSED_PARAMETER") painters: PiecePainters, flipped: Boolean, size: androidx.compose.ui.unit.Dp) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val cellPx = with(density) { size.toPx() } / 8f
    val fontSize = with(density) { (cellPx * 0.95f).toSp() }
    val glyphs = mapOf(
        PieceType.KING to "♚", PieceType.QUEEN to "♛", PieceType.ROOK to "♜",
        PieceType.BISHOP to "♝", PieceType.KNIGHT to "♞", PieceType.PAWN to "♟",
    )
    val layouts = remember(cellPx, theme.id, theme.whiteFill, theme.blackFill) {
        val map = HashMap<Piece, Pair<androidx.compose.ui.text.TextLayoutResult, androidx.compose.ui.text.TextLayoutResult>>()
        for (c in Color.entries) for ((t, g) in glyphs) {
            val fill = if (c == Color.WHITE) theme.whiteFill else theme.blackFill
            val line = if (c == Color.WHITE) theme.whiteLine else GColor.Black.copy(alpha = 0.6f)
            val text = g + "\uFE0E"
            map[Piece.of(c, t)] = measurer.measure(text, androidx.compose.ui.text.TextStyle(fontSize = fontSize, color = fill)) to
                measurer.measure(text, androidx.compose.ui.text.TextStyle(fontSize = fontSize, color = line, drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(cellPx * 0.07f)))
        }
        map
    }
    Canvas(Modifier.size(size).clip(RoundedCornerShape(6.dp))) {
        val cell = this.size.width / 8f
        for (sq in 0 until 64) {
            val col = if (flipped) 7 - Sq.file(sq) else Sq.file(sq)
            val row = if (flipped) Sq.rank(sq) else 7 - Sq.rank(sq)
            val o = Offset(col * cell, row * cell)
            val light = (Sq.file(sq) + Sq.rank(sq)) % 2 == 1
            drawRect(if (light) theme.light else theme.dark, o, Size(cell, cell))
            val p = position[sq] ?: continue
            val (fill, line) = layouts.getValue(p)
            val at = Offset(o.x + (cell - fill.size.width) / 2f, o.y + (cell - fill.size.height) / 2f)
            drawText(fill, topLeft = at)
            drawText(line, topLeft = at)
        }
    }
}

@Composable
private fun SavedCard(g: SavedGame, theme: BoardTheme, painters: PiecePainters, highlight: Boolean, title: String?, onClick: () -> Unit, onDelete: (() -> Unit)?) {
    val position = remember(g.id, g.moves) {
        runCatching { Game.fromMoves(g.moves, Position.fromFen(g.startFen)).position }.getOrDefault(Position.initial())
    }
    val flipped = g.mode != Mode.TWO_PLAYER && g.humanColor == Color.BLACK
    val color = A11y.category(g.category)
    val label = when (g.mode) {
        Mode.VS_COMPUTER -> Str.t(R.string.menu_saved_vs, g.level?.label ?: Str.t(R.string.menu_computer), Str.t(if (g.humanColor == Color.WHITE) R.string.menu_white else R.string.menu_black))
        Mode.TWO_PLAYER -> Str.t(R.string.menu_two_players)
        Mode.PUZZLE -> if (g.puzzleKind == PuzzleKind.DAILY) Str.t(R.string.menu_daily_puzzle) else Str.t(R.string.menu_themed_puzzle)
    }
    val ago = if (System.currentTimeMillis() - g.savedAt < 60_000) Str.t(R.string.menu_just_now)
    else DateUtils.getRelativeTimeSpanString(g.savedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
    val moves = (g.plies + 1) / 2
    val side = Str.t(if (position.turn == Color.WHITE) R.string.menu_white else R.string.menu_black)
    Row(
        Modifier.fillMaxWidth()
            .shadow(if (highlight) 10.dp else 2.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MiniBoard(position, theme, painters, flipped, if (highlight) 84.dp else 68.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (title != null) Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.22f)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryMark(g.category, MaterialTheme.colorScheme.onSurface, 9.dp)
                        Spacer(Modifier.width(5.dp))
                        Text(g.category.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(ago, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
            Text(Str.plural(R.plurals.menu_moves_side_to_move, moves, moves, side), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onDelete != null) {
            Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onDelete), contentAlignment = Alignment.Center) {
                ChessIcon(IconKind.TRASH, MaterialTheme.colorScheme.onSurfaceVariant, 22.dp)
            }
        } else ChessIcon(IconKind.PLAY, MaterialTheme.colorScheme.primary, 26.dp)
    }
}

/** Difficulty is shown as stars (1 for Beginner to 5 for Master); other categories get an icon. */
@Composable
private fun CategoryMark(cat: Category, tint: GColor, unit: androidx.compose.ui.unit.Dp) {
    when (cat) {
        Category.BEGINNER -> Stars(1, tint, unit)
        Category.CASUAL -> Stars(2, tint, unit)
        Category.CLUB -> Stars(3, tint, unit)
        Category.STRONG -> Stars(4, tint, unit)
        Category.MASTER -> Stars(5, tint, unit)
        Category.TWO_PLAYERS -> ChessIcon(IconKind.USERS, tint, unit * 1.6f)
        Category.PUZZLES -> ChessIcon(IconKind.PUZZLE, tint, unit * 1.6f)
    }
}
