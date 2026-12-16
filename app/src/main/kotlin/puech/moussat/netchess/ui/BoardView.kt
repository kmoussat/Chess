package puech.moussat.netchess.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import chess.engine.Piece
import chess.engine.PieceType
import chess.engine.Sq
import puech.moussat.netchess.R
import puech.moussat.netchess.UiState

/** Solid silhouette (fills the piece) and outline (draws the details) painters for each piece type. */
class PiecePainters(private val solid: Map<PieceType, Painter>, private val outline: Map<PieceType, Painter>) {
    fun DrawScope.drawPiece(piece: Piece, topLeft: Offset, side: Float) {
        val sil = solid.getValue(piece.type)
        val line = outline.getValue(piece.type)
        val sz = Size(side, side)
        translate(topLeft.x, topLeft.y) {
            if (piece.color == chess.engine.Color.WHITE) {
                with(sil) { draw(sz, colorFilter = ColorFilter.tint(BoardColors.whiteFill)) }
                with(line) { draw(sz, colorFilter = ColorFilter.tint(BoardColors.whiteLine)) }
            } else {
                with(sil) { draw(sz, colorFilter = ColorFilter.tint(BoardColors.blackFill)) }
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

@Composable
fun BoardView(state: UiState, painters: PiecePainters, onSquare: (Int) -> Unit, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val flipped = state.flipped
    Canvas(
        modifier
            .aspectRatio(1f)
            .pointerInput(flipped) {
                detectTapGestures { off ->
                    val cell = size.width / 8f
                    val col = (off.x / cell).toInt().coerceIn(0, 7)
                    val row = (off.y / cell).toInt().coerceIn(0, 7)
                    val file = if (flipped) 7 - col else col
                    val rank = if (flipped) row else 7 - row
                    onSquare(Sq.make(file, rank))
                }
            },
    ) {
        val cell = size.width / 8f
        fun origin(sq: Int): Offset {
            val col = if (flipped) 7 - Sq.file(sq) else Sq.file(sq)
            val row = if (flipped) Sq.rank(sq) else 7 - Sq.rank(sq)
            return Offset(col * cell, row * cell)
        }

        // squares
        for (sq in 0 until 64) {
            val light = (Sq.file(sq) + Sq.rank(sq)) % 2 == 1
            drawRect(if (light) BoardColors.light else BoardColors.dark, origin(sq), Size(cell, cell))
        }
        // last move
        state.lastMove?.let {
            drawRect(BoardColors.lastMove, origin(it.from), Size(cell, cell))
            drawRect(BoardColors.lastMove, origin(it.to), Size(cell, cell))
        }
        // check glow
        state.checkSquare?.let { sq ->
            val o = origin(sq)
            drawCircle(
                Brush.radialGradient(
                    listOf(BoardColors.check, BoardColors.check.copy(alpha = 0f)),
                    center = Offset(o.x + cell / 2, o.y + cell / 2),
                    radius = cell * 0.7f,
                ),
                radius = cell * 0.7f,
                center = Offset(o.x + cell / 2, o.y + cell / 2),
            )
        }
        // selection
        state.selected?.let { drawRect(BoardColors.selected, origin(it), Size(cell, cell)) }

        // coordinates
        val labelStyle = { c: Color -> TextStyle(color = c, fontSize = (cell / density / 4.4f).sp) }
        for (i in 0..7) {
            val file = if (flipped) 7 - i else i
            val rank = if (flipped) i else 7 - i
            val bottomSq = Sq.make(file, if (flipped) 7 else 0)
            val leftSq = Sq.make(if (flipped) 7 else 0, rank)
            val bLight = (Sq.file(bottomSq) + Sq.rank(bottomSq)) % 2 == 1
            val lLight = (Sq.file(leftSq) + Sq.rank(leftSq)) % 2 == 1
            val bo = origin(bottomSq)
            drawText(
                measurer, ('a' + file).toString(),
                Offset(bo.x + cell * 0.80f, bo.y + cell * 0.76f),
                labelStyle(if (bLight) BoardColors.dark else BoardColors.light),
            )
            val lo = origin(leftSq)
            drawText(
                measurer, ('1' + rank).toString(),
                Offset(lo.x + cell * 0.06f, lo.y + cell * 0.03f),
                labelStyle(if (lLight) BoardColors.dark else BoardColors.light),
            )
        }

        // pieces
        val pad = cell * 0.06f
        with(painters) {
            for (sq in 0 until 64) {
                val p = state.position[sq] ?: continue
                val o = origin(sq)
                drawPiece(p, Offset(o.x + pad, o.y + pad), cell - 2 * pad)
            }
        }

        // legal move hints
        for (sq in state.targets) {
            val o = origin(sq)
            val c = Offset(o.x + cell / 2, o.y + cell / 2)
            if (state.position[sq] != null) {
                drawCircle(BoardColors.hint, radius = cell * 0.46f, center = c, style = Stroke(width = cell * 0.09f))
            } else {
                drawCircle(BoardColors.hint, radius = cell * 0.16f, center = c)
            }
        }
    }
}

/** A single piece drawn at [size], used for captured-piece rows and the promotion picker. */
@Composable
fun PieceIcon(piece: Piece, painters: PiecePainters, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        with(painters) { drawPiece(piece, Offset.Zero, this@Canvas.size.width) }
    }
}
