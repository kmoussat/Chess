package puech.moussat.netchess.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chess.engine.Color
import chess.engine.GameStatus
import chess.engine.Level
import chess.engine.Piece
import chess.engine.PieceType
import puech.moussat.netchess.GameSettings
import puech.moussat.netchess.GameViewModel
import puech.moussat.netchess.Mode
import puech.moussat.netchess.TimeControl
import puech.moussat.netchess.UiState

@Composable
fun GameScreen(vm: GameViewModel) {
    val s = vm.ui
    val painters = rememberPiecePainters()
    var showNew by remember { mutableStateOf(false) }
    var confirmResign by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(8.dp)) {
        val maxW = maxWidth
        val maxH = maxHeight
        val landscape = maxW > maxH
        if (landscape) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val side = minOf(maxH, maxW * 0.62f)
                BoardView(s, painters, vm::onSquareTapped, Modifier.size(side).align(Alignment.CenterVertically))
                Column(Modifier.weight(1f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerBar(vm, s, painters, top = true)
                    MoveList(s.san, vertical = true, modifier = Modifier.weight(1f))
                    StatusLine(s)
                    PlayerBar(vm, s, painters, top = false)
                    Controls(s, { showNew = true }, vm::undo, vm::flipBoard, { confirmResign = true })
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerBar(vm, s, painters, top = true)
                BoardView(s, painters, vm::onSquareTapped, Modifier.fillMaxWidth())
                PlayerBar(vm, s, painters, top = false)
                StatusLine(s)
                MoveList(s.san, vertical = false, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.weight(1f))
                Controls(s, { showNew = true }, vm::undo, vm::flipBoard, { confirmResign = true })
            }
        }
    }

    if (showNew) NewGameDialog(vm.currentSettings(), onDismiss = { showNew = false }) {
        showNew = false
        vm.newGame(it)
    }
    if (confirmResign) {
        AlertDialog(
            onDismissRequest = { confirmResign = false },
            title = { Text("Resign?") },
            text = { Text("The game will be lost.") },
            confirmButton = { TextButton({ confirmResign = false; vm.resign() }) { Text("Resign") } },
            dismissButton = { TextButton({ confirmResign = false }) { Text("Keep playing") } },
        )
    }
    s.promotion?.let {
        val color = s.position[it.first]?.color ?: s.position.turn
        PromotionDialog(color, painters, vm::choosePromotion, vm::cancelPromotion)
    }
    if (s.showResult) {
        val r = s.result!!
        AlertDialog(
            onDismissRequest = vm::dismissResult,
            title = { Text(r.title) },
            text = { Text("by ${r.reason}") },
            confirmButton = { TextButton({ vm.dismissResult(); showNew = true }) { Text("New game") } },
            dismissButton = { TextButton(vm::dismissResult) { Text("View board") } },
        )
    }
}

