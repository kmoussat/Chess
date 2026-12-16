package puech.moussat.netchess.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/** The app's own icon set. Every icon is drawn from simple paths, so it follows the theme colours. */
enum class IconKind {
    PLUS, UNDO, FLIP, PALETTE, BULB, EQUALS, CHECK, FLAG, MENU, HOME, PLAY, TRASH, CLOCK, PUZZLE,
    SKIP_BACK, STEP_BACK, STEP_FWD, SKIP_FWD, TROPHY, FACE_SAD, USERS, STAR,
    SNOW, BAT, CLOVER, LEAF, SPARK, BOOK, FILM, INFO, BACK, PAUSE, ROUTE, FLAME,
}

@Composable
fun ChessIcon(kind: IconKind, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) { drawChessIcon(kind, tint, Offset.Zero, this.size.width) }
}

fun DrawScope.drawChessIcon(kind: IconKind, color: Color, o: Offset, s: Float, alpha: Float = 1f) {
    val c = color.copy(alpha = color.alpha * alpha)
    val w = s * 0.085f
    val line = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun pt(x: Float, y: Float) = Offset(o.x + x * s, o.y + y * s)
    fun seg(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = w) = drawLine(c, pt(x1, y1), pt(x2, y2), width, StrokeCap.Round)
    fun poly(vararg v: Float, fill: Boolean = false, close: Boolean = false) {
        val p = Path().apply {
            moveTo(o.x + v[0] * s, o.y + v[1] * s)
            var i = 2
            while (i < v.size) { lineTo(o.x + v[i] * s, o.y + v[i + 1] * s); i += 2 }
            if (close || fill) close()
        }
        drawPath(p, c, style = if (fill) Fill else line)
    }
    fun circle(x: Float, y: Float, r: Float, fill: Boolean = false) =
        drawCircle(c, r * s, pt(x, y), style = if (fill) Fill else line)

    when (kind) {
        IconKind.PLUS -> { seg(0.5f, 0.2f, 0.5f, 0.8f); seg(0.2f, 0.5f, 0.8f, 0.5f) }
        IconKind.UNDO -> {
            val p = Path().apply {
                moveTo(o.x + 0.2f * s, o.y + 0.45f * s)
                lineTo(o.x + 0.55f * s, o.y + 0.45f * s)
                cubicTo(o.x + 0.80f * s, o.y + 0.45f * s, o.x + 0.80f * s, o.y + 0.78f * s, o.x + 0.55f * s, o.y + 0.78f * s)
                lineTo(o.x + 0.32f * s, o.y + 0.78f * s)
            }
            drawPath(p, c, style = line)
            poly(0.34f, 0.27f, 0.18f, 0.45f, 0.34f, 0.63f)
        }
        IconKind.FLIP -> {
            seg(0.33f, 0.8f, 0.33f, 0.22f); poly(0.2f, 0.35f, 0.33f, 0.22f, 0.46f, 0.35f)
            seg(0.67f, 0.2f, 0.67f, 0.78f); poly(0.54f, 0.65f, 0.67f, 0.78f, 0.8f, 0.65f)
        }
        IconKind.PALETTE -> {
            circle(0.5f, 0.5f, 0.34f)
            circle(0.37f, 0.42f, 0.055f, true); circle(0.55f, 0.34f, 0.055f, true); circle(0.67f, 0.5f, 0.055f, true); circle(0.42f, 0.62f, 0.055f, true)
        }
        IconKind.BULB -> {
            circle(0.5f, 0.4f, 0.24f)
            seg(0.4f, 0.74f, 0.6f, 0.74f); seg(0.43f, 0.85f, 0.57f, 0.85f)
            seg(0.44f, 0.64f, 0.44f, 0.74f); seg(0.56f, 0.64f, 0.56f, 0.74f)
        }
        IconKind.EQUALS -> { seg(0.2f, 0.38f, 0.8f, 0.38f); seg(0.2f, 0.62f, 0.8f, 0.62f) }
        IconKind.CHECK -> poly(0.2f, 0.52f, 0.42f, 0.72f, 0.8f, 0.3f)
        IconKind.FLAG -> { seg(0.3f, 0.14f, 0.3f, 0.88f); poly(0.3f, 0.2f, 0.8f, 0.34f, 0.3f, 0.5f, fill = true) }
        IconKind.MENU -> { seg(0.22f, 0.3f, 0.78f, 0.3f); seg(0.22f, 0.5f, 0.78f, 0.5f); seg(0.22f, 0.7f, 0.78f, 0.7f) }
        IconKind.HOME -> {
            poly(0.14f, 0.5f, 0.5f, 0.17f, 0.86f, 0.5f)
            poly(0.25f, 0.44f, 0.25f, 0.83f, 0.75f, 0.83f, 0.75f, 0.44f)
            poly(0.43f, 0.83f, 0.43f, 0.62f, 0.57f, 0.62f, 0.57f, 0.83f)
        }
        IconKind.PLAY -> poly(0.32f, 0.2f, 0.8f, 0.5f, 0.32f, 0.8f, fill = true)
        IconKind.TRASH -> {
            seg(0.2f, 0.3f, 0.8f, 0.3f); poly(0.4f, 0.3f, 0.4f, 0.18f, 0.6f, 0.18f, 0.6f, 0.3f)
            poly(0.29f, 0.3f, 0.34f, 0.84f, 0.66f, 0.84f, 0.71f, 0.3f)
            seg(0.45f, 0.44f, 0.46f, 0.72f, w * 0.8f); seg(0.55f, 0.44f, 0.54f, 0.72f, w * 0.8f)
        }
        IconKind.CLOCK -> { circle(0.5f, 0.5f, 0.34f); seg(0.5f, 0.5f, 0.5f, 0.28f); seg(0.5f, 0.5f, 0.66f, 0.6f) }
        IconKind.PUZZLE -> {
            // jigsaw silhouette: a body with a knob on top and one on the right
            drawRoundRect(c, pt(0.16f, 0.32f), Size(0.64f * s, 0.54f * s), androidx.compose.ui.geometry.CornerRadius(0.06f * s))
            drawCircle(c, 0.11f * s, pt(0.46f, 0.24f))
            drawCircle(c, 0.11f * s, pt(0.88f, 0.59f))
        }
        IconKind.SKIP_BACK -> { seg(0.24f, 0.24f, 0.24f, 0.76f); poly(0.8f, 0.24f, 0.8f, 0.76f, 0.36f, 0.5f, fill = true) }
        IconKind.STEP_BACK -> poly(0.72f, 0.22f, 0.72f, 0.78f, 0.28f, 0.5f, fill = true)
        IconKind.STEP_FWD -> poly(0.28f, 0.22f, 0.28f, 0.78f, 0.72f, 0.5f, fill = true)
        IconKind.SKIP_FWD -> { seg(0.76f, 0.24f, 0.76f, 0.76f); poly(0.2f, 0.24f, 0.2f, 0.76f, 0.64f, 0.5f, fill = true) }
        IconKind.TROPHY -> {
            val cup = Path().apply {
                moveTo(o.x + 0.28f * s, o.y + 0.16f * s); lineTo(o.x + 0.72f * s, o.y + 0.16f * s)
                lineTo(o.x + 0.68f * s, o.y + 0.44f * s)
                quadraticTo(o.x + 0.5f * s, o.y + 0.66f * s, o.x + 0.32f * s, o.y + 0.44f * s); close()
            }
            drawPath(cup, c, style = Fill)
            val l = Path().apply { moveTo(o.x + 0.28f * s, o.y + 0.24f * s); cubicTo(o.x + 0.06f * s, o.y + 0.24f * s, o.x + 0.1f * s, o.y + 0.5f * s, o.x + 0.35f * s, o.y + 0.5f * s) }
            val r = Path().apply { moveTo(o.x + 0.72f * s, o.y + 0.24f * s); cubicTo(o.x + 0.94f * s, o.y + 0.24f * s, o.x + 0.9f * s, o.y + 0.5f * s, o.x + 0.65f * s, o.y + 0.5f * s) }
            drawPath(l, c, style = line); drawPath(r, c, style = line)
            seg(0.5f, 0.6f, 0.5f, 0.76f); seg(0.32f, 0.84f, 0.68f, 0.84f, w * 1.3f)
        }
        IconKind.FACE_SAD -> {
            circle(0.5f, 0.5f, 0.38f)
            circle(0.38f, 0.42f, 0.04f, true); circle(0.62f, 0.42f, 0.04f, true)
            val m = Path().apply { moveTo(o.x + 0.33f * s, o.y + 0.7f * s); quadraticTo(o.x + 0.5f * s, o.y + 0.54f * s, o.x + 0.67f * s, o.y + 0.7f * s) }
            drawPath(m, c, style = line)
        }
        IconKind.USERS -> {
            circle(0.36f, 0.32f, 0.12f); circle(0.66f, 0.36f, 0.1f)
            val a = Path().apply { moveTo(o.x + 0.14f * s, o.y + 0.82f * s); quadraticTo(o.x + 0.36f * s, o.y + 0.42f * s, o.x + 0.58f * s, o.y + 0.82f * s) }
            val b = Path().apply { moveTo(o.x + 0.56f * s, o.y + 0.5f * s); quadraticTo(o.x + 0.68f * s, o.y + 0.46f * s, o.x + 0.88f * s, o.y + 0.82f * s) }
            drawPath(a, c, style = line); drawPath(b, c, style = line)
        }
        IconKind.STAR -> {
            val p = Path()
            for (i in 0 until 10) {
                val ang = Math.PI * 2 * i / 10 - Math.PI / 2
                val rad = if (i % 2 == 0) 0.46f else 0.2f
                val x = o.x + (0.5f + rad * Math.cos(ang).toFloat()) * s
                val y = o.y + (0.54f + rad * Math.sin(ang).toFloat()) * s
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close(); drawPath(p, c, style = Fill)
        }
        IconKind.FLAME -> {
            val p = Path().apply {
                moveTo(o.x + 0.5f * s, o.y + 0.06f * s)
                cubicTo(o.x + 0.82f * s, o.y + 0.36f * s, o.x + 0.84f * s, o.y + 0.56f * s, o.x + 0.74f * s, o.y + 0.72f * s)
                cubicTo(o.x + 0.64f * s, o.y + 0.9f * s, o.x + 0.36f * s, o.y + 0.9f * s, o.x + 0.26f * s, o.y + 0.72f * s)
                cubicTo(o.x + 0.18f * s, o.y + 0.58f * s, o.x + 0.28f * s, o.y + 0.44f * s, o.x + 0.38f * s, o.y + 0.36f * s)
                cubicTo(o.x + 0.38f * s, o.y + 0.5f * s, o.x + 0.44f * s, o.y + 0.56f * s, o.x + 0.48f * s, o.y + 0.56f * s)
                cubicTo(o.x + 0.54f * s, o.y + 0.4f * s, o.x + 0.46f * s, o.y + 0.24f * s, o.x + 0.5f * s, o.y + 0.06f * s)
                close()
            }
            drawPath(p, c, style = Fill)
        }
        IconKind.ROUTE -> {
            poly(0.24f, 0.76f, 0.5f, 0.5f, 0.76f, 0.24f)
            circle(0.24f, 0.76f, 0.09f, true); circle(0.5f, 0.5f, 0.09f, true); circle(0.76f, 0.24f, 0.09f, true)
        }
        IconKind.BOOK -> {
            poly(0.5f, 0.3f, 0.12f, 0.22f, 0.12f, 0.76f, 0.5f, 0.84f, 0.88f, 0.76f, 0.88f, 0.22f, close = true)
            seg(0.5f, 0.3f, 0.5f, 0.84f)
        }
        IconKind.FILM -> { circle(0.5f, 0.5f, 0.38f); poly(0.4f, 0.32f, 0.68f, 0.5f, 0.4f, 0.68f, fill = true) }
        IconKind.INFO -> { circle(0.5f, 0.5f, 0.38f); seg(0.5f, 0.46f, 0.5f, 0.7f); circle(0.5f, 0.32f, 0.045f, true) }
        IconKind.BACK -> { seg(0.22f, 0.5f, 0.8f, 0.5f); poly(0.45f, 0.25f, 0.2f, 0.5f, 0.45f, 0.75f) }
        IconKind.PAUSE -> { seg(0.36f, 0.24f, 0.36f, 0.76f, w * 1.6f); seg(0.64f, 0.24f, 0.64f, 0.76f, w * 1.6f) }
        IconKind.SNOW -> {
            val sw = Stroke(s * 0.07f, cap = StrokeCap.Round)
            for (k in 0 until 3) {
                val a = Math.PI * k / 3
                val dx = (Math.cos(a) * 0.45f).toFloat(); val dy = (Math.sin(a) * 0.45f).toFloat()
                drawLine(c, pt(0.5f - dx, 0.5f - dy), pt(0.5f + dx, 0.5f + dy), sw.width, StrokeCap.Round)
                for (sign in listOf(-1f, 1f)) {
                    val bx = 0.5f + sign * dx * 0.62f; val by = 0.5f + sign * dy * 0.62f
                    val px = -dy; val py = dx
                    drawLine(c, pt(bx, by), pt(bx - sign * dx * 0.3f + px * 0.45f, by - sign * dy * 0.3f + py * 0.45f), sw.width * 0.8f, StrokeCap.Round)
                    drawLine(c, pt(bx, by), pt(bx - sign * dx * 0.3f - px * 0.45f, by - sign * dy * 0.3f - py * 0.45f), sw.width * 0.8f, StrokeCap.Round)
                }
            }
        }
        IconKind.BAT -> poly(0.5f, 0.38f, 0.38f, 0.24f, 0.08f, 0.3f, 0.2f, 0.5f, 0.3f, 0.44f, 0.4f, 0.64f, 0.5f, 0.5f, 0.6f, 0.64f, 0.7f, 0.44f, 0.8f, 0.5f, 0.92f, 0.3f, 0.62f, 0.24f, fill = true)
        IconKind.CLOVER -> {
            circle(0.5f, 0.3f, 0.17f, true); circle(0.31f, 0.52f, 0.17f, true); circle(0.69f, 0.52f, 0.17f, true)
            seg(0.5f, 0.55f, 0.6f, 0.9f, w * 1.1f)
        }
        IconKind.LEAF -> {
            val p = Path().apply {
                moveTo(o.x + 0.16f * s, o.y + 0.84f * s)
                quadraticTo(o.x + 0.1f * s, o.y + 0.16f * s, o.x + 0.86f * s, o.y + 0.14f * s)
                quadraticTo(o.x + 0.9f * s, o.y + 0.8f * s, o.x + 0.16f * s, o.y + 0.84f * s); close()
            }
            drawPath(p, c, style = Fill)
        }
        IconKind.SPARK -> {
            val p = Path().apply {
                moveTo(o.x + 0.5f * s, o.y + 0.04f * s)
                quadraticTo(o.x + 0.5f * s, o.y + 0.5f * s, o.x + 0.96f * s, o.y + 0.5f * s)
                quadraticTo(o.x + 0.5f * s, o.y + 0.5f * s, o.x + 0.5f * s, o.y + 0.96f * s)
                quadraticTo(o.x + 0.5f * s, o.y + 0.5f * s, o.x + 0.04f * s, o.y + 0.5f * s)
                quadraticTo(o.x + 0.5f * s, o.y + 0.5f * s, o.x + 0.5f * s, o.y + 0.04f * s); close()
            }
            drawPath(p, c, style = Fill)
        }
    }
}

/** A small preview of a theme: the two square colours with a white and a black piece disc. */
@Composable
fun ThemeSwatch(theme: BoardTheme, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val h = this.size.width / 2f
        drawRect(theme.light, Offset(0f, 0f), Size(h, h)); drawRect(theme.dark, Offset(h, 0f), Size(h, h))
        drawRect(theme.dark, Offset(0f, h), Size(h, h)); drawRect(theme.light, Offset(h, h), Size(h, h))
        drawCircle(theme.whiteFill, h * 0.34f, Offset(h * 0.5f, h * 0.5f))
        drawCircle(theme.whiteLine, h * 0.34f, Offset(h * 0.5f, h * 0.5f), style = Stroke(h * 0.08f))
        drawCircle(theme.blackFill, h * 0.34f, Offset(h * 1.5f, h * 1.5f))
    }
}

/** Difficulty shown as filled stars (1 to 5). */
@Composable
fun Stars(count: Int, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size * 5, size)) {
        val s = this.size.height
        for (i in 0 until 5) drawChessIcon(IconKind.STAR, tint, Offset(i * s, 0f), s, alpha = if (i < count) 1f else 0.2f)
    }
}
