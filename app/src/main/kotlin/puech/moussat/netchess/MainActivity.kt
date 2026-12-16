package puech.moussat.netchess

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import puech.moussat.netchess.ui.ChessTheme
import puech.moussat.netchess.ui.GameScreen

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChessTheme {
                LifecycleEventEffect(Lifecycle.Event.ON_START) { vm.resumeClock() }
                LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pauseClock() }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    GameScreen(vm)
                }
            }
        }
    }
}
