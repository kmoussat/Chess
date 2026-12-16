package puech.moussat.netchess.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

/** Cheap deterministic pseudo-random number in 0..1 from two ints, so textures never flicker. */
internal fun hash01(a: Int, b: Int): Float {
    var h = a * 374761393 + b * 668265263
    h = (h xor (h ushr 13)) * 1274126177
    h = h xor (h ushr 16)
    return (h and 0xFFFF) / 65535f
}

/** Draws the surface texture of one square (wood grain, marble veins, circuit traces, ...). */
internal fun DrawScope.drawSquareTexture(theme: BoardTheme, sq: Int, o: Offset, cell: Float, light: Boolean) {
    if (theme.texture == Texture.NONE) return
    clipRect(o.x, o.y, o.x + cell, o.y + cell) {
        when (theme.texture) {
            Texture.WOOD -> {
                for (k in 0 until 7) {
                    val y = o.y + cell * (k + hash01(sq, k)) / 7f
                    val wave = (hash01(sq, k + 20) - 0.5f) * cell * 0.10f
                    val c = if (k % 2 == 0) Color.Black else Color.White
                    drawLine(
                        c.copy(alpha = 0.035f + 0.06f * hash01(sq, k + 40)),
                        Offset(o.x, y), Offset(o.x + cell, y + wave),
                        strokeWidth = cell * (0.012f + 0.02f * hash01(sq, k + 60)),
                    )
                }
                if (hash01(sq, 99) > 0.88f) {
                    val c = Offset(o.x + cell * hash01(sq, 100), o.y + cell * hash01(sq, 101))
                    drawCircle(Color.Black.copy(alpha = 0.07f), cell * 0.11f, c, style = Stroke(cell * 0.015f))
                    drawCircle(Color.Black.copy(alpha = 0.06f), cell * 0.05f, c, style = Stroke(cell * 0.012f))
                }
            }
            Texture.MARBLE -> {
                val vein = if (light) Color(0xFF55606B) else Color.White
                for (v in 0 until 2) {
                    val path = Path().apply {
                        moveTo(o.x, o.y + cell * hash01(sq, v * 7 + 1))
                        cubicTo(
                            o.x + cell * 0.3f, o.y + cell * hash01(sq, v * 7 + 2),
                            o.x + cell * 0.7f, o.y + cell * hash01(sq, v * 7 + 3),
                            o.x + cell, o.y + cell * hash01(sq, v * 7 + 4),
                        )
                    }
                    drawPath(path, vein.copy(alpha = 0.16f), style = Stroke(cell * 0.014f))
                }
                val c = Offset(o.x + cell * hash01(sq, 11), o.y + cell * hash01(sq, 12))
                drawCircle(
                    Brush.radialGradient(listOf(vein.copy(alpha = 0.07f), Color.Transparent), c, cell * 0.6f),
                    cell * 0.6f, c,
                )
            }
            Texture.NOISE -> {
                for (k in 0 until 16) {
                    val c = Offset(o.x + cell * hash01(sq, k), o.y + cell * hash01(sq, k + 50))
                    drawCircle((if (k % 2 == 0) Color.White else Color.Black).copy(alpha = 0.07f), cell * (0.008f + 0.014f * hash01(sq, k + 90)), c)
                }
            }
            Texture.CIRCUIT -> {
                val trace = theme.accent.copy(alpha = if (light) 0.16f else 0.30f)
                for (k in 0 until 2) {
                    val x0 = o.x + cell * (0.1f + 0.8f * hash01(sq, k * 5 + 1))
                    val y0 = o.y + cell * (0.1f + 0.8f * hash01(sq, k * 5 + 2))
                    val x1 = o.x + cell * (0.1f + 0.8f * hash01(sq, k * 5 + 3))
                    val y1 = o.y + cell * (0.1f + 0.8f * hash01(sq, k * 5 + 4))
                    val w = cell * 0.012f
                    drawLine(trace, Offset(x0, y0), Offset(x1, y0), w)
                    drawLine(trace, Offset(x1, y0), Offset(x1, y1), w)
                    drawCircle(trace, cell * 0.025f, Offset(x1, y1))
                    drawCircle(trace, cell * 0.018f, Offset(x0, y0), style = Stroke(w))
                }
            }
            Texture.PAPER -> {
                for (k in 0 until 10) {
                    val x = o.x + cell * hash01(sq, k)
                    val y = o.y + cell * hash01(sq, k + 30)
                    val len = cell * 0.08f * (0.5f + hash01(sq, k + 70))
                    val dx = if (k % 2 == 0) len else -len
                    drawLine(Color(0xFF5B4326).copy(alpha = 0.07f), Offset(x, y), Offset(x + dx, y + len * 0.4f), cell * 0.008f)
                }
                drawRect(Color(0xFF5B4326).copy(alpha = 0.05f), o, Size(cell, cell), style = Stroke(cell * 0.03f))
            }
            Texture.NONE -> {}
        }
    }
}
