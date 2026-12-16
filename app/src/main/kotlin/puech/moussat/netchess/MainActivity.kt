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
import puech.moussat.netchess.ui.GameScreen

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
                    GameScreen(vm)
                }
            }
        }
    }
}
