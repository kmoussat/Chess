package puech.moussat.netchess.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color as GColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import chess.engine.Color
import chess.engine.Level
import chess.engine.Move
import chess.engine.Piece
import chess.engine.PieceType
import chess.engine.Position
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.GameResult
import puech.moussat.netchess.GameSettings
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.HistoryEntry
import puech.moussat.netchess.Mode
import puech.moussat.netchess.PuzzleKind
import puech.moussat.netchess.R
import puech.moussat.netchess.ReviewState
import puech.moussat.netchess.Str
import puech.moussat.netchess.TimeControl
import puech.moussat.netchess.previewState
import java.text.DateFormat
import java.util.Date

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit, dismissLabel: String = Str.t(R.string.dlg_cancel)) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onDismiss) { Text(dismissLabel) } },
    )
}

enum class Tone { WIN, LOSS, DRAW }

@Composable
fun ResultDialog(r: GameResult, puzzle: Boolean, tone: Tone, headline: String, solvedPuzzle: chess.engine.Puzzle?, onNew: () -> Unit, onClose: () -> Unit, onReview: () -> Unit) {
    Dialog(onClose, DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().clickable(onClick = onClose), contentAlignment = Alignment.Center) {
            if (tone == Tone.WIN) Confetti(Modifier.fillMaxSize())
            val pop = remember { androidx.compose.animation.core.Animatable(0f) }
            LaunchedEffect(Unit) { pop.animateTo(1f, androidx.compose.animation.core.spring(0.55f, androidx.compose.animation.core.Spring.StiffnessLow)) }
            val icon = when { puzzle -> IconKind.PUZZLE; tone == Tone.WIN -> IconKind.TROPHY; tone == Tone.LOSS -> IconKind.FACE_SAD; else -> IconKind.EQUALS }
            val accent = when (tone) { Tone.WIN -> GColor(0xFFFFB300); Tone.LOSS -> GColor(0xFF78909C); Tone.DRAW -> GColor(0xFF42A5F5) }
            Surface(
                Modifier.padding(28.dp).widthIn(max = 380.dp).graphicsLayer { scaleX = 0.7f + 0.3f * pop.value; scaleY = 0.7f + 0.3f * pop.value; alpha = pop.value.coerceIn(0f, 1f) }
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(28.dp), shadowElevation = 16.dp, color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    Modifier.background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), GColor.Transparent))).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.size(96.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)).graphicsLayer { rotationZ = (1f - pop.value) * -25f },
                        contentAlignment = Alignment.Center,
                    ) { ChessIcon(icon, accent, 56.dp) }
                    Text(headline, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        if (puzzle) Str.t(R.string.dlg_result_puzzle_found, solvedPuzzle?.rating ?: "") else when (tone) {
                            Tone.WIN -> Str.t(R.string.dlg_result_win_by, r.title, r.reasonText)
                            Tone.LOSS -> Str.t(R.string.dlg_result_loss_by, r.title, r.reasonText)
                            Tone.DRAW -> Str.t(R.string.dlg_result_draw_by, r.reasonText)
                        },
                        fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    solvedPuzzle?.themes?.mapNotNull { chess.engine.PuzzleThemes.byId(it) }?.take(3)?.forEach { t ->
                        Text(t.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = accent)
                        Text(t.blurb, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.Button(onNew, Modifier.fillMaxWidth()) { Text(Str.t(if (puzzle) R.string.dlg_result_next_puzzle else R.string.dlg_result_new_game), fontWeight = FontWeight.Bold) }
                    if (!puzzle) androidx.compose.material3.FilledTonalButton(onReview, Modifier.fillMaxWidth()) { Text(Str.t(R.string.dlg_result_review)) }
                    TextButton(onClose) { Text(Str.t(R.string.dlg_result_view_board)) }
                }
            }
        }
    }
}

