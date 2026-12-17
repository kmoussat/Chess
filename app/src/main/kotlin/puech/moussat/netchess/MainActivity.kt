package puech.moussat.netchess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import puech.moussat.netchess.ui.ChessTheme
import puech.moussat.netchess.ui.Themes
import puech.moussat.netchess.ui.ChessApp

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    /** The in-app text size multiplies the system font size for every window, dialogs included. */
    override fun attachBaseContext(newBase: android.content.Context) {
        val scale = newBase.getSharedPreferences("chess", MODE_PRIVATE).getFloat("textScale", 1f)
        if (scale == 1f) {
            super.attachBaseContext(newBase)
        } else {
            val cfg = android.content.res.Configuration(newBase.resources.configuration)
            cfg.fontScale = cfg.fontScale * scale
            super.attachBaseContext(newBase.createConfigurationContext(cfg))
        }
    }

    private fun handleOpen(intent: android.content.Intent?) {
        when (intent?.getStringExtra("open")) {
            "widgetpng" -> if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
                // developer aid on debug builds: write what the widget draws at a few sizes to files/widget-*.png
                for ((name, w, h) in listOf(Triple("small", 330, 330), Triple("wide", 800, 360), Triple("tall", 400, 700))) {
                    val img = WidgetRenderer.render(this, w, h)
                    java.io.File(filesDir, "widget-$name.png").outputStream().use { img.bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                }
            }
            "daily" -> vm.openDailyPuzzle()
            "menu" -> vm.openMenu()
        }
        intent?.removeExtra("open")
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpen(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TrAndroid.install(this)
        enableEdgeToEdge()
        handleOpen(intent)
        setContent {
            val boardTheme = Themes.resolve(vm.look)
            val systemDark = isSystemInDarkTheme()
            val dark = if (boardTheme.bg != null) boardTheme.forcesDark else systemDark
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            ChessTheme(boardTheme) {
                LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.resumeClock() }
                LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pauseClock() }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ChessApp(vm)
                }
            }
        }
    }
}
