package puech.moussat.netchess.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as GColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chess.engine.Color
import chess.engine.GameStatus
import chess.engine.Piece
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.Mode
import puech.moussat.netchess.UiState

private val Tight = PaddingValues(horizontal = 4.dp, vertical = 4.dp)

@Composable
fun GameScreen(vm: GameViewModel) {
    val s = vm.ui
    val look = vm.look
    val theme = Themes.resolve(look)
    val painters = rememberPiecePainters()
    val ctx = LocalContext.current
    val view = LocalView.current
    var showNew by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showImport by remember { mutableStateOf(false) }
    var confirmResign by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }

    // sound and haptics for live moves
    val sounds = remember { SoundPlayer(ctx) }
    DisposableEffect(Unit) { onDispose { sounds.release() } }
    var handled by rememberSaveable { mutableIntStateOf(-1) }
    val ev = vm.event
    LaunchedEffect(ev?.serial) {
        if (ev != null && ev.serial != handled) {
            handled = ev.serial
            if (look.sound) sounds.play(ev.kind)
            if (look.haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    val bg = MaterialTheme.colorScheme.background
    BoxWithConstraints(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp)) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val board: @Composable (Modifier) -> Unit = { m ->
            BoardView(s, painters, theme, look, ev, vm::onSquareTapped, vm::onDragStart, vm::onDrop, m)
        }
        val controls: @Composable () -> Unit = {
            Controls(
                s, menu, { menu = it },
                onNew = { showNew = true }, onUndo = vm::undo, onFlip = vm::flipBoard, onSettings = { showSettings = true },
                onHint = vm::requestHint, onDraw = vm::offerDraw, onResign = { confirmResign = true },
                onReview = vm::startReview, onHistory = { showHistory = true },
                onShare = { sharePgn(ctx, vm.pgnText()) },
                onCopyFen = { copyText(ctx, vm.fenText()) },
                onImport = { showImport = true },
            )
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val side = minOf(maxH, maxW * 0.62f)
                board(Modifier.size(side).align(Alignment.CenterVertically))
                Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlayerBar(vm, s, painters, theme, top = true)
                    if (look.evalBar) EvalBar(s.evalCp)
                    MoveList(s, vm::viewAt, vertical = true, modifier = Modifier.weight(1f))
                    InfoLine(s)
                    ReplayControls(s, vm::viewAt, vm::stepView)
                    PlayerBar(vm, s, painters, theme, top = false)
                    controls()
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val colMod = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                PlayerBar(vm, s, painters, theme, top = true, modifier = colMod)
                board(colMod)
                if (look.evalBar) EvalBar(s.evalCp, colMod)
                PlayerBar(vm, s, painters, theme, top = false, modifier = colMod)
                InfoLine(s, colMod)
                MoveList(s, vm::viewAt, vertical = false, modifier = colMod)
                ReplayControls(s, vm::viewAt, vm::stepView, colMod)
                Spacer(Modifier.weight(1f))
                Box(colMod) { controls() }
            }
        }
    }

    if (showNew) NewGameDialog(vm.currentSettings(), onDismiss = { showNew = false }) {
        showNew = false
        vm.newGame(it)
    }
    if (showSettings) SettingsDialog(vm.look, theme, painters, vm::updateApp) { showSettings = false }
    if (showHistory) HistoryDialog(vm, onClose = { showHistory = false })
    if (showImport) ImportDialog(onClose = { showImport = false }, onImport = vm::importText)
    vm.review?.let { ReviewDialog(it, onClose = vm::closeReview, onJump = { ply -> vm.closeReview(); vm.viewAt(ply) }) }
    if (confirmResign) ConfirmDialog("Resign?", "The game will be lost.", "Resign", { confirmResign = false; vm.resign() }, { confirmResign = false })
    if (s.drawOfferPending) {
        val offerer = if (s.position.turn == Color.WHITE) "Black" else "White"
        val other = if (s.position.turn == Color.WHITE) "White" else "Black"
        ConfirmDialog("Draw offered", "$offerer offers a draw. Does $other accept?", "Accept", { vm.answerDraw(true) }, { vm.answerDraw(false) }, "Decline")
    }
    s.promotion?.let {
        val color = s.position[it.first]?.color ?: s.position.turn
        PromotionDialog(color, painters, theme, vm::choosePromotion, vm::cancelPromotion)
    }
    if (s.showResult) {
        val r = s.result!!
        val puzzle = s.settings.mode == Mode.PUZZLE
        ResultDialog(
            r, puzzle,
            onNew = { vm.dismissResult(); if (puzzle) vm.nextPuzzle() else showNew = true },
            onClose = vm::dismissResult,
            onReview = { vm.dismissResult(); vm.startReview() },
        )
    }
}