/** Falling confetti for a win. Runs once for about four seconds. */
@Composable
private fun Confetti(modifier: Modifier) {
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, androidx.compose.animation.core.tween(4800, easing = androidx.compose.animation.core.LinearEasing)) }
    val pieces = remember {
        val r = java.util.Random(7)
        List(110) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.35f, 0.5f + r.nextFloat(), r.nextFloat() * 6f, r.nextInt(6).toFloat(), 4f + r.nextFloat() * 6f) }
    }
    val colors = listOf(0xFFFFB300, 0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFEC407A, 0xFF8E24AA).map { GColor(it) }
    Canvas(modifier) {
        val p = progress.value
        for (c in pieces) {
            val t = ((p - c[1]) / (1f - c[1])).coerceIn(0f, 1f)
            if (t <= 0f || t >= 1f) continue
            val x = c[0] * size.width + kotlin.math.sin(t * 6f + c[3]) * 30f * density
            val y = -20f + t * (size.height + 60f) * c[2].coerceAtMost(1.2f) / 1.2f
            rotate(t * 360f * (1 + c[3] % 2), Offset(x, y)) {
                drawRect(colors[c[4].toInt()].copy(alpha = 1f - t * t), Offset(x, y), Size(c[5] * density, c[5] * 0.55f * density))
            }
        }
    }
}

@Composable
fun PromotionDialog(color: Color, painters: PiecePainters, theme: BoardTheme, onPick: (PieceType) -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(Str.t(R.string.dlg_promote_title)) },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (t in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                    Box(
                        Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(theme.dark).clickable { onPick(t) },
                        contentAlignment = Alignment.Center,
                    ) { PieceIcon(Piece.of(color, t), painters, theme, 52.dp) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onCancel) { Text(Str.t(R.string.dlg_cancel)) } },
    )
}

