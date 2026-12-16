package puech.moussat.netchess.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

private class Particle(val x: Float, val phase: Float, val speed: Int, val size: Int, val spin: Float, val color: Int)

/** Gentle themed animation behind the board: snowflakes, bats, clovers, bubbles, stars, data rain, sprinkles... */
@Composable
fun DecorLayer(theme: BoardTheme, enabled: Boolean, animate: Boolean, modifier: Modifier = Modifier) {
    val kind = theme.decor
    if (!enabled || kind == Decor.NONE) return
    val icon = when (kind) {
        Decor.SNOW -> IconKind.SNOW
        Decor.BATS -> IconKind.BAT
        Decor.CLOVERS -> IconKind.CLOVER
        Decor.LEAVES -> IconKind.LEAF
        Decor.STARS, Decor.SPARKLES -> IconKind.SPARK
        else -> null
    }
    val sizes = intArrayOf(12, 18, 26)
    val tint = when (kind) {
        Decor.SNOW -> if (theme.bg != null && !theme.forcesDark) Color(0xFF8FB8E0) else Color.White
        Decor.BATS -> Color(0xFFB388FF)
        Decor.CLOVERS -> Color(0xFF2E9E4F)
        Decor.LEAVES -> Color(0xFF5E8F4E)
        Decor.STARS -> Color(0xFFFFE082)
        Decor.SPARKLES -> Color(0xFFFFB300)
        else -> Color.Unspecified
    }
    val particles = remember(theme.id) {
        val r = java.util.Random(theme.id.hashCode().toLong())
        List(if (kind == Decor.DATA) 16 else 20) {
            Particle(r.nextFloat(), r.nextFloat(), 1 + r.nextInt(3), r.nextInt(3), (r.nextFloat() - 0.5f) * 2f, r.nextInt())
        }
    }
    val transition = rememberInfiniteTransition(label = "decor")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(36000, easing = LinearEasing), RepeatMode.Restart), label = "t")

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val time = if (animate) t else 0.37f
        val twoPi = (2 * Math.PI).toFloat()
        for ((i, p) in particles.withIndex()) {
            val sizePx = sizes[p.size] * density
            when (kind) {
                Decor.SNOW, Decor.LEAVES, Decor.CLOVERS -> {
                    val y = ((p.phase + time * p.speed * (if (kind == Decor.SNOW) 2 else 1)) % 1f) * (h + sizePx) - sizePx
                    val x = p.x * w + kotlin.math.sin(twoPi * (time * 3 + p.phase)) * 22f * density
                    rotate(if (kind == Decor.SNOW) 360f * time * p.spin else 30f * kotlin.math.sin(twoPi * (time * 2 + p.phase)), Offset(x + sizePx / 2, y + sizePx / 2)) {
                        drawChessIcon(icon!!, tint, Offset(x, y), sizePx, alpha = if (kind == Decor.SNOW) 0.6f else 0.4f)
                    }
                }
                Decor.BATS -> {
                    val x = ((p.phase + time * p.speed) % 1f) * (w + 120f * density) - 60f * density
                    val y = (0.08f + 0.5f * p.x) * h + kotlin.math.sin(twoPi * (time * 5 + p.phase)) * 26f * density
                    drawChessIcon(icon!!, tint, Offset(x, y), sizePx * 1.4f, alpha = 0.45f)
                }
                Decor.STARS, Decor.SPARKLES -> {
                    val a = 0.15f + 0.5f * (0.5f + 0.5f * kotlin.math.sin(twoPi * (time * 6 * p.speed + p.phase)))
                    val y = if (kind == Decor.SPARKLES) ((p.phase + (1f - time * p.speed) + 1f) % 1f) * h else p.phase * h
                    drawChessIcon(icon!!, tint, Offset(p.x * w, y), sizePx, alpha = a)
                }
                Decor.BUBBLES -> {
                    val y = (1f - ((p.phase + time * p.speed) % 1f)) * (h + 40f) 
                    val x = p.x * w + kotlin.math.sin(twoPi * (time * 4 + p.phase)) * 14f * density
                    drawCircle(Color.White.copy(alpha = 0.35f), sizePx * 0.4f, Offset(x, y), style = Stroke(1.6f * density))
                    drawCircle(Color.White.copy(alpha = 0.25f), sizePx * 0.08f, Offset(x - sizePx * 0.14f, y - sizePx * 0.14f))
                }
                Decor.DATA -> {
                    val len = (40f + 60f * p.phase) * density
                    val y = ((p.phase + time * p.speed * 3) % 1f) * (h + len) - len
                    val x = (i + 0.5f) / particles.size * w
                    drawLine(theme.accent.copy(alpha = 0.22f), Offset(x, y), Offset(x, y + len), strokeWidth = 2f * density)
                    drawCircle(theme.accent.copy(alpha = 0.55f), 2.4f * density, Offset(x, y + len))
                }
                Decor.SPRINKLES -> {
                    val y = ((p.phase + time * p.speed) % 1f) * (h + 30f) - 15f
                    val x = p.x * w + kotlin.math.sin(twoPi * (time * 2 + p.phase)) * 16f * density
                    val colors = intArrayOf(0xFFF06292.toInt(), 0xFF4DD0E1.toInt(), 0xFFFFD54F.toInt(), 0xFFBA68C8.toInt(), 0xFF81C784.toInt())
                    val c = Color(colors[(p.color and 0x7fffffff) % colors.size]).copy(alpha = 0.55f)
                    rotate(p.spin * 180f * time * 6, Offset(x, y)) {
                        drawRoundRect(c, Offset(x - 2.5f * density, y - 8f * density), Size(5f * density, 16f * density), CornerRadius(3f * density))
                    }
                }
                Decor.NONE -> {}
            }
        }
    }
}