private fun sharePgn(ctx: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, "Chess game")
    }
    ctx.startActivity(Intent.createChooser(send, "Share game").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun copyText(ctx: Context, text: String) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("FEN", text))
}

@Composable
private fun PlayerBar(vm: GameViewModel, s: UiState, painters: PiecePainters, theme: BoardTheme, top: Boolean, modifier: Modifier = Modifier.fillMaxWidth()) {
    val color = if (top != s.flipped) Color.BLACK else Color.WHITE
    val mode = s.settings.mode
    val name = when {
        mode == Mode.VS_COMPUTER && color != s.settings.humanColor -> "Computer (${s.settings.level.label})"
        mode == Mode.VS_COMPUTER -> "You"
        mode == Mode.PUZZLE -> if (color == s.settings.humanColor) "You" else "Defender"
        else -> if (color == Color.WHITE) "White" else "Black"
    }
    val captured = if (color == Color.WHITE) s.capturedByWhite else s.capturedByBlack
    val advantage = if (color == Color.WHITE) s.balance else -s.balance
    val active = s.result == null && s.position.turn == color
    val ms = if (color == Color.WHITE) vm.whiteMs else vm.blackMs

    val barBg = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val barFg = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    CompositionLocalProvider(LocalContentColor provides barFg) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(barBg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(14.dp).clip(RoundedCornerShape(7.dp))
                .background(if (color == Color.WHITE) theme.whiteFill else theme.blackFill),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name + if (s.thinking && mode == Mode.VS_COMPUTER && color != s.settings.humanColor) " – thinking…" else "",
                fontWeight = FontWeight.SemiBold,
            )
            if (captured.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(18.dp)) {
                    val opponent = if (color == Color.WHITE) Color.BLACK else Color.WHITE
                    captured.forEach { t -> PieceIcon(Piece.of(opponent, t), painters, theme, 16.dp) }
                    if (advantage > 0) Text(" +$advantage", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (s.settings.timeControl.enabled) {
            Text(
                formatClock(ms),
                fontFamily = FontFamily.Monospace,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (ms < 20_000 && active) CheckRed else barFg,
            )
        }
    }
    }
}

private fun formatClock(ms: Long): String {
    val total = (ms + 999) / 1000
    val m = total / 60
    val sec = total % 60
    return if (ms < 10_000) "%d:%02d.%d".format(m, sec.coerceAtMost(9), (ms % 1000) / 100) else "%d:%02d".format(m, sec)
}

@Composable
private fun EvalBar(cp: Int?, modifier: Modifier = Modifier.fillMaxWidth()) {
    // logistic squash so one pawn is visible but large leads do not saturate immediately
    val v = cp ?: 0
    val white = (1.0 / (1.0 + Math.exp(-v / 280.0))).toFloat().coerceIn(0.03f, 0.97f)
    Row(modifier.height(10.dp).clip(RoundedCornerShape(5.dp))) {
        Box(Modifier.weight(white).fillMaxSize().background(GColor(0xFFF5F5F5)))
        Box(Modifier.weight(1f - white).fillMaxSize().background(GColor(0xFF2B2B2B)))
    }
}