@Composable
fun NewGameDialog(initial: GameSettings, onDismiss: () -> Unit, onStart: (GameSettings) -> Unit) {
    var mode by remember { mutableStateOf(initial.mode) }
    var color by remember { mutableStateOf(initial.humanColor) }
    var level by remember { mutableStateOf(initial.level) }
    var tc by remember { mutableStateOf(initial.timeControl) }
    var pk by remember { mutableStateOf(initial.puzzleKind) }
    var theme by remember { mutableStateOf(initial.puzzleTheme) }
    var plevel by remember { mutableStateOf(initial.puzzleLevel) }
    var random by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Str.t(R.string.dlg_new_game_title)) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Chips(Str.t(R.string.dlg_chip_mode), Mode.entries, mode, { it.label }) { mode = it }
                when (mode) {
                    Mode.VS_COMPUTER -> {
                        Chips(Str.t(R.string.dlg_chip_you_play), listOf("White", "Black", "Random"), if (random) "Random" else if (color == Color.WHITE) "White" else "Black", {
                            Str.t(when (it) { "White" -> R.string.dlg_side_white; "Black" -> R.string.dlg_side_black; else -> R.string.dlg_side_random })
                        }) {
                            random = it == "Random"
                            if (it == "White") color = Color.WHITE
                            if (it == "Black") color = Color.BLACK
                        }
                        Chips(Str.t(R.string.dlg_chip_level), Level.entries, level, { it.label }) { level = it }
                        Chips(Str.t(R.string.dlg_chip_time), TimeControl.entries, tc, { it.label }) { tc = it }
                    }
                    Mode.TWO_PLAYER -> Chips(Str.t(R.string.dlg_chip_time), TimeControl.entries, tc, { it.label }) { tc = it }
                    Mode.PUZZLE -> {
                        Chips(Str.t(R.string.dlg_chip_puzzle), PuzzleKind.entries, pk, { it.label }) { pk = it }
                        if (pk == PuzzleKind.THEMED) {
                            Chips(Str.t(R.string.dlg_chip_theme), chess.engine.PuzzleThemes.all.map { it.id }, theme, { chess.engine.PuzzleThemes.label(it) }) { theme = it }
                            Text(chess.engine.PuzzleThemes.byId(theme)?.blurb ?: "", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Chips(Str.t(R.string.dlg_chip_level), chess.engine.PuzzleLevel.entries, plevel, { it.label }) { plevel = it }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton({
                val human = if (random) (if (kotlin.random.Random.nextBoolean()) Color.WHITE else Color.BLACK) else color
                onStart(GameSettings(mode, human, level, tc, pk, theme, plevel))
            }) { Text(Str.t(R.string.dlg_start)) }
        },
        dismissButton = { TextButton(onDismiss) { Text(Str.t(R.string.dlg_cancel)) } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> Chips(title: String, options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    Column {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { o -> FilterChip(selected = o == selected, onClick = { onPick(o) }, label = { Text(label(o)) }) }
        }
    }
}

// ---------- settings / appearance ----------

private val previewPos = Position.fromFen("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4")
private val previewMove = Move.fromUci("g1f3")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(look: AppSettings, theme: BoardTheme, painters: PiecePainters, update: ((AppSettings) -> AppSettings) -> Unit, onClose: () -> Unit) {
    var target by remember { mutableStateOf(0) }
    val ctxA = LocalContext.current
    Dialog(onClose, DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Str.t(R.string.dlg_settings_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClose) { Text(Str.t(R.string.dlg_done)) }
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BoardView(
                        previewState(previewPos, previewMove), painters, theme, look, null, {}, { false }, { _, _ -> },
                        Modifier.widthIn(max = 260.dp).fillMaxWidth(), interactive = false,
                    )
                }

                Text(Str.t(R.string.dlg_settings_theme), fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Themes.presets.forEach { t ->
                        FilterChip(
                            selected = look.themeId == t.id, onClick = { update { it.copy(themeId = t.id) } }, label = { Text(t.name) },
                            leadingIcon = { ThemeSwatch(t, 18.dp, Modifier.clip(RoundedCornerShape(4.dp))) },
                        )
                    }
                    FilterChip(
                        selected = look.themeId == "custom",
                        onClick = {
                            update {
                                if (it.themeId == "custom") it else it.copy(
                                    themeId = "custom",
                                    customLight = theme.light.toArgb(), customDark = theme.dark.toArgb(),
                                    customWhite = theme.whiteFill.toArgb(), customBlack = theme.blackFill.toArgb(),
                                )
                            }
                        },
                        label = { Text(Str.t(R.string.dlg_settings_custom)) },
                        leadingIcon = { ChessIcon(IconKind.PALETTE, MaterialTheme.colorScheme.onSurfaceVariant, 18.dp) },
                    )
                }

                if (look.themeId == "custom") {
                    Text(Str.t(R.string.dlg_settings_custom_colours), fontWeight = FontWeight.SemiBold)
                    Chips(Str.t(R.string.dlg_settings_edit), listOf(0, 1, 2, 3), target, {
                        Str.t(when (it) { 0 -> R.string.dlg_settings_light_squares; 1 -> R.string.dlg_settings_dark_squares; 2 -> R.string.dlg_settings_white_pieces; else -> R.string.dlg_settings_black_pieces })
                    }) {
                        target = it
                    }
                    val current = when (target) { 0 -> look.customLight; 1 -> look.customDark; 2 -> look.customWhite; else -> look.customBlack }
                    ColorSliders(current) { argb ->
                        update {
                            when (target) {
                                0 -> it.copy(customLight = argb)
                                1 -> it.copy(customDark = argb)
                                2 -> it.copy(customWhite = argb)
                                else -> it.copy(customBlack = argb)
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text(Str.t(R.string.dlg_settings_accessibility), fontWeight = FontWeight.SemiBold)
                Chips(Str.t(R.string.dlg_settings_text_size), listOf(1f, 1.3f, 1.6f), look.textScale, { Str.t(when (it) { 1f -> R.string.dlg_settings_text_normal; 1.3f -> R.string.dlg_settings_text_large; else -> R.string.dlg_settings_text_xlarge }) }) { v ->
                    update { it.copy(textScale = v) }
                    // fonts are applied when the activity is created, so rebuild it now
                    var c: Context? = ctxA
                    while (c is android.content.ContextWrapper) { if (c is android.app.Activity) { c.recreate(); break }; c = c.baseContext }
                }
                Chips(Str.t(R.string.dlg_settings_colour_vision), ColorVision.entries, runCatching { ColorVision.valueOf(look.colorVision) }.getOrDefault(ColorVision.OFF), { it.label }) { v -> update { it.copy(colorVision = v.name) } }
                Text(runCatching { ColorVision.valueOf(look.colorVision) }.getOrDefault(ColorVision.OFF).note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                SwitchRow(Str.t(R.string.dlg_settings_sound), look.sound) { v -> update { it.copy(sound = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_haptics), look.haptics) { v -> update { it.copy(haptics = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_animations), look.animations) { v -> update { it.copy(animations = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_legal_moves), look.showLegalMoves) { v -> update { it.copy(showLegalMoves = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_coordinates), look.showCoordinates) { v -> update { it.copy(showCoordinates = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_eval_bar), look.evalBar) { v -> update { it.copy(evalBar = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_high_contrast), look.highContrast) { v -> update { it.copy(highContrast = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_decorations), look.decorations) { v -> update { it.copy(decorations = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_tilt), look.tilt3d) { v -> update { it.copy(tilt3d = v) } }
                SwitchRow(Str.t(R.string.dlg_settings_themed_icon), look.themedIcon) { v -> update { it.copy(themedIcon = v) } }
                Text(Str.t(R.string.dlg_settings_icon_note), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val ctxW = LocalContext.current
                androidx.compose.material3.FilledTonalButton({
                    if (puech.moussat.netchess.DailyWidgetProvider.isPinSupported(ctxW)) puech.moussat.netchess.DailyWidgetProvider.requestPin(ctxW)
                    else android.widget.Toast.makeText(ctxW, Str.t(R.string.dlg_settings_widget_toast), android.widget.Toast.LENGTH_LONG).show()
                }, Modifier.fillMaxWidth()) { Text(Str.t(R.string.dlg_settings_add_widget)) }
                Text(Str.t(R.string.dlg_settings_about), fontWeight = FontWeight.SemiBold)
                androidx.compose.material3.OutlinedButton({
                    try {
                        ctxW.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse("https://kxkomega-alt.github.io/privacy/chess/"))
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                        android.widget.Toast.makeText(ctxW, Str.t(R.string.dlg_settings_no_browser), android.widget.Toast.LENGTH_LONG).show()
                    }
                }, Modifier.fillMaxWidth()) { Text(Str.t(R.string.dlg_settings_privacy)) }
                Text(Str.t(R.string.dlg_settings_privacy_note), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(value, onChange)
    }
}

@Composable
private fun ColorSliders(argb: Int, onChange: (Int) -> Unit) {
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    fun pack(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(GColor(argb)))
        Spacer(Modifier.width(10.dp))
        Text("#%02X%02X%02X".format(r, g, b), fontWeight = FontWeight.Medium)
    }
    for ((name, v, set) in listOf(
        Triple("R", r) { x: Int -> onChange(pack(x, g, b)) },
        Triple("G", g) { x: Int -> onChange(pack(r, x, b)) },
        Triple("B", b) { x: Int -> onChange(pack(r, g, x)) },
    )) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.width(20.dp))
            Slider(v.toFloat(), { set(it.toInt()) }, valueRange = 0f..255f, modifier = Modifier.weight(1f))
        }
    }
}

// ---------- history & stats ----------

@Composable
fun HistoryDialog(vm: GameViewModel, onClose: () -> Unit) {
    var entries by remember { mutableStateOf(vm.history()) }
    val vsComputer = entries.filter { it.mode == Mode.VS_COMPUTER }
    fun outcome(e: HistoryEntry) = when {
        e.mode == Mode.TWO_PLAYER -> when (e.winner) { Color.WHITE -> Str.t(R.string.dlg_history_white_won); Color.BLACK -> Str.t(R.string.dlg_history_black_won); null -> Str.t(R.string.dlg_history_draw) }
        e.winner == null -> Str.t(R.string.dlg_history_draw)
        e.winner == e.humanColor -> Str.t(R.string.dlg_history_won)
        else -> Str.t(R.string.dlg_history_lost)
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(Str.t(R.string.dlg_history_title)) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val w = vsComputer.count { it.winner == it.humanColor }
                val d = vsComputer.count { it.winner == null }
                val l = vsComputer.size - w - d
                Text(Str.t(R.string.dlg_history_vs_computer, w, d, l), fontWeight = FontWeight.Medium)
                Text(Str.t(R.string.dlg_history_puzzles_solved, vm.ui.puzzleSolvedCount), fontSize = 13.sp)
                HorizontalDivider()
                if (entries.isEmpty()) Text(Str.t(R.string.dlg_history_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyColumn(Modifier.heightIn(max = 340.dp)) {
                    items(entries) { e ->
                        Column(
                            Modifier.fillMaxWidth().clickable { vm.loadFromHistory(e); onClose() }.padding(vertical = 8.dp),
                        ) {
                            Text(
                                Str.t(R.string.dlg_history_entry_title, outcome(e), if (e.mode == Mode.VS_COMPUTER) Str.t(R.string.dlg_history_vs_level, e.level?.label ?: Str.t(R.string.dlg_history_computer)) else Str.t(R.string.dlg_history_two_players)),
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                Str.t(R.string.dlg_history_entry_detail, DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(e.time)), Str.plural(R.plurals.dlg_history_moves, (e.plies + 1) / 2), puech.moussat.netchess.GameResult(e.winner, e.reason).reasonText),
                                fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        HorizontalDivider()
                    }
                }
                if (entries.isNotEmpty()) Text(Str.t(R.string.dlg_history_tap_hint), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClose) { Text(Str.t(R.string.dlg_close)) } },
        dismissButton = { if (entries.isNotEmpty()) TextButton({ vm.clearHistory(); entries = emptyList() }) { Text(Str.t(R.string.dlg_history_clear)) } },
    )
}

// ---------- game review ----------

@Composable
fun ReviewDialog(state: ReviewState, onClose: () -> Unit, onJump: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(Str.t(R.string.dlg_review_title)) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (state.running) {
                    Text(Str.t(R.string.dlg_review_analysing, (state.progress * 100).toInt()))
                    LinearProgressIndicator(progress = { state.progress }, Modifier.fillMaxWidth())
                } else {
                    for (side in listOf(Color.WHITE, Color.BLACK)) {
                        val mine = state.entries.filter { it.mover == side }
                        Text(
                            Str.t(
                                R.string.dlg_review_side_summary,
                                Str.t(if (side == Color.WHITE) R.string.dlg_side_white else R.string.dlg_side_black),
                                Str.plural(R.plurals.dlg_review_blunders, mine.count { it.label == "??" }),
                                Str.plural(R.plurals.dlg_review_mistakes, mine.count { it.label == "?" }),
                                Str.plural(R.plurals.dlg_review_inaccuracies, mine.count { it.label == "?!" }),
                            ),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    EvalChart(state.evals)
                    val flagged = state.entries.filter { it.label.isNotEmpty() }
                    if (flagged.isEmpty()) Text(Str.t(R.string.dlg_review_none))
                    else LazyColumn(Modifier.heightIn(max = 240.dp)) {
                        items(flagged) { e ->
                            Row(
                                Modifier.fillMaxWidth().clickable { onJump(e.ply) }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${(e.ply + 1) / 2}${if (e.mover == Color.WHITE) "." else "…"} ${e.san}${e.label}", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                Text("-%.1f".format(e.lossCp / 100f), color = CheckRed)
                            }
                        }
                    }
                    Text(Str.t(R.string.dlg_review_hint), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { TextButton(onClose) { Text(Str.t(R.string.dlg_close)) } },
    )
}

@Composable
private fun EvalChart(evals: List<Int>) {
    if (evals.size < 2) return
    val line = MaterialTheme.colorScheme.primary
    val mid = MaterialTheme.colorScheme.outline
    Canvas(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        drawLine(mid, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1f)
        var prev: Offset? = null
        evals.forEachIndexed { i, v ->
            val x = size.width * i / (evals.size - 1)
            val y = size.height / 2 - (v.coerceIn(-1000, 1000) / 1000f) * (size.height / 2 - 4f)
            val p = Offset(x, y)
            prev?.let { drawLine(line, it, p, 3f) }
            prev = p
        }
    }
}

// ---------- import ----------

@Composable
fun ImportDialog(onClose: () -> Unit, onImport: (String) -> Boolean) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(Str.t(R.string.dlg_import_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(text, { text = it; error = false }, Modifier.fillMaxWidth().height(180.dp), isError = error, placeholder = { Text(Str.t(R.string.dlg_import_placeholder)) })
                if (error) Text(Str.t(R.string.dlg_import_error), color = CheckRed, fontSize = 13.sp)
                TextButton({
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.let { text = it.toString(); error = false }
                }) { Text(Str.t(R.string.dlg_import_paste)) }
            }
        },
        confirmButton = { TextButton({ if (onImport(text)) onClose() else error = true }, enabled = text.isNotBlank()) { Text(Str.t(R.string.dlg_import_button)) } },
        dismissButton = { TextButton(onClose) { Text(Str.t(R.string.dlg_cancel)) } },
    )
}
