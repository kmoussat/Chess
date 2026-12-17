package puech.moussat.netchess.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import chess.engine.Piece
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.MoveEvent
import puech.moussat.netchess.R
import puech.moussat.netchess.Str
import puech.moussat.netchess.UiState

val CheckRed: Color get() = A11y.danger

/** Solid silhouette (fills the piece) and outline (draws the details) painters for each piece type. */
class PiecePainters(private val solid: Map<PieceType, Painter>, private val outline: Map<PieceType, Painter>) {
    /** Draws a piece with a soft drop shadow and a light bevel on its upper-left edge. */
    fun DrawScope.drawPiece(piece: Piece, topLeft: Offset, side: Float, theme: BoardTheme, alpha: Float = 1f, depth: Float = 1f) {
        val sil = solid.getValue(piece.type)
        val line = outline.getValue(piece.type)
        val sz = Size(side, side)
        val d = side * 0.016f * depth
        val white = piece.color == chess.engine.Color.WHITE
        val fill = if (white) theme.whiteFill else theme.blackFill
        translate(topLeft.x, topLeft.y) {
            // drop shadow
            translate(d * 1.4f, d * 2.4f) { with(sil) { draw(sz, alpha * 0.34f, ColorFilter.tint(Color.Black)) } }
            // bevel highlight, offset up-left so a thin lit rim shows around the fill
            translate(-d * 0.7f, -d * 0.7f) {
                with(sil) { draw(sz, alpha * 0.9f, ColorFilter.tint(lerp(fill, Color.White, if (white) 0.7f else 0.32f))) }
            }
            with(sil) { draw(sz, alpha, ColorFilter.tint(fill)) }
            if (white) with(line) { draw(sz, alpha, ColorFilter.tint(theme.whiteLine)) }
            else theme.blackLine?.let { with(line) { draw(sz, alpha, ColorFilter.tint(it)) } }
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
    val parts = ArrayList<String>()
    for (sq in 0 until 64) {
        val p = pos[sq] ?: continue
        val white = p.color == chess.engine.Color.WHITE
        val res = when (p.type) {
            PieceType.PAWN -> if (white) R.string.a11y_white_pawn_at else R.string.a11y_black_pawn_at
            PieceType.KNIGHT -> if (white) R.string.a11y_white_knight_at else R.string.a11y_black_knight_at
            PieceType.BISHOP -> if (white) R.string.a11y_white_bishop_at else R.string.a11y_black_bishop_at
            PieceType.ROOK -> if (white) R.string.a11y_white_rook_at else R.string.a11y_black_rook_at
            PieceType.QUEEN -> if (white) R.string.a11y_white_queen_at else R.string.a11y_black_queen_at
            PieceType.KING -> if (white) R.string.a11y_white_king_at else R.string.a11y_black_king_at
        }
        parts.add(Str.t(res, Sq.name(sq)))
    }
    return Str.t(R.string.a11y_board_description, status, parts.joinToString(", "))
}

/** The static board: squares, textures, sheen, neon edge and coordinates. Redrawn only when the look changes. */
@Composable
private fun BoardBackground(theme: BoardTheme, flipped: Boolean, coords: Boolean, modifier: Modifier) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier) {
        val cell = size.width / 8f
        fun origin(sq: Int): Offset {
            val col = if (flipped) 7 - Sq.file(sq) else Sq.file(sq)
            val row = if (flipped) Sq.rank(sq) else 7 - Sq.rank(sq)
            return Offset(col * cell, row * cell)
        }
        for (sq in 0 until 64) {
            val light = (Sq.file(sq) + Sq.rank(sq)) % 2 == 1
            val o = origin(sq)
            drawRect(if (light) theme.light else theme.dark, o, Size(cell, cell))
            drawSquareTexture(theme, sq, o, cell, light)
        }
        // soft light sheen across the whole board
        drawRect(
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Black.copy(alpha = 0.10f)),
                start = Offset.Zero, end = Offset(size.width, size.height),
            ),
        )
        if (theme.glow) {
            for ((i, w) in listOf(0.05f, 0.03f, 0.012f).withIndex()) {
                drawRect(theme.accent.copy(alpha = 0.10f + 0.12f * i), Offset.Zero, size, style = Stroke(cell * w))
            }
        }
        if (coords) {
            val style = { c: Color -> TextStyle(color = c, fontSize = (cell / 4.4f).toSp(), fontWeight = FontWeight.SemiBold) }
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
    }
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
    onLongPress: ((Int) -> Unit)? = null,
) {
    val flipped = state.flipped
    val progress = remember { Animatable(1f) }
    var drag by remember { mutableStateOf<DragState?>(null) }
    val animating = if (state.viewing) null else event
    var lastAnimated by rememberSaveable { mutableIntStateOf(-1) }

    LaunchedEffect(animating?.serial) {
        if (animating != null && animating.animate && look.animations && animating.serial != lastAnimated) {
            lastAnimated = animating.serial
            progress.snapTo(0f)
            progress.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow))
        } else progress.snapTo(1f)
    }

    val pulse = if (state.checkSquare != null) {
        rememberInfiniteTransition(label = "check").animateFloat(0.45f, 1f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "pulse")
    } else null

    val highContrast = look.highContrast
    val describe = describePosition(state.position, Str.t(if (state.position.turn == chess.engine.Color.WHITE) R.string.a11y_white_to_move else R.string.a11y_black_to_move))

    Box(modifier.aspectRatio(1f).semantics { contentDescription = describe }) {
        BoardBackground(theme, flipped, look.showCoordinates, Modifier.fillMaxSize())
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(flipped, interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures(
                        onLongPress = { off ->
                            val cell = size.width / 8f
                            val col = (off.x / cell).toInt().coerceIn(0, 7)
                            val row = (off.y / cell).toInt().coerceIn(0, 7)
                            onLongPress?.invoke(Sq.make(if (flipped) 7 - col else col, if (flipped) row else 7 - row))
                        },
                    ) { off ->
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

            fun glowSquare(sq: Int, c: Color) {
                val o = origin(sq)
                val ctr = Offset(o.x + cell / 2, o.y + cell / 2)
                drawRect(Brush.radialGradient(listOf(c, c.copy(alpha = c.alpha * 0.55f)), ctr, cell * 0.8f), o, Size(cell, cell))
                drawRect(c.copy(alpha = (c.alpha * 0.9f).coerceAtMost(1f)), o + Offset(cell * 0.03f, cell * 0.03f), Size(cell * 0.94f, cell * 0.94f), style = Stroke(cell * 0.03f))
            }

            val lastColor = if (highContrast) Color(0xAAFF9800) else theme.lastMove
            state.lastMove?.let { glowSquare(it.from, lastColor); glowSquare(it.to, lastColor) }

            state.checkSquare?.let { sq ->
                val c = center(sq)
                val a = pulse?.value ?: 1f
                val r = cell * (0.62f + 0.22f * a)
                drawCircle(Brush.radialGradient(listOf(CheckRed.copy(alpha = 0.95f * a), CheckRed.copy(alpha = 0f)), center = c, radius = r), radius = r, center = c)
                if (A11y.on) drawCircle(CheckRed, radius = cell * 0.46f, center = c, style = Stroke(cell * 0.07f)) // a shape cue, not only a colour
            }
            state.selected?.let {
                val sel = if (highContrast) Color(0xFFFFEB3B) else theme.selected
                glowSquare(it, sel)
                drawRect(Color.White.copy(alpha = 0.85f), origin(it) + Offset(cell * 0.04f, cell * 0.04f), Size(cell * 0.92f, cell * 0.92f), style = Stroke(cell * 0.04f))
            }
            drag?.let { d ->
                val col = (d.pos.x / cell).toInt().coerceIn(0, 7)
                val row = (d.pos.y / cell).toInt().coerceIn(0, 7)
                val target = Sq.make(if (flipped) 7 - col else col, if (flipped) row else 7 - row)
                if (target in state.targets) drawRect(Color(0x55FFFFFF), origin(target), Size(cell, cell))
            }

            // pieces (the one being dragged is drawn later under the finger)
            val pad = cell * 0.06f
            val move = animating?.move
            val t = progress.value
            val tc = t.coerceIn(0f, 1f)
            var rookFrom = -1
            var rookTo = -1
            if (move != null && state.position[move.to]?.type == PieceType.KING && kotlin.math.abs(move.to - move.from) == 2) {
                if (move.to > move.from) { rookFrom = move.to + 1; rookTo = move.to - 1 } else { rookFrom = move.to - 2; rookTo = move.to + 1 }
            }
            with(painters) {
                // the captured piece shrinks and fades while the capturer arrives
                if (animating?.captured != null && animating.capturedSq >= 0 && tc < 1f) {
                    val o = origin(animating.capturedSq)
                    val c = Offset(o.x + cell / 2, o.y + cell / 2)
                    scale(1f - 0.5f * tc, 1f - 0.5f * tc, pivot = c) {
                        drawPiece(animating.captured, Offset(o.x + pad, o.y + pad), cell - 2 * pad, theme, alpha = 1f - tc)
                    }
                    drawCircle(Color.White.copy(alpha = 0.55f * (1f - tc)), cell * (0.25f + 0.55f * tc), c, style = Stroke(cell * 0.05f * (1f - tc)))
                }
                for (sq in 0 until 64) {
                    val p = state.position[sq] ?: continue
                    if (drag?.from == sq) continue
                    var o = origin(sq)
                    var lift = 0f
                    if (move != null && t < 1f) {
                        if (sq == move.to) {
                            o = Offset(origin(move.from).x + (o.x - origin(move.from).x) * t, origin(move.from).y + (o.y - origin(move.from).y) * t)
                            lift = kotlin.math.sin(Math.PI.toFloat() * tc)
                        } else if (sq == rookTo && rookFrom >= 0) {
                            o = Offset(origin(rookFrom).x + (o.x - origin(rookFrom).x) * t, origin(rookFrom).y + (o.y - origin(rookFrom).y) * t)
                        }
                    }
                    if (lift > 0f) {
                        val c = Offset(o.x + cell / 2, o.y + cell / 2)
                        scale(1f + 0.12f * lift, 1f + 0.12f * lift, pivot = c) {
                            drawPiece(p, Offset(o.x + pad, o.y + pad - cell * 0.04f * lift), cell - 2 * pad, theme, depth = 1f + lift)
                        }
                    } else drawPiece(p, Offset(o.x + pad, o.y + pad), cell - 2 * pad, theme)
                }
            }

            state.hint?.let { drawArrow(center(it.from), center(it.to), cell, A11y.hintArrow) }

            if (look.showLegalMoves) {
                val hintColor = if (highContrast || A11y.on) Color(0xCC000000) else Color(0x55000000)
                for (sq in state.targets) {
                    val c = center(sq)
                    val dotR = cell * (if (highContrast || A11y.on) 0.2f else 0.16f)
                    if (A11y.on) drawCircle(Color.White.copy(alpha = 0.85f), radius = (if (state.position[sq] != null) cell * 0.46f else dotR) + cell * 0.035f, center = c, style = if (state.position[sq] != null) Stroke(cell * 0.14f) else androidx.compose.ui.graphics.drawscope.Fill)
                    if (state.position[sq] != null) drawCircle(hintColor, radius = cell * 0.46f, center = c, style = Stroke(width = cell * 0.09f))
                    else drawCircle(hintColor, radius = dotR, center = c)
                }
            }

            drag?.let { d ->
                val p = state.position[d.from] ?: return@let
                val big = cell * 1.3f
                with(painters) { drawPiece(p, Offset(d.pos.x - big / 2, d.pos.y - big / 2 - cell * 0.3f), big, theme, depth = 2.4f) }
            }
        }
    }
}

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
