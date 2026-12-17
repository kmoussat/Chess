package puech.moussat.netchess.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.annotation.StringRes
import puech.moussat.netchess.AppSettings
import puech.moussat.netchess.R
import puech.moussat.netchess.Str

enum class Texture { NONE, WOOD, MARBLE, NOISE, CIRCUIT, PAPER }

enum class Decor { NONE, SNOW, BATS, CLOVERS, SPARKLES, LEAVES, BUBBLES, STARS, DATA, SPRINKLES }

/**
 * A complete look: board squares, both piece colours, and the screen colours around the board.
 * [bg] == null means "follow the system light/dark colours".
 */
data class BoardTheme(
    val id: String,
    @StringRes private val nameRes: Int,
    val light: Color,
    val dark: Color,
    val whiteFill: Color,
    val whiteLine: Color,
    val blackFill: Color,
    val blackLine: Color? = null,
    val bg: Color? = null,
    val accent: Color = Color(0xFF3F7F9F),
    val lastMove: Color = Color(0x66F2D544),
    val selected: Color = Color(0xCC4DB6AC),
) {
    val name: String get() = Str.t(nameRes)
    val forcesDark: Boolean get() = bg != null && bg.luminance() < 0.4f
    val texture: Texture get() = Themes.textures[id] ?: Texture.NONE
    val decor: Decor get() = Themes.decors[id] ?: Decor.NONE

    /** Colour of the wooden/metal frame around the board. */
    val frame: Color get() = lerp(dark, Color.Black, if (dark.luminance() < 0.1f) 0.0f else 0.45f).let {
        if (dark.luminance() < 0.1f) lerp(dark, accent, 0.35f) else it
    }
    val glow: Boolean get() = id == "hightech" || id == "midnight"
}

private fun c(hex: Long) = Color(0xFF000000 or hex)

object Themes {
    val classical = BoardTheme(
        "classical", R.string.theme_classical, c(0xF0D9B5), c(0xB7794A),
        c(0xFFF8E7), c(0x1B1B1B), c(0x2A2523),
    )

    val presets: List<BoardTheme> = listOf(
        classical,
        BoardTheme(
            "oldtimes", R.string.theme_oldtimes, c(0xE9D8B0), c(0x9A7B52),
            c(0xF5E9CB), c(0x3A2A1A), c(0x3A2A1A), c(0xBFA574), c(0xF1E6C8), c(0x8A5A2B),
            Color(0x66B58B2F), Color(0xCC8A5A2B),
        ),
        BoardTheme(
            "minimal", R.string.theme_minimal, c(0xF3F3F3), c(0xCDD2D8),
            c(0xFFFFFF), c(0x222222), c(0x2B2B2B), null, c(0xFAFAFA), c(0x455A64),
            Color(0x55455A64), Color(0xAA455A64),
        ),
        BoardTheme(
            "hightech", R.string.theme_hightech, c(0x1F2D3F), c(0x0E1722),
            c(0x00E5FF), c(0x003C47), c(0xFF2D95), c(0x4A0026), c(0x070B12), c(0x00B8D4),
            Color(0x5500E5FF), Color(0xCC7C4DFF),
        ),
        BoardTheme(
            "xmas", R.string.theme_xmas, c(0xFFF6F0), c(0xC0392B),
            c(0xFFFBE6), c(0x1B5E20), c(0x1B5E20), c(0xD4AF37), c(0xF3FAF0), c(0xB71C1C),
            Color(0x66FFD54F), Color(0xCC2E7D32),
        ),
        BoardTheme(
            "halloween", R.string.theme_halloween, c(0xFFB347), c(0x2D1B3D),
            c(0xF8F4E3), c(0x2D1B3D), c(0x8E24AA), c(0xFFB347), c(0x140A1E), c(0xFF8F00),
            Color(0x66FF8F00), Color(0xCC00E676),
        ),
        BoardTheme(
            "paddys", R.string.theme_paddys, c(0xF4F9EE), c(0x2E9E4F),
            c(0xFFFFFF), c(0x0B5D1E), c(0xFF8200), c(0x5A3000), c(0xEAF6E4), c(0x1B7F3B),
            Color(0x66FFC107), Color(0xCCFF8200),
        ),
        BoardTheme(
            "summer", R.string.theme_summer, c(0xFFF1BF), c(0x3FB8C9),
            c(0xFFFFFF), c(0x0B5563), c(0xFF6F3C), c(0x5A1E0B), c(0xFFF8DC), c(0x00838F),
            Color(0x66FF9800), Color(0xCCFF5722),
        ),
        BoardTheme(
            "forest", R.string.theme_forest, c(0xD9E4C8), c(0x6B8F5E),
            c(0xF7F7E8), c(0x24351E), c(0x24351E), c(0x9DB58C), c(0xEEF3E3), c(0x4C7A3A),
        ),
        BoardTheme(
            "candy", R.string.theme_candy, c(0xFFE4EC), c(0xF48FB1),
            c(0xFFFFFF), c(0x880E4F), c(0x6A1B9A), c(0xE1BEE7), c(0xFFF0F5), c(0xD81B60),
        ),
        BoardTheme(
            "midnight", R.string.theme_midnight, c(0x5C6B80), c(0x2E3A4B),
            c(0xE8EEF7), c(0x1B2430), c(0x0F141B), c(0x7D8CA3), c(0x0C1118), c(0x5C9DFF),
            Color(0x55FFD54F), Color(0xCC5C9DFF),
        ),
        BoardTheme(
            "ocean", R.string.theme_ocean, c(0xDFF3F7), c(0x4A90B8),
            c(0xFFFFFF), c(0x0D3B66), c(0x0D3B66), c(0x7FB7D9), c(0xE6F6FA), c(0x1565C0),
        ),
    )

    val textures = mapOf(
        "classical" to Texture.WOOD, "oldtimes" to Texture.PAPER, "minimal" to Texture.NOISE,
        "hightech" to Texture.CIRCUIT, "xmas" to Texture.NOISE, "halloween" to Texture.MARBLE,
        "paddys" to Texture.NOISE, "summer" to Texture.NOISE, "forest" to Texture.WOOD,
        "candy" to Texture.NOISE, "midnight" to Texture.MARBLE, "ocean" to Texture.MARBLE,
    )

    val decors = mapOf(
        "xmas" to Decor.SNOW, "halloween" to Decor.BATS, "paddys" to Decor.CLOVERS, "summer" to Decor.SPARKLES,
        "forest" to Decor.LEAVES, "ocean" to Decor.BUBBLES, "midnight" to Decor.STARS, "hightech" to Decor.DATA,
        "candy" to Decor.SPRINKLES,
    )

    fun byId(id: String): BoardTheme? = presets.firstOrNull { it.id == id }

    fun custom(s: AppSettings): BoardTheme {
        val white = Color(s.customWhite)
        val black = Color(s.customBlack)
        return BoardTheme(
            "custom", R.string.theme_custom, Color(s.customLight), Color(s.customDark),
            white, if (white.luminance() > 0.5f) lerp(black, Color.Black, 0.5f) else Color.White,
            black, if (black.luminance() < 0.3f) lerp(black, Color.White, 0.3f) else null,
        )
    }

    fun resolve(s: AppSettings): BoardTheme =
        (if (s.themeId == "custom") custom(s) else byId(s.themeId) ?: classical)
            .forVision(runCatching { ColorVision.valueOf(s.colorVision) }.getOrDefault(ColorVision.OFF))
}