@Composable
private fun InfoLine(s: UiState, modifier: Modifier = Modifier.fillMaxWidth()) {
    val side = if (s.position.turn == Color.WHITE) "White" else "Black"
    val text = when {
        s.notice != null -> s.notice
        s.viewing -> "Move ${s.viewPly} of ${s.totalPlies} – replay"
        s.result != null -> "${s.result.title} – ${s.result.reason}"
        s.puzzleMateIn != null -> "Find the mate in ${s.puzzleMateIn} · $side to move"
        s.status == GameStatus.CHECK -> "$side is in check"
        else -> "$side to move"
    }
    Column(modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Text(
            text,
            fontWeight = FontWeight.Medium,
            color = if (s.status == GameStatus.CHECK && !s.viewing) CheckRed else MaterialTheme.colorScheme.onSurface,
        )
        if (s.opening != null && s.settings.mode != Mode.PUZZLE) {
            Text(s.opening, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MoveList(s: UiState, onJump: (Int) -> Unit, vertical: Boolean, modifier: Modifier) {
    val san = s.san
    val rows = remember(san) { san.chunked(2) }
    val listState = rememberLazyListState()
    val current = s.viewPly ?: san.size
    LaunchedEffect(rows.size, current) { if (rows.isNotEmpty()) listState.animateScrollToItem(((current - 1) / 2).coerceIn(0, rows.lastIndex)) }
    val shape = RoundedCornerShape(10.dp)
    val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val hi = MaterialTheme.colorScheme.primaryContainer
    @Composable
    fun mv(text: String, ply: Int) {
        Text(
            text,
            Modifier.clip(RoundedCornerShape(6.dp))
                .background(if (ply == current) hi else GColor.Transparent)
                .clickable { onJump(ply) }
                .padding(horizontal = 6.dp, vertical = 2.dp),
            fontWeight = FontWeight.Medium,
        )
    }
    if (vertical) {
        LazyColumn(modifier.fillMaxWidth().clip(shape).background(bg).padding(8.dp), state = listState) {
            itemsIndexed(rows) { i, pair ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}.", Modifier.width(34.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box(Modifier.width(90.dp)) { mv(pair[0], i * 2 + 1) }
                    if (pair.size > 1) mv(pair[1], i * 2 + 2)
                }
            }
        }
    } else {
        LazyRow(
            modifier.height(40.dp).clip(shape).background(bg).padding(horizontal = 8.dp),
            state = listState,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (rows.isEmpty()) item { Text("Moves will appear here", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            itemsIndexed(rows) { i, pair ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    mv(pair[0], i * 2 + 1)
                    if (pair.size > 1) mv(pair[1], i * 2 + 2)
                }
            }
        }
    }
}

@Composable
private fun ReplayControls(s: UiState, onJump: (Int) -> Unit, onStep: (Int) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    if (s.totalPlies == 0) return
    val cur = s.viewPly ?: s.totalPlies
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton({ onJump(0) }, Modifier.weight(1f), enabled = cur > 0, contentPadding = Tight) { Text("⏮") }
        OutlinedButton({ onStep(-1) }, Modifier.weight(1f), enabled = cur > 0, contentPadding = Tight) { Text("◀") }
        OutlinedButton({ onStep(1) }, Modifier.weight(1f), enabled = cur < s.totalPlies, contentPadding = Tight) { Text("▶") }
        OutlinedButton({ onJump(s.totalPlies) }, Modifier.weight(1f), enabled = cur < s.totalPlies, contentPadding = Tight) { Text("⏭") }
    }
}

@Composable
private fun Controls(
    s: UiState, menu: Boolean, setMenu: (Boolean) -> Unit,
    onNew: () -> Unit, onUndo: () -> Unit, onFlip: () -> Unit, onSettings: () -> Unit,
    onHint: () -> Unit, onDraw: () -> Unit, onResign: () -> Unit,
    onReview: () -> Unit, onHistory: () -> Unit, onShare: () -> Unit, onCopyFen: () -> Unit, onImport: () -> Unit,
) {
    val over = s.result != null
    val puzzle = s.settings.mode == Mode.PUZZLE
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledTonalButton(onNew, Modifier.weight(1f), contentPadding = Tight) { Text("New") }
            OutlinedButton(onUndo, Modifier.weight(1f), enabled = s.canUndo, contentPadding = Tight) { Text("Undo") }
            OutlinedButton(onFlip, Modifier.weight(1f), contentPadding = Tight) { Text("Flip") }
            OutlinedButton(onSettings, Modifier.weight(1f), contentPadding = Tight) { Text("Look") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onHint, Modifier.weight(1f), enabled = !over && !s.viewing, contentPadding = Tight) { Text("Hint") }
            OutlinedButton(onDraw, Modifier.weight(1f), enabled = !over && !puzzle && s.canUndo, contentPadding = Tight) { Text("Draw") }
            OutlinedButton(onResign, Modifier.weight(1f), enabled = !over && !puzzle && s.canUndo, contentPadding = Tight) { Text("Resign") }
            Box(Modifier.weight(1f)) {
                OutlinedButton({ setMenu(true) }, Modifier.fillMaxWidth(), contentPadding = Tight) { Text("More") }
                DropdownMenu(menu, { setMenu(false) }) {
                    DropdownMenuItem({ Text("Review game") }, { setMenu(false); onReview() }, enabled = s.canUndo)
                    DropdownMenuItem({ Text("History & stats") }, { setMenu(false); onHistory() })
                    DropdownMenuItem({ Text("Share game (PGN)") }, { setMenu(false); onShare() }, enabled = s.canUndo)
                    DropdownMenuItem({ Text("Copy position (FEN)") }, { setMenu(false); onCopyFen() })
                    DropdownMenuItem({ Text("Import PGN / FEN") }, { setMenu(false); onImport() })
                }
            }
        }
    }
}