@Composable
private fun PlayerBar(vm: GameViewModel, s: UiState, painters: PiecePainters, top: Boolean) {
    // top bar belongs to the side shown at the top of the board
    val color = if (top != s.flipped) Color.BLACK else Color.WHITE
    val vsComputer = s.settings.mode == Mode.VS_COMPUTER
    val name = when {
        vsComputer && color != s.settings.humanColor -> "Computer (${s.settings.level.label})"
        vsComputer -> "You"
        else -> if (color == Color.WHITE) "White" else "Black"
    }
    val captured = if (color == Color.WHITE) s.capturedByWhite else s.capturedByBlack
    val advantage = if (color == Color.WHITE) s.balance else -s.balance
    val active = s.result == null && s.position.turn == color
    val ms = if (color == Color.WHITE) vm.whiteMs else vm.blackMs

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(14.dp).clip(RoundedCornerShape(7.dp))
                .background(if (color == Color.WHITE) BoardColors.whiteFill else BoardColors.blackFill),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name + if (s.thinking && vsComputer && color != s.settings.humanColor) " – thinking…" else "",
                fontWeight = FontWeight.SemiBold,
            )
            if (captured.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(18.dp)) {
                    val opponent = if (color == Color.WHITE) Color.BLACK else Color.WHITE
                    captured.forEach { t -> PieceIcon(Piece.of(opponent, t), painters, 16.dp) }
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
                color = if (ms < 20_000 && active) BoardColors.check else MaterialTheme.colorScheme.onSurface,
            )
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
private fun StatusLine(s: UiState) {
    val text = when {
        s.result != null -> "${s.result.title} – ${s.result.reason}"
        s.status == GameStatus.CHECK -> (if (s.position.turn == Color.WHITE) "White" else "Black") + " is in check"
        else -> (if (s.position.turn == Color.WHITE) "White" else "Black") + " to move"
    }
    Text(
        text,
        Modifier.fillMaxWidth(),
        fontWeight = FontWeight.Medium,
        color = if (s.status == GameStatus.CHECK) BoardColors.check else MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun MoveList(san: List<String>, vertical: Boolean, modifier: Modifier) {
    val rows = remember(san) { san.chunked(2) }
    val listState = rememberLazyListState()
    LaunchedEffect(rows.size) { if (rows.isNotEmpty()) listState.animateScrollToItem(rows.lastIndex) }
    val shape = RoundedCornerShape(10.dp)
    val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    if (vertical) {
        LazyColumn(modifier.fillMaxWidth().clip(shape).background(bg).padding(8.dp), state = listState) {
            itemsIndexed(rows) { i, pair ->
                Row {
                    Text("${i + 1}.", Modifier.width(36.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(pair[0], Modifier.width(80.dp), fontWeight = FontWeight.Medium)
                    Text(pair.getOrElse(1) { "" }, fontWeight = FontWeight.Medium)
                }
            }
        }
    } else {
        LazyRow(
            modifier.height(36.dp).clip(shape).background(bg).padding(horizontal = 8.dp),
            state = listState,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (rows.isEmpty()) item { Text("Moves will appear here", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            itemsIndexed(rows) { i, pair ->
                Text(
                    "${i + 1}. ${pair[0]}" + (pair.getOrNull(1)?.let { " $it" } ?: ""),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun Controls(s: UiState, onNew: () -> Unit, onUndo: () -> Unit, onFlip: () -> Unit, onResign: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilledTonalButton(onNew, Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)) { Text("New") }
        OutlinedButton(onUndo, Modifier.weight(1f), enabled = s.canUndo, contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)) { Text("Undo") }
        OutlinedButton(onFlip, Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)) { Text("Flip") }
        OutlinedButton(onResign, Modifier.weight(1f), enabled = s.result == null && s.canUndo, contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)) { Text("Resign") }
    }
}

@Composable
private fun PromotionDialog(color: Color, painters: PiecePainters, onPick: (PieceType) -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Promote to") },
        text = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (t in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                    Box(
                        Modifier.size(60.dp).clip(RoundedCornerShape(10.dp)).background(BoardColors.dark)
                            .clickable { onPick(t) },
                        contentAlignment = Alignment.Center,
                    ) { PieceIcon(Piece.of(color, t), painters, 52.dp) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onCancel) { Text("Cancel") } },
    )
}

@Composable
private fun NewGameDialog(initial: GameSettings, onDismiss: () -> Unit, onStart: (GameSettings) -> Unit) {
    var mode by remember { mutableStateOf(initial.mode) }
    var color by remember { mutableStateOf(initial.humanColor) }
    var level by remember { mutableStateOf(initial.level) }
    var tc by remember { mutableStateOf(initial.timeControl) }
    var random by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New game") },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Chips("Opponent", Mode.entries, mode, { it.label }) { mode = it }
                if (mode == Mode.VS_COMPUTER) {
                    Chips("You play", listOf("White", "Black", "Random"), if (random) "Random" else if (color == Color.WHITE) "White" else "Black", { it }) {
                        random = it == "Random"
                        if (it == "White") color = Color.WHITE
                        if (it == "Black") color = Color.BLACK
                    }
                    Chips("Level", Level.entries, level, { it.label }) { level = it }
                }
                Chips("Time", TimeControl.entries, tc, { it.label }) { tc = it }
            }
        },
        confirmButton = {
            TextButton({
                val human = if (random) (if (kotlin.random.Random.nextBoolean()) Color.WHITE else Color.BLACK) else color
                onStart(GameSettings(mode, human, level, tc))
            }) { Text("Start") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun <T> Chips(title: String, options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    Column {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { o ->
                androidx.compose.material3.FilterChip(
                    selected = o == selected,
                    onClick = { onPick(o) },
                    label = { Text(label(o)) },
                )
            }
        }
    }
}
