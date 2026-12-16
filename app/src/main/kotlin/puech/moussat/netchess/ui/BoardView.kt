package puech.moussat.netchess.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import chess.engine.Move
import chess.engine.Piece
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.MoveEvent
import puech.moussat.netchess.R
import puech.moussat.netchess.UiState

val CheckRed = Color(0xFFE53935)

/** Solid silhouette (fills the piece) and outline (draws the details) painters for each piece type. */
class PiecePainters(private val solid: Map<PieceType, Painter>, private val outline: Map<PieceType, Painter>) {
    fun DrawScope.drawPiece(piece: Piece, topLeft: Offset, side: Float, theme: BoardTheme, alpha: Float = 1f) {
        val sil = solid.getValue(piece.type)
        val line = outline.getValue(piece.type)
        val sz = Size(side, side)
        translate(topLeft.x, topLeft.y) {
            if (piece.color == chess.engine.Color.WHITE) {
                with(sil) { draw(sz, alpha, ColorFilter.tint(theme.whiteFill)) }
                with(line) { draw(sz, alpha, ColorFilter.tint(theme.whiteLine)) }
            } else {
                with(sil) { draw(sz, alpha, ColorFilter.tint(theme.blackFill)) }
                theme.blackLine?.let { with(line) { draw(sz, alpha, ColorFilter.tint(it)) } }
            }
        }
    }
}

@Composable
fun rememberPiecePainters(): PiecePainters {
    val solid = mapOf(
        PieceType.PAWN to painterResource(R.drawable.ic_black_pawn),
        PieceType.KNIGHT to painterResource(R.drawable.ic_black_knight),
        PieceType.BISHOP to painterResource(R.drawable.ic_black_bishop),
        PieceType.ROOK to painterResource(R.drawable.ic_black_rook),
        PieceType.QUEEN to painterResource(R.drawable.ic_black_queen),
        PieceType.KING to painterResource(R.drawable.ic_black_king),
    )
    val outline = mapOf(
        PieceType.PAWN to painterResource(R.drawable.ic_white_pawn),
        PieceType.KNIGHT to painterResource(R.drawable.ic_white_knight),
        PieceType.BISHOP to painterResource(R.drawable.ic_white_bishop),
        PieceType.ROOK to painterResource(R.drawable.ic_white_rook),
        PieceType.QUEEN to painterResource(R.drawable.ic_white_queen),
        PieceType.KING to painterResource(R.drawable.ic_white_king),
    )
    return remember(solid, outline) { PiecePainters(solid, outline) }
}

private class DragState(val from: Int, var pos: Offset)

fun describePosition(pos: Position, status: String): String {
    val names = mapOf(
        PieceType.PAWN to "pawn", PieceType.KNIGHT to "knight", PieceType.BISHOP to "bishop",
        PieceType.ROOK to "rook", PieceType.QUEEN to "queen", PieceType.KING to "king",
    )
    val parts = ArrayList<String>()
    for (sq in 0 until 64) {
        val p = pos[sq] ?: continue
        parts.add("${if (p.color == chess.engine.Color.WHITE) "white" else "black"} ${names[p.type]} ${Sq.name(sq)}")
    }
    return "Chess board. $status. " + parts.joinToString(", ")
}

