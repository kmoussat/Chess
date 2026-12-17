package puech.moussat.netchess.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import chess.engine.Color as ChessColor
import puech.moussat.netchess.Category
import puech.moussat.netchess.R
import puech.moussat.netchess.Str

enum class ColorVision(@StringRes private val labelRes: Int, @StringRes private val noteRes: Int) {
    OFF(R.string.a11y_cv_standard, R.string.a11y_cv_standard_note),
    RED_GREEN(R.string.a11y_cv_red_green, R.string.a11y_cv_red_green_note),
    BLUE_YELLOW(R.string.a11y_cv_blue_yellow, R.string.a11y_cv_blue_yellow_note);

    val label: String get() = Str.t(labelRes)
    val note: String get() = Str.t(noteRes)
}

/** App-wide colour-vision palette. Reading these properties inside composables or draw code subscribes to changes. */
object A11y {
    var vision by mutableStateOf(ColorVision.OFF)

    val on: Boolean get() = vision != ColorVision.OFF

    /** Errors, check, low clock. */
    val danger: Color
        get() = when (vision) {
            ColorVision.RED_GREEN -> Color(0xFFD55E00)
            else -> Color(0xFFE53935)
        }

    val hintArrow: Color
        get() = when (vision) {
            ColorVision.RED_GREEN -> Color(0xDDCC79A7)
            ColorVision.BLUE_YELLOW -> Color(0xDD0072B2)
            ColorVision.OFF -> Color(0xCC1E88E5)
        }

    fun category(cat: Category): Color = if (!on) when (cat) {
        Category.MASTER -> Color(0xFF7E57C2); Category.STRONG -> Color(0xFFE53935); Category.CLUB -> Color(0xFFFB8C00)
        Category.CASUAL -> Color(0xFF1E88E5); Category.BEGINNER -> Color(0xFF43A047)
        Category.TWO_PLAYERS -> Color(0xFF00897B); Category.PUZZLES -> Color(0xFFFFB300)
    } else when (cat) { // Okabe-Ito colour-blind-safe set
        Category.MASTER -> Color(0xFFCC79A7); Category.STRONG -> Color(0xFFD55E00); Category.CLUB -> Color(0xFFE69F00)
        Category.CASUAL -> Color(0xFF0072B2); Category.BEGINNER -> Color(0xFF56B4E9)
        Category.TWO_PLAYERS -> Color(0xFF009E73); Category.PUZZLES -> Color(0xFFF0E442)
    }
}

/**
 * Adapts a theme for colour-vision deficiency: neutral high-contrast pieces (so colour alone never separates
 * the sides), enough luminance difference between square colours, and safe highlight colours.
 */
fun BoardTheme.forVision(mode: ColorVision): BoardTheme {
    if (mode == ColorVision.OFF) return this
    var t = copy(
        whiteFill = Color(0xFFFFFFFF), whiteLine = Color(0xFF111111),
        blackFill = Color(0xFF151515), blackLine = Color(0xFFC8C8C8),
        lastMove = if (mode == ColorVision.RED_GREEN) Color(0x88F0E442) else Color(0x88CC79A7),
        selected = if (mode == ColorVision.RED_GREEN) Color(0xDD0072B2) else Color(0xDDD55E00),
    )
    // the two square colours must differ clearly in brightness, whatever their hue
    val hi = if (light.luminance() >= dark.luminance()) light else dark
    val lo = if (hi == light) dark else light
    if (hi.luminance() - lo.luminance() < 0.22f) {
        val darker = lerp(lo, Color.Black, 0.5f)
        t = if (lo == dark) t.copy(dark = darker) else t.copy(light = darker)
    }
    return t
}

@Suppress("unused")
private val keepImport = ChessColor.WHITE
