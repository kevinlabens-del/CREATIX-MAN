package com.creatix.man.engine

import kotlin.math.pow

class TimelineEvaluator {
    fun evaluate(sketch: SketchDefinition, requestedElapsedMs: Long): EngineFrame {
        val elapsedMs = requestedElapsedMs.coerceIn(0L, sketch.durationMs)
        val effects = mutableListOf<ActiveEffect>()
        val actors = sketch.tracks.associate { track ->
            track.actorId to evaluateTrack(track, elapsedMs, effects)
        }
        return EngineFrame(
            sketchId = sketch.id,
            elapsedMs = elapsedMs,
            durationMs = sketch.durationMs,
            actors = actors,
            effects = effects,
            sceneEffects = evaluateSceneEffects(sketch, elapsedMs),
        )
    }

    private fun evaluateSceneEffects(
        sketch: SketchDefinition,
        elapsedMs: Long,
    ): List<ActiveSceneEffect> = sketch.sceneEffects.mapNotNull { effect ->
        val endMs = effect.startMs + effect.durationMs
        if (elapsedMs < effect.startMs || elapsedMs >= endMs || effect.durationMs <= 0L) {
            return@mapNotNull null
        }
        ActiveSceneEffect(
            type = effect.type,
            progress = ((elapsedMs - effect.startMs).toFloat() / effect.durationMs.toFloat())
                .coerceIn(0f, 1f),
            intensity = effect.intensity,
            colorArgb = effect.colorArgb,
        )
    }

    private fun evaluateTrack(
        track: ActorTrack,
        elapsedMs: Long,
        effects: MutableList<ActiveEffect>,
    ): ActorState {
        var state = ActorState(actorId = track.actorId)
        var cursor = 0L

        track.actions.forEach { action ->
            val start = cursor
            val end = start + action.durationMs
            val completed = action.durationMs == 0L || elapsedMs >= end
            if (completed && elapsedMs >= start) {
                state = applyCompleted(state, action)
                cursor = end
                return@forEach
            }
            if (elapsedMs >= start) {
                val rawProgress = if (action.durationMs <= 0L) {
                    1f
                } else {
                    (elapsedMs - start).toFloat() / action.durationMs.toFloat()
                }.coerceIn(0f, 1f)
                state = applyActive(state, action, rawProgress, effects)
                return state.withPhase(elapsedMs)
            }
            return state.withPhase(elapsedMs)
        }

        return state.withPhase(elapsedMs)
    }

    private fun applyCompleted(state: ActorState, action: CreatixAction): ActorState = when (action) {
        is CreatixAction.Spawn -> state.copy(
            x = action.x,
            y = action.y,
            scale = action.scale,
            colorArgb = action.colorArgb,
            alpha = 1f,
            visible = true,
            pose = Pose.IDLE,
        )
        is CreatixAction.Delay -> state
        is CreatixAction.LookAround -> state.copy(pose = Pose.IDLE)
        is CreatixAction.Move -> state.copy(
            x = action.toX,
            y = action.toY,
            direction = resolvedDirection(state, action),
            pose = Pose.IDLE,
        )
        is CreatixAction.HoldPose -> state.copy(pose = Pose.IDLE)
        is CreatixAction.Transform -> state.copy(
            rotation = action.rotation ?: state.rotation,
            scale = action.scale ?: state.scale,
            alpha = action.alpha ?: state.alpha,
        )
        is CreatixAction.Effect -> state
        is CreatixAction.PlaySound -> state
        is CreatixAction.Despawn -> state.copy(
            x = action.toX ?: state.x,
            y = action.toY ?: state.y,
            alpha = 0f,
            visible = false,
            pose = Pose.IDLE,
        )
    }

    private fun applyActive(
        state: ActorState,
        action: CreatixAction,
        rawProgress: Float,
        effects: MutableList<ActiveEffect>,
    ): ActorState = when (action) {
        is CreatixAction.Spawn -> state.copy(
            x = action.x,
            y = action.y,
            scale = action.scale,
            colorArgb = action.colorArgb,
            alpha = rawProgress,
            visible = true,
        )
        is CreatixAction.Delay -> state
        is CreatixAction.LookAround -> state.copy(
            pose = Pose.LOOK_AROUND,
            direction = if ((rawProgress * 4).toInt() % 2 == 0) Direction.LEFT else Direction.RIGHT,
        )
        is CreatixAction.Move -> {
            val progress = eased(rawProgress, action.easing)
            state.copy(
                x = lerp(state.x, action.toX, progress),
                y = lerp(state.y, action.toY, progress),
                direction = resolvedDirection(state, action),
                pose = action.pose,
            )
        }
        is CreatixAction.HoldPose -> state.copy(pose = action.pose)
        is CreatixAction.Transform -> {
            val progress = eased(rawProgress, action.easing)
            state.copy(
                rotation = lerp(state.rotation, action.rotation ?: state.rotation, progress),
                scale = lerp(state.scale, action.scale ?: state.scale, progress),
                alpha = lerp(state.alpha, action.alpha ?: state.alpha, progress),
            )
        }
        is CreatixAction.Effect -> {
            effects += ActiveEffect(
                actorId = state.actorId,
                type = action.type,
                progress = rawProgress,
                intensity = action.intensity,
            )
            state
        }
        is CreatixAction.PlaySound -> state
        is CreatixAction.Despawn -> {
            val progress = eased(rawProgress, action.easing)
            state.copy(
                x = lerp(state.x, action.toX ?: state.x, progress),
                y = lerp(state.y, action.toY ?: state.y, progress),
                alpha = 1f - progress,
                visible = true,
            )
        }
    }

    private fun resolvedDirection(state: ActorState, action: CreatixAction.Move): Direction =
        action.direction ?: when {
            action.toX < state.x -> Direction.LEFT
            action.toX > state.x -> Direction.RIGHT
            else -> state.direction
        }

    private fun ActorState.withPhase(elapsedMs: Long): ActorState = copy(
        framePhase = (elapsedMs % 800L).toFloat() / 800f,
    )

    private fun lerp(start: Float, end: Float, progress: Float): Float =
        start + ((end - start) * progress)

    private fun eased(progress: Float, easing: Easing): Float = when (easing) {
        Easing.LINEAR -> progress
        Easing.EASE_IN -> progress.pow(2)
        Easing.EASE_OUT -> 1f - (1f - progress).pow(2)
        Easing.EASE_IN_OUT -> if (progress < 0.5f) {
            2f * progress * progress
        } else {
            1f - ((-2f * progress + 2f).pow(2) / 2f)
        }
        Easing.BOUNCE -> bounceOut(progress)
    }

    private fun bounceOut(value: Float): Float {
        val n1 = 7.5625f
        val d1 = 2.75f
        return when {
            value < 1f / d1 -> n1 * value * value
            value < 2f / d1 -> {
                val adjusted = value - 1.5f / d1
                n1 * adjusted * adjusted + 0.75f
            }
            value < 2.5f / d1 -> {
                val adjusted = value - 2.25f / d1
                n1 * adjusted * adjusted + 0.9375f
            }
            else -> {
                val adjusted = value - 2.625f / d1
                n1 * adjusted * adjusted + 0.984375f
            }
        }
    }
}