@Composable
fun BoardView(
    state: UiState,
    painters: PiecePainters,
    theme: BoardTheme,
    look: AppSettings,
    event: MoveEvent?,
    onSquare: (Int) -> Unit,
    onDragStart: (Int) -> Boolean,
    onDrop: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
) {
    val measurer = rememberTextMeasurer()
    val flipped = state.flipped
    val progress = remember { Animatable(1f) }
    var drag by remember { mutableStateOf<DragState?>(null) }
    val animating = if (state.viewing) null else event

    LaunchedEffect(animating?.serial) {
        if (animating != null && animating.animate && look.animations) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(190, easing = FastOutSlowInEasing))
        } else progress.snapTo(1f)
    }

    val highContrast = look.highContrast
    val describe = describePosition(state.position, (if (state.position.turn == chess.engine.Color.WHITE) "White" else "Black") + " to move")

    Canvas(
        modifier
            .aspectRatio(1f)
            .semantics { contentDescription = describe }
            .pointerInput(flipped, interactive) {
                if (!interactive) return@pointerInput
                detectTapGestures { off ->
                    val cell = size.width / 8f
                    val col = (off.x / cell).toInt().coerceIn(0, 7)
                    val row = (off.y / cell).toInt().coerceIn(0, 7)
                    onSquare(Sq.make(if (flipped) 7 - col else col, if (flipped) row else 7 - row))
                }
            }
            .pointerInput(flipped, interactive) {
                if (!interactive) return@pointerInput
                fun squareAt(off: Offset): Int {
                    val cell = size.width / 8f
                    val col = (off.x / cell).toInt().coerceIn(0, 7)
                    val row = (off.y / cell).toInt().coerceIn(0, 7)
                    return Sq.make(if (flipped) 7 - col else col, if (flipped) row else 7 - row)
                }
                detectDragGestures(
                    onDragStart = { off ->
                        val sq = squareAt(off)
                        drag = if (onDragStart(sq)) DragState(sq, off) else null
                    },
                    onDrag = { change, delta ->
                        drag?.let { d ->
                            change.consume()
                            drag = DragState(d.from, d.pos + delta)
                        }
                    },
                    onDragEnd = {
                        drag?.let { d -> onDrop(d.from, squareAt(d.pos)) }
                        drag = null
                    },
                    onDragCancel = { drag = null },
                )
            },
    ) {
        val cell = size.width / 8f
        fun origin(sq: Int): Offset {
            val col = if (flipped) 7 - Sq.file(sq) else Sq.file(sq)
            val row = if (flipped) Sq.rank(sq) else 7 - Sq.rank(sq)
            return Offset(col * cell, row * cell)
        }
        fun center(sq: Int): Offset = origin(sq) + Offset(cell / 2, cell / 2)

        // squares
        for (sq in 0 until 64) {
            val light = (Sq.file(sq) + Sq.rank(sq)) % 2 == 1
            drawRect(if (light) theme.light else theme.dark, origin(sq), Size(cell, cell))
        }
        val lastColor = if (highContrast) Color(0xAAFF9800) else theme.lastMove
        state.lastMove?.let {
            drawRect(lastColor, origin(it.from), Size(cell, cell))
            drawRect(lastColor, origin(it.to), Size(cell, cell))
        }
        state.checkSquare?.let { sq ->
            val c = center(sq)
            drawCircle(Brush.radialGradient(listOf(CheckRed, CheckRed.copy(alpha = 0f)), center = c, radius = cell * 0.7f), radius = cell * 0.7f, center = c)
        }
        state.selected?.let { drawRect(if (highContrast) Color(0xFFFFEB3B) else theme.selected, origin(it), Size(cell, cell)) }
        drag?.let { d ->
            val target = run {
                val col = (d.pos.x / cell).toInt().coerceIn(0, 7)
                val row = (d.pos.y / cell).toInt().coerceIn(0, 7)
                Sq.make(if (flipped) 7 - col else col, if (flipped) row else 7 - row)
            }
            if (target in state.targets) drawRect(Color(0x55FFFFFF), origin(target), Size(cell, cell))
        }

        if (look.showCoordinates) {
            val style = { c: Color -> TextStyle(color = c, fontSize = (cell / density / 4.4f).sp) }
            for (i in 0..7) {
                val file = if (flipped) 7 - i else i
                val rank = if (flipped) i else 7 - i
                val bottomSq = Sq.make(file, if (flipped) 7 else 0)
                val leftSq = Sq.make(if (flipped) 7 else 0, rank)
                val bLight = (Sq.file(bottomSq) + Sq.rank(bottomSq)) % 2 == 1
                val lLight = (Sq.file(leftSq) + Sq.rank(leftSq)) % 2 == 1
                val bo = origin(bottomSq)
                drawText(measurer, ('a' + file).toString(), Offset(bo.x + cell * 0.80f, bo.y + cell * 0.76f), style(if (bLight) theme.dark else theme.light))
                val lo = origin(leftSq)
                drawText(measurer, ('1' + rank).toString(), Offset(lo.x + cell * 0.06f, lo.y + cell * 0.03f), style(if (lLight) theme.dark else theme.light))
            }
        }

        // pieces (the one being dragged is drawn later under the finger)
        val pad = cell * 0.06f
        val move = animating?.move
        val t = progress.value
        // castling moves the rook too
        var rookFrom = -1
        var rookTo = -1
        if (move != null && state.position[move.to]?.type == PieceType.KING && kotlin.math.abs(move.to - move.from) == 2) {
            if (move.to > move.from) { rookFrom = move.to + 1; rookTo = move.to - 1 } else { rookFrom = move.to - 2; rookTo = move.to + 1 }
        }
        with(painters) {
            for (sq in 0 until 64) {
                val p = state.position[sq] ?: continue
                if (drag?.from == sq) continue
                var o = origin(sq)
                if (move != null && t < 1f) {
                    if (sq == move.to) o = lerpOffset(origin(move.from), o, t)
                    else if (sq == rookTo && rookFrom >= 0) o = lerpOffset(origin(rookFrom), o, t)
                }
                drawPiece(p, Offset(o.x + pad, o.y + pad), cell - 2 * pad, theme)
            }
        }

        // hint arrow
        state.hint?.let { drawArrow(center(it.from), center(it.to), cell, Color(0xCC1E88E5)) }

        // legal move hints
        if (look.showLegalMoves) {
            val hintColor = if (highContrast) Color(0xCC000000) else Color(0x55000000)
            for (sq in state.targets) {
                val c = center(sq)
                if (state.position[sq] != null) drawCircle(hintColor, radius = cell * 0.46f, center = c, style = Stroke(width = cell * 0.09f))
                else drawCircle(hintColor, radius = cell * (if (highContrast) 0.2f else 0.16f), center = c)
            }
        }

        // dragged piece on top, a little larger, centred on the finger
        drag?.let { d ->
            val p = state.position[d.from] ?: return@let
            val big = cell * 1.25f
            with(painters) { drawPiece(p, Offset(d.pos.x - big / 2, d.pos.y - big / 2 - cell * 0.25f), big, theme) }
        }
    }
}

