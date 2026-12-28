package io.github.davekingdoms.pixelcontrols.ui.config

import android.app.NotificationManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.davekingdoms.pixelcontrols.AppContainer
import io.github.davekingdoms.pixelcontrols.system.SystemIntents
import io.github.davekingdoms.pixelcontrols.system.SystemPalette
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors

/**
 * Temporary screen for the checks on the tablet during 1.D. The configuration
 * app designed in DESIGN.md §1.C.3b replaces it in 1.D.7, so its texts are not
 * in the string resources.
 */
@Composable
fun DevStatusScreen(container: AppContainer) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text("Pixel Controls · dev", style = MaterialTheme.typography.headlineMedium)
            ServiceSection(container)
            VolumeSection(container)
            DndSection(container)
            ScreenSection()
            PaletteSection()
        }
    }
}

@Composable
private fun ServiceSection(container: AppContainer) {
    val context = LocalContext.current
    val connected by container.serviceMonitor.connected.collectAsStateWithLifecycle()
    Section("Service") {
        Text(if (connected) "Connected" else "Not connected")
        Button(
            onClick = { SystemIntents.openAccessibility(context) },
        ) {
            Text("Accessibility settings")
        }
    }
}

@Composable
private fun VolumeSection(container: AppContainer) {
    val audio by container.audioRepository.state.collectAsStateWithLifecycle()
    Section("Volume (active: ${audio.activeStream})") {
        audio.streams.forEach { (stream, state) ->
            Text("$stream ${state.volume} (${state.min}–${state.max})")
        }
    }
}

@Composable
private fun DndSection(container: AppContainer) {
    val context = LocalContext.current
    val audio by container.audioRepository.state.collectAsStateWithLifecycle()
    val manager = context.getSystemService(NotificationManager::class.java)
    Section("Ringer and Do Not Disturb") {
        Text("ringer ${audio.ringerMode}, playing ${audio.isPlaying}")
        // Read at every recomposition: reopen the app to refresh them.
        Text("access granted: ${manager.isNotificationPolicyAccessGranted}")
        Text("filter ${manager.currentInterruptionFilter} (1 = Do Not Disturb off)")
        Button(onClick = { SystemIntents.openDndAccess(context) }) {
            Text("Do Not Disturb access")
        }
    }
}

@Composable
private fun ScreenSection() {
    val density = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    val (width, height) = with(density) { size.width.toDp() to size.height.toDp() }
    Section("Window") {
        Text("${size.width} × ${size.height} px")
        Text("${width.value.toInt()} × ${height.value.toInt()} dp, density ${density.density}")
    }
}

@Composable
private fun PaletteSection() {
    val colors = MaterialTheme.colorScheme
    Section("Colors") {
        SystemPalette.read(LocalContext.current).forEach { (name, hex) -> Text("$name $hex") }
        Swatch("container", LocalVolumeColors.current.container)
        Swatch("primary", colors.primary)
        Swatch("surfaceContainerHighest", colors.surfaceContainerHighest)
    }
}

@Composable
private fun Swatch(name: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.size(40.dp).background(color, RoundedCornerShape(12.dp))) {}
        Text(name)
    }
}

@Composable
internal fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        content()
    }
}
