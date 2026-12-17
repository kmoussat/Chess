package puech.moussat.netchess.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import puech.moussat.netchess.AppSettings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalDensity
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
import puech.moussat.netchess.R
import puech.moussat.netchess.Str
import puech.moussat.netchess.UiState

private val Tight = PaddingValues(horizontal = 4.dp, vertical = 4.dp)

@Composable
fun GameScreen(vm: GameViewModel) {
    val s = vm.ui
    val look = vm.look
    val theme = Themes.resolve(look)
    val painters = rememberPiecePainters()
    val iconPainters = rememberPiecePainters()   // small captured-piece icons use their own painters
    val settingsPainters = rememberPiecePainters()
    val ctx = LocalContext.current
    val view = LocalView.current
    var showNew by remember { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showImport by remember { mutableStateOf(false) }
    var confirmResign by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var infoType by remember { mutableStateOf<chess.engine.PieceType?>(null) }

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
    BackHandler { vm.openMenu() }
    Box(Modifier.fillMaxSize().background(bg)) {
    DecorLayer(theme, look.decorations, look.animations, Modifier.fillMaxSize())
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 10.dp, vertical = 8.dp)) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        val board: @Composable (Modifier) -> Unit = { m ->
            FramedBoard(theme, look, m) {
                BoardView(s, painters, theme, look, ev, vm::onSquareTapped, vm::onDragStart, vm::onDrop, Modifier.fillMaxWidth(), onLongPress = { sq -> s.position[sq]?.let { infoType = it.type } })
            }
        }
        val controls: @Composable () -> Unit = {
            ActionBar(
                s, menu, { menu = it },
                onNew = { showNew = true }, onUndo = vm::undo, onFlip = vm::flipBoard, onSettings = { showSettings = true },
                onHint = vm::requestHint, onDraw = { if (s.claim != null) vm.claimDraw() else vm.offerDraw() }, onResign = { confirmResign = true },
                onReview = vm::startReview, onHistory = { showHistory = true },
                onShare = { sharePgn(ctx, vm.pgnText()) },
                onCopyFen = { copyText(ctx, vm.fenText()) },
                onImport = { showImport = true },
                compact = landscape && maxH < 520.dp,
            )
        }
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val side = minOf(maxH, maxW * 0.62f)
                board(Modifier.size(side).align(Alignment.CenterVertically))
                Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Header(theme, s, vm::openMenu)
                    PlayerBar(vm, s, iconPainters, theme, top = true)
                    if (look.evalBar) EvalBar(s.evalCp)
                    MoveList(s, vm::viewAt, vertical = true, modifier = Modifier.weight(1f))
                    InfoLine(s)
                    ReplayControls(s, vm::viewAt, vm::stepView)
                    PlayerBar(vm, s, iconPainters, theme, top = false)
                    controls()
                }
            }
        } else {
            // with large text the content may be taller than the screen, so let it scroll
            val roomy = LocalDensity.current.fontScale <= 1.15f
            Column(
                Modifier.fillMaxSize().then(if (roomy) Modifier else Modifier.verticalScroll(rememberScrollState())),
                verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val colMod = Modifier.fillMaxWidth().widthIn(max = 720.dp)
                Header(theme, s, vm::openMenu, colMod)
                PlayerBar(vm, s, iconPainters, theme, top = true, modifier = colMod)
                board(colMod)
                if (look.evalBar) EvalBar(s.evalCp, colMod)
                PlayerBar(vm, s, iconPainters, theme, top = false, modifier = colMod)
                InfoLine(s, colMod)
                // on a tablet the leftover height becomes a proper vertical move list
                val tabletPortrait = maxW >= 600.dp && roomy
                MoveList(s, vm::viewAt, vertical = tabletPortrait, modifier = if (tabletPortrait) colMod.weight(1f) else colMod)
                ReplayControls(s, vm::viewAt, vm::stepView, colMod)
                if (roomy && !tabletPortrait) Spacer(Modifier.weight(1f)) else Spacer(Modifier.height(8.dp))
                Box(colMod) { controls() }
            }
        }
    }
    }

    infoType?.let { PieceInfoDialog(it) { infoType = null } }
    if (showNew) NewGameDialog(vm.currentSettings(), onDismiss = { showNew = false }) {
        showNew = false
        vm.newGame(it)
    }
    if (showSettings) SettingsDialog(vm.look, theme, settingsPainters, vm::updateApp) { showSettings = false }
    if (showHistory) HistoryDialog(vm, onClose = { showHistory = false })
    if (showImport) ImportDialog(onClose = { showImport = false }, onImport = vm::importText)
    vm.review?.let { ReviewDialog(it, onClose = vm::closeReview, onJump = { ply -> vm.closeReview(); vm.viewAt(ply) }) }
    if (confirmResign) ConfirmDialog(Str.t(R.string.game_resign_title), Str.t(R.string.game_resign_text), Str.t(R.string.game_resign), { confirmResign = false; vm.resign() }, { confirmResign = false })
    if (s.drawOfferPending) {
        val offerer = Str.t(if (s.position.turn == Color.WHITE) R.string.game_white else R.string.game_black)
        val other = Str.t(if (s.position.turn == Color.WHITE) R.string.game_black else R.string.game_white)
        ConfirmDialog(Str.t(R.string.game_draw_offered_title), Str.t(R.string.game_draw_offered_text, offerer, other), Str.t(R.string.game_accept), { vm.answerDraw(true) }, { vm.answerDraw(false) }, Str.t(R.string.game_decline))
    }
    s.promotion?.let {
        val color = s.position[it.first]?.color ?: s.position.turn
        PromotionDialog(color, iconPainters, theme, vm::choosePromotion, vm::cancelPromotion)
    }
    if (s.showResult) {
        val r = s.result!!
        val puzzle = s.settings.mode == Mode.PUZZLE
        val tone = when {
            r.winner == null -> Tone.DRAW
            s.settings.mode == Mode.TWO_PLAYER -> Tone.WIN
            r.winner == s.settings.humanColor -> Tone.WIN
            else -> Tone.LOSS
        }
        val headline = when {
            puzzle -> Str.t(R.string.game_headline_puzzle_solved)
            tone == Tone.DRAW -> Str.t(R.string.game_headline_draw)
            s.settings.mode == Mode.TWO_PLAYER -> r.title
            tone == Tone.WIN -> Str.t(R.string.game_headline_win)
            else -> Str.t(R.string.game_headline_loss)
        }
        ResultDialog(
            r, puzzle, tone, headline, s.puzzle,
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
        putExtra(Intent.EXTRA_SUBJECT, Str.t(R.string.game_share_subject))
    }
    ctx.startActivity(Intent.createChooser(send, Str.t(R.string.game_share_title)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun copyText(ctx: Context, text: String) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("FEN", text))
}

@Composable
private fun PlayerBar(vm: GameViewModel, s: UiState, painters: PiecePainters, theme: BoardTheme, top: Boolean, modifier: Modifier = Modifier.fillMaxWidth()) {
    val color = if (top != s.flipped) Color.BLACK else Color.WHITE
    val mode = s.settings.mode
    val name = when {
        mode == Mode.VS_COMPUTER && color != s.settings.humanColor -> Str.t(R.string.game_player_computer, s.settings.level.label)
        mode == Mode.VS_COMPUTER -> Str.t(R.string.game_player_you)
        mode == Mode.PUZZLE -> if (color == s.settings.humanColor) Str.t(R.string.game_player_you) else Str.t(R.string.game_player_defender)
        else -> if (color == Color.WHITE) Str.t(R.string.game_white) else Str.t(R.string.game_black)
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
                if (s.thinking && mode == Mode.VS_COMPUTER && color != s.settings.humanColor) Str.t(R.string.game_player_thinking, name) else name,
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
                style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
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
    val side = Str.t(if (s.position.turn == Color.WHITE) R.string.game_white else R.string.game_black)
    val text = when {
        s.notice != null -> s.notice
        s.viewing -> Str.t(R.string.game_info_replay, s.viewPly, s.totalPlies)
        s.result != null -> Str.t(R.string.game_info_result, s.result.title, s.result.reasonText)
        s.puzzle != null -> Str.t(R.string.game_info_puzzle, side, s.puzzle.rating)
        s.claim != null && s.status != GameStatus.CHECK -> Str.t(R.string.game_info_claim, s.claim)
        else -> null
    }
    Column(modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        if (text != null) Text(text, fontWeight = FontWeight.SemiBold)
        if (s.opening != null && s.settings.mode != Mode.PUZZLE) {
            Text(s.opening, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Header(theme: BoardTheme, s: UiState, onMenu: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    val side = Str.t(if (s.position.turn == Color.WHITE) R.string.game_white else R.string.game_black)
    val chip = when {
        s.result != null -> s.result.title to MaterialTheme.colorScheme.tertiaryContainer
        s.thinking -> Str.t(R.string.game_chip_thinking) to MaterialTheme.colorScheme.secondaryContainer
        s.status == GameStatus.CHECK && !s.viewing -> Str.t(R.string.game_chip_in_check, side) to CheckRed.copy(alpha = 0.25f)
        s.viewing -> Str.t(R.string.game_chip_replay) to MaterialTheme.colorScheme.secondaryContainer
        else -> Str.t(R.string.game_chip_to_move, side) to MaterialTheme.colorScheme.secondaryContainer
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer).clickable(onClick = onMenu),
            contentAlignment = Alignment.Center,
        ) { ChessIcon(IconKind.HOME, MaterialTheme.colorScheme.onSecondaryContainer, 22.dp) }
        Spacer(Modifier.width(10.dp))
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            ThemeSwatch(theme, 22.dp, Modifier.clip(RoundedCornerShape(5.dp)))
            Spacer(Modifier.width(8.dp))
            Text(Str.t(R.string.game_app_title), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
        Box(Modifier.clip(RoundedCornerShape(50)).background(chip.second).padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(10.dp).clip(CircleShape)
                        .background(if (s.position.turn == Color.WHITE) theme.whiteFill else theme.blackFill)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(chip.first, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The board with a rounded frame, drop shadow and, optionally, a perspective tilt. */
@Composable
internal fun FramedBoard(theme: BoardTheme, look: AppSettings, modifier: Modifier, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val tilt = if (look.tilt3d) Modifier.graphicsLayer {
        rotationX = 18f
        cameraDistance = 18f * density
        scaleX = 0.94f
        scaleY = 0.94f
    } else Modifier
    Box(
        modifier
            .then(tilt)
            .shadow(14.dp, shape, ambientColor = theme.frame, spotColor = theme.frame)
            .clip(shape)
            .background(Brush.linearGradient(listOf(lerp(theme.frame, GColor.White, 0.18f), theme.frame, lerp(theme.frame, GColor.Black, 0.25f))))
            .padding(8.dp),
    ) {
        Box(Modifier.clip(RoundedCornerShape(6.dp))) { content() }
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
            modifier.heightIn(min = 40.dp).clip(shape).background(bg).padding(horizontal = 8.dp, vertical = 4.dp),
            state = listState,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (rows.isEmpty()) item { Text(Str.t(R.string.game_moves_placeholder), color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
    @Composable
    fun Seg(icon: IconKind, enabled: Boolean, w: Modifier, onClick: () -> Unit) {
        Box(
            w.height(40.dp).clickable(enabled = enabled, onClick = onClick).alpha(if (enabled) 1f else 0.35f),
            contentAlignment = Alignment.Center,
        ) { ChessIcon(icon, MaterialTheme.colorScheme.onSurface, 20.dp) }
    }
    Row(
        modifier.clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Seg(IconKind.SKIP_BACK, cur > 0, Modifier.weight(1f)) { onJump(0) }
        Box(Modifier.width(1.dp).height(22.dp).background(MaterialTheme.colorScheme.outlineVariant))
        Seg(IconKind.STEP_BACK, cur > 0, Modifier.weight(1f)) { onStep(-1) }
        Box(Modifier.width(1.dp).height(22.dp).background(MaterialTheme.colorScheme.outlineVariant))
        Seg(IconKind.STEP_FWD, cur < s.totalPlies, Modifier.weight(1f)) { onStep(1) }
        Box(Modifier.width(1.dp).height(22.dp).background(MaterialTheme.colorScheme.outlineVariant))
        Seg(IconKind.SKIP_FWD, cur < s.totalPlies, Modifier.weight(1f)) { onJump(s.totalPlies) }
    }
}

@Composable
private fun ActionButton(icon: IconKind, label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, strong: Boolean = false, compact: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).clickable(enabled = enabled, onClick = onClick).alpha(if (enabled) 1f else 0.35f).padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(if (compact) 36.dp else 44.dp).clip(CircleShape)
                .background(if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) { ChessIcon(icon, if (strong) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer, if (compact) 20.dp else 24.dp) }
        if (!compact) Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun ActionBar(
    s: UiState, menu: Boolean, setMenu: (Boolean) -> Unit,
    onNew: () -> Unit, onUndo: () -> Unit, onFlip: () -> Unit, onSettings: () -> Unit,
    onHint: () -> Unit, onDraw: () -> Unit, onResign: () -> Unit,
    onReview: () -> Unit, onHistory: () -> Unit, onShare: () -> Unit, onCopyFen: () -> Unit, onImport: () -> Unit,
    compact: Boolean = false,
) {
    val over = s.result != null
    val puzzle = s.settings.mode == Mode.PUZZLE
    // large text: two rows of four so the labels still fit
    val big = LocalDensity.current.fontScale > 1.2f && !compact

    @Composable
    fun RowScope.Item(i: Int) {
        when (i) {
            0 -> ActionButton(IconKind.PLUS, Str.t(R.string.game_action_new), true, onNew, Modifier.weight(1f), strong = true, compact = compact)
            1 -> ActionButton(IconKind.UNDO, Str.t(R.string.game_action_undo), s.canUndo, onUndo, Modifier.weight(1f), compact = compact)
            2 -> ActionButton(IconKind.FLIP, Str.t(R.string.game_action_flip), true, onFlip, Modifier.weight(1f), compact = compact)
            3 -> ActionButton(IconKind.PALETTE, Str.t(R.string.game_action_look), true, onSettings, Modifier.weight(1f), compact = compact)
            4 -> ActionButton(IconKind.BULB, Str.t(R.string.game_action_hint), !over && !s.viewing, onHint, Modifier.weight(1f), compact = compact)
            5 -> ActionButton(if (s.claim != null) IconKind.CHECK else IconKind.EQUALS, Str.t(if (s.claim != null) R.string.game_action_claim else R.string.game_action_draw), !over && !puzzle && s.canUndo, onDraw, Modifier.weight(1f), compact = compact)
            6 -> ActionButton(IconKind.FLAG, Str.t(R.string.game_action_resign), !over && !puzzle && s.canUndo, onResign, Modifier.weight(1f), compact = compact)
            else -> Box(Modifier.weight(1f)) {
                ActionButton(IconKind.MENU, Str.t(R.string.game_action_more), true, { setMenu(true) }, Modifier.fillMaxWidth(), compact = compact)
                DropdownMenu(menu, { setMenu(false) }) {
                    DropdownMenuItem({ Text(Str.t(R.string.game_menu_review)) }, { setMenu(false); onReview() }, enabled = s.canUndo)
                    DropdownMenuItem({ Text(Str.t(R.string.game_menu_history)) }, { setMenu(false); onHistory() })
                    DropdownMenuItem({ Text(Str.t(R.string.game_menu_share)) }, { setMenu(false); onShare() }, enabled = s.canUndo)
                    DropdownMenuItem({ Text(Str.t(R.string.game_menu_copy_fen)) }, { setMenu(false); onCopyFen() })
                    DropdownMenuItem({ Text(Str.t(R.string.game_menu_import)) }, { setMenu(false); onImport() })
                }
            }
        }
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)).padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        if (big) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { for (i in 0..3) Item(i) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { for (i in 4..7) Item(i) }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { for (i in 0..7) Item(i) }
        }
    }
}
