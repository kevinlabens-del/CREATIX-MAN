package com.creatix.man.engine

sealed interface CreatixAction {
    val durationMs: Long

    data class Spawn(
        val x: Float,
        val y: Float,
        val scale: Float = 1f,
        val colorArgb: Int = 0xFF00E5FF.toInt(),
        override val durationMs: Long = 1L,
    ) : CreatixAction

    data class Delay(
        override val durationMs: Long,
    ) : CreatixAction

    data class LookAround(
        override val durationMs: Long,
    ) : CreatixAction

    data class Move(
        val toX: Float,
        val toY: Float,
        override val durationMs: Long,
        val pose: Pose,
        val direction: Direction? = null,
        val easing: Easing = Easing.LINEAR,
    ) : CreatixAction

    data class HoldPose(
        val pose: Pose,
        override val durationMs: Long,
    ) : CreatixAction

    data class Transform(
        val rotation: Float? = null,
        val scale: Float? = null,
        val alpha: Float? = null,
        override val durationMs: Long,
        val easing: Easing = Easing.EASE_IN_OUT,
    ) : CreatixAction

    data class Effect(
        val type: EffectType,
        override val durationMs: Long,
        val intensity: Float = 1f,
    ) : CreatixAction

    data class PlaySound(
        val cue: String,
        override val durationMs: Long = 0L,
    ) : CreatixAction

    data class Despawn(
        val toX: Float? = null,
        val toY: Float? = null,
        override val durationMs: Long = 400L,
        val easing: Easing = Easing.EASE_IN,
    ) : CreatixAction
}
