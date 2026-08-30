package com.creatix.man.engine

enum class Direction {
    LEFT,
    RIGHT,
}

enum class Pose {
    IDLE,
    WALK,
    RUN,
    LOOK_AROUND,
    FALL,
    GET_UP,
    WAVE,
    CLIMB,
    USE_OBJECT,
    JUMP,
    HANG,
    PUSH,
    PANIC,
    DANCE,
    POINT,
    CROUCH,
    SLIDE,
    KICK,
}

enum class Easing {
    LINEAR,
    EASE_IN,
    EASE_OUT,
    EASE_IN_OUT,
    BOUNCE,
}

enum class EffectType {
    PIXEL_BURST,
    RETRO_WINDOW,
    SCREEN_GLITCH,
    ROPE,
    IMPACT,
    ICON_GRID,
    SPEED_LINES,
    PORTAL,
    CONFETTI,
    LIGHTNING,
    SPOTLIGHT,
    LASER_GRID,
}

data class ActorState(
    val actorId: String,
    val x: Float = -0.15f,
    val y: Float = 0.78f,
    val direction: Direction = Direction.RIGHT,
    val pose: Pose = Pose.IDLE,
    val rotation: Float = 0f,
    val scale: Float = 1f,
    val alpha: Float = 1f,
    val visible: Boolean = false,
    val colorArgb: Int = 0xFF00E5FF.toInt(),
    val framePhase: Float = 0f,
)

data class ActiveEffect(
    val actorId: String,
    val type: EffectType,
    val progress: Float,
    val intensity: Float,
)

/**
 * An allow-listed visual set piece that can run independently of actor tracks.
 * It never represents Android UI state and never reads pixels or launcher data.
 */
data class SceneEffectCue(
    val type: EffectType,
    val startMs: Long,
    val durationMs: Long,
    val intensity: Float = 1f,
    val colorArgb: Int = 0xFF00E5FF.toInt(),
)

data class ActiveSceneEffect(
    val type: EffectType,
    val progress: Float,
    val intensity: Float,
    val colorArgb: Int,
)

data class EngineFrame(
    val sketchId: String,
    val elapsedMs: Long,
    val durationMs: Long,
    val actors: Map<String, ActorState>,
    val effects: List<ActiveEffect> = emptyList(),
    val sceneEffects: List<ActiveSceneEffect> = emptyList(),
) {
    companion object {
        val Empty = EngineFrame(
            sketchId = "",
            elapsedMs = 0L,
            durationMs = 0L,
            actors = emptyMap(),
        )
    }
}

sealed interface EngineEvent {
    data class Sound(val cue: String) : EngineEvent

    data class Completed(val sketchId: String) : EngineEvent

    data class Stopped(val sketchId: String) : EngineEvent
}

data class ActorTrack(
    val actorId: String,
    val actions: List<CreatixAction>,
)

data class SketchDefinition(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val version: Int,
    val minAppVersion: Int,
    val tracks: List<ActorTrack>,
    val sceneEffects: List<SceneEffectCue> = emptyList(),
) {
    private val actorDurationMs = tracks.maxOfOrNull { track ->
        track.actions.sumOf(CreatixAction::durationMs)
    } ?: 0L

    private val sceneDurationMs = sceneEffects.maxOfOrNull { effect ->
        effect.startMs + effect.durationMs
    } ?: 0L

    val durationMs: Long = maxOf(actorDurationMs, sceneDurationMs)
}