private fun lerpOffset(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private fun DrawScope.drawArrow(from: Offset, to: Offset, cell: Float, color: Color) {
    val dx = to.x - from.x
    val dy = to.y - from.y
    val len = kotlin.math.sqrt(dx * dx + dy * dy)
    if (len < 1f) return
    val ux = dx / len
    val uy = dy / len
    val head = cell * 0.38f
    val start = Offset(from.x + ux * cell * 0.2f, from.y + uy * cell * 0.2f)
    val tip = Offset(to.x - ux * cell * 0.05f, to.y - uy * cell * 0.05f)
    val baseEnd = Offset(tip.x - ux * head, tip.y - uy * head)
    drawLine(color, start, baseEnd, strokeWidth = cell * 0.16f, cap = StrokeCap.Round)
    val px = -uy
    val py = ux
    val path = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(baseEnd.x + px * head * 0.62f, baseEnd.y + py * head * 0.62f)
        lineTo(baseEnd.x - px * head * 0.62f, baseEnd.y - py * head * 0.62f)
        close()
    }
    drawPath(path, color)
}

/** A single piece drawn at [size], used for captured-piece rows, the promotion picker and previews. */
@Composable
fun PieceIcon(piece: Piece, painters: PiecePainters, theme: BoardTheme, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        with(painters) { drawPiece(piece, Offset.Zero, this@Canvas.size.width, theme) }
    }
}
