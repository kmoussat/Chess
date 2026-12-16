package puech.moussat.netchess

import android.content.SharedPreferences

/** Look-and-feel and behaviour options, persisted separately from the game. */
data class AppSettings(
    val themeId: String = "classical",
    /** ARGB ints for the custom theme: light squares, dark squares, white pieces, black pieces. */
    val customLight: Int = 0xFFF0D9B5.toInt(),
    val customDark: Int = 0xFFB7794A.toInt(),
    val customWhite: Int = 0xFFFFF8E7.toInt(),
    val customBlack: Int = 0xFF2A2523.toInt(),
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val animations: Boolean = true,
    val showLegalMoves: Boolean = true,
    val showCoordinates: Boolean = true,
    val evalBar: Boolean = false,
    val highContrast: Boolean = false,
    val decorations: Boolean = true,
    val tilt3d: Boolean = false,
    val themedIcon: Boolean = false,
    /** Text size multiplier on top of the system font size (1.0, 1.3 or 1.6). */
    val textScale: Float = 1f,
    /** [puech.moussat.netchess.ui.ColorVision] name. */
    val colorVision: String = "OFF",
) {
    fun save(e: SharedPreferences.Editor) {
        e.putString("themeId", themeId)
            .putInt("cLight", customLight).putInt("cDark", customDark)
            .putInt("cWhite", customWhite).putInt("cBlack", customBlack)
            .putBoolean("sound", sound).putBoolean("haptics", haptics).putBoolean("animations", animations)
            .putBoolean("showLegal", showLegalMoves).putBoolean("showCoords", showCoordinates)
            .putBoolean("evalBar", evalBar).putBoolean("highContrast", highContrast)
            .putBoolean("decor", decorations).putBoolean("tilt3d", tilt3d).putBoolean("themedIcon", themedIcon)
            .putFloat("textScale", textScale).putString("colorVision", colorVision)
    }

    companion object {
        fun load(p: SharedPreferences): AppSettings {
            val d = AppSettings()
            return AppSettings(
                themeId = p.getString("themeId", d.themeId) ?: d.themeId,
                customLight = p.getInt("cLight", d.customLight), customDark = p.getInt("cDark", d.customDark),
                customWhite = p.getInt("cWhite", d.customWhite), customBlack = p.getInt("cBlack", d.customBlack),
                sound = p.getBoolean("sound", d.sound), haptics = p.getBoolean("haptics", d.haptics),
                animations = p.getBoolean("animations", d.animations),
                showLegalMoves = p.getBoolean("showLegal", d.showLegalMoves),
                showCoordinates = p.getBoolean("showCoords", d.showCoordinates),
                evalBar = p.getBoolean("evalBar", d.evalBar), highContrast = p.getBoolean("highContrast", d.highContrast),
                decorations = p.getBoolean("decor", d.decorations), tilt3d = p.getBoolean("tilt3d", d.tilt3d),
                themedIcon = p.getBoolean("themedIcon", d.themedIcon),
                textScale = p.getFloat("textScale", d.textScale), colorVision = p.getString("colorVision", d.colorVision) ?: d.colorVision,
            )
        }
    }
}
