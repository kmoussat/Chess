package puech.moussat.netchess.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

object BoardColors {
    val light = Color(0xFFF0D9B5)
    val dark = Color(0xFFB7794A)
    val selected = Color(0xCC4DB6AC)
    val lastMove = Color(0x66F2D544)
    val hint = Color(0x55000000)
    val check = Color(0xFFE53935)
    val whiteFill = Color(0xFFFFF8E7)
    val whiteLine = Color(0xFF1B1B1B)
    val blackFill = Color(0xFF2A2523)
}

@Composable
fun ChessTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
