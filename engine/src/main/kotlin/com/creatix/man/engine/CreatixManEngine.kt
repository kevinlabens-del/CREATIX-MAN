package com.creatix.man.engine

import java.io.Closeable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CreatixManEngine(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    frameRate: Int = 60,
) : Closeable {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val evaluator = TimelineEvaluator()
    private val frameDelayMs = (1_000L / frameRate.coerceIn(15, 120)).coerceAtLeast(1L)
    private val _frames = MutableStateFlow(EngineFrame.Empty)
    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 16)
    private val _isRunning = MutableStateFlow(false)
    private var playbackJob: Job? = null
    private var generation = 0L

    val frames: StateFlow<EngineFrame> = _frames.asStateFlow()
    val events: SharedFlow<EngineEvent> = _events.asSharedFlow()
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun play(sketch: SketchDefinition) {
        playbackJob?.cancel()
        val runId = ++generation
        _isRunning.value = true
        _frames.value = evaluator.evaluate(sketch, 0L)

        playbackJob = scope.launch {
            val startedAt = System.nanoTime()
            val soundEvents = soundEvents(sketch)
            val emittedSounds = mutableSetOf<String>()
            try {
                while (isActive) {
                    val elapsedMs = ((System.nanoTime() - startedAt) / 1_000_000L)
                        .coerceAtMost(sketch.durationMs)
                    _frames.value = evaluator.evaluate(sketch, elapsedMs)

                    soundEvents
                        .filter { it.atMs <= elapsedMs && emittedSounds.add(it.key) }
                        .forEach { _events.tryEmit(EngineEvent.Sound(it.cue)) }

                    if (elapsedMs >= sketch.durationMs) {
                        _events.tryEmit(EngineEvent.Completed(sketch.id))
                        break
                    }
                    delay(frameDelayMs)
                }
            } finally {
                if (generation == runId) {
                    _isRunning.value = false
                }
            }
        }
    }

    fun stop() {
        val sketchId = _frames.value.sketchId
        val wasRunning = _isRunning.value
        generation++
        playbackJob?.cancel()
        playbackJob = null
        _isRunning.value = false
        if (wasRunning && sketchId.isNotEmpty()) {
            _events.tryEmit(EngineEvent.Stopped(sketchId))
        }
    }

    override fun close() {
        stop()
        scope.cancel()
    }

    private fun soundEvents(sketch: SketchDefinition): List<ScheduledSound> = buildList {
        sketch.tracks.forEach { track ->
            var cursor = 0L
            track.actions.forEachIndexed { index, action ->
                if (action is CreatixAction.PlaySound) {
                    add(
                        ScheduledSound(
                            key = "${track.actorId}:$index",
                            atMs = cursor,
                            cue = action.cue,
                        ),
                    )
                }
                cursor += action.durationMs
            }
        }
    }

    private data class ScheduledSound(
        val key: String,
        val atMs: Long,
        val cue: String,
    )
}
