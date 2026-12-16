package puech.moussat.netchess.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private fun schemeFor(t: BoardTheme): ColorScheme {
    val bg = t.bg!!
    val dark = t.forcesDark
    val on = if (dark) Color(0xFFEDEDED) else Color(0xFF1A1A1A)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = t.accent,
        onPrimary = if (dark) Color(0xFF101010) else Color.White,
        background = bg, onBackground = on,
        surface = bg, onSurface = on,
        surfaceVariant = lerp(bg, on, 0.12f), onSurfaceVariant = lerp(on, bg, 0.25f),
        primaryContainer = lerp(bg, t.accent, 0.38f), onPrimaryContainer = on,
        secondaryContainer = lerp(bg, t.accent, 0.25f), onSecondaryContainer = on,
        surfaceContainer = lerp(bg, on, 0.05f), surfaceContainerHigh = lerp(bg, on, 0.09f),
        surfaceContainerHighest = lerp(bg, on, 0.13f), surfaceContainerLow = lerp(bg, on, 0.03f),
        outline = lerp(bg, on, 0.45f), outlineVariant = lerp(bg, on, 0.2f),
    )
}

@Composable
fun ChessTheme(boardTheme: BoardTheme, content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    val scheme = when {
        boardTheme.bg != null -> schemeFor(boardTheme)
        Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = scheme, typography = ChessTypography, content = content)
}
