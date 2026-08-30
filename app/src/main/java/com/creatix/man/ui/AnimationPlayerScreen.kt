package com.creatix.man.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.creatix.man.data.AnimationItem
import com.creatix.man.engine.CreatixManEngine
import com.creatix.man.engine.EngineEvent
import com.creatix.man.render.CreatixManView
import com.creatix.man.render.RetroSoundPlayer
import com.creatix.man.ui.theme.Cyan
import com.creatix.man.ui.theme.Muted
import com.creatix.man.ui.theme.PanelRaised
import kotlinx.coroutines.flow.collect

@Composable
fun AnimationPlayerScreen(
    animation: AnimationItem,
    soundEnabled: Boolean,
    onClose: () -> Unit,
) {
    val engine = remember(animation.sketch.id) { CreatixManEngine() }
    val soundPlayer = remember(animation.sketch.id) { RetroSoundPlayer() }
    val frame by engine.frames.collectAsStateWithLifecycle()
    val running by engine.isRunning.collectAsStateWithLifecycle()

    DisposableEffect(engine) {
        engine.play(animation.sketch)
        onDispose {
            engine.close()
            soundPlayer.release()
        }
    }
    LaunchedEffect(engine, soundEnabled) {
        engine.events.collect { event ->
            if (event is EngineEvent.Sound && soundEnabled) soundPlayer.play(event.cue)
        }
    }
    BackHandler {
        engine.stop()
        onClose()
    }

    RetroBackground(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { context -> CreatixManView(context) },
            update = { it.updateFrame(frame) },
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier.fillMaxSize().systemBarsPadding().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = PanelRaised.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.7f)),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        engine.stop()
                        onClose()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Fermer l'aperçu")
                    }
                    Column(Modifier.weight(1f)) {
                        Text(animation.sketch.name, style = MaterialTheme.typography.titleMedium, color = Color(animation.accentColorArgb))
                        Text("APERÇU DANS CREATIX'MAN", style = MaterialTheme.typography.labelLarge, color = Muted)
                    }
                    IconButton(onClick = { engine.stop() }) {
                        Icon(Icons.Default.Stop, "Arrêter")
                    }
                }
                val progress = if (frame.durationMs == 0L) 0f else frame.elapsedMs.toFloat() / frame.durationMs
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(animation.accentColorArgb),
                )
            }

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (!running) {
                    Button(onClick = { engine.play(animation.sketch) }) {
                        Icon(Icons.Default.Replay, null)
                        Text(" REJOUER")
                    }
                } else {
                    Text(
                        "Touchez ARRÊTER à tout moment",
                        color = Muted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
