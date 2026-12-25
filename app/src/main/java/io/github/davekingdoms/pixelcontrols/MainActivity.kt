package io.github.davekingdoms.pixelcontrols

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.davekingdoms.pixelcontrols.system.SystemPalette
import io.github.davekingdoms.pixelcontrols.ui.config.DevStatusScreen
import io.github.davekingdoms.pixelcontrols.ui.theme.PixelControlsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SystemPalette.log(this)
        setContent {
            PixelControlsTheme {
                DevStatusScreen()
            }
        }
    }
}
