package com.creatix.man.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.withSave
import com.creatix.man.engine.ActiveEffect
import com.creatix.man.engine.ActorState
import com.creatix.man.engine.Direction
import com.creatix.man.engine.EffectType
import com.creatix.man.engine.Pose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class ProceduralStickmanRenderer : CreatixRenderer {
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.SQUARE
        strokeJoin = Paint.Join.MITER
    }
    private val fillPaint = Paint().apply { style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.MONOSPACE
    }

    override fun draw(
        canvas: Canvas,
        bounds: RectF,
        actor: ActorState,
        effects: List<ActiveEffect>,
        density: Float,
    ) {
        if (!actor.visible || actor.alpha <= 0f) return
        val x = bounds.left + actor.x * bounds.width()
        val groundY = bounds.top + actor.y * bounds.height()
        val size = (88f * density * actor.scale).coerceAtMost(bounds.height() * 0.22f)
        val alpha = (actor.alpha * 255).toInt().coerceIn(0, 255)

        effects.forEach { drawEffect(canvas, bounds, actor, it, density, alpha) }

        val poseRotation = when (actor.pose) {
            Pose.FALL -> 76f
            Pose.GET_UP -> 24f
            else -> 0f
        }
        canvas.withSave {
            rotate(actor.rotation + poseRotation, x, groundY - size * 0.42f)
            drawBody(this, actor, x, groundY, size, density, alpha)
        }
    }

    private fun drawBody(
        canvas: Canvas,
        actor: ActorState,
        x: Float,
        groundY: Float,
        size: Float,
        density: Float,
        alpha: Int,
    ) {
        val direction = if (actor.direction == Direction.RIGHT) 1f else -1f
        val cycle = sin(actor.framePhase * 2f * PI).toFloat()
        val color = actor.colorArgb
        val headY = groundY - size * 0.78f
        val headRadius = size * 0.115f
        val neckY = groundY - size * 0.63f
        val shoulderY = groundY - size * 0.57f
        val hipY = groundY - size * 0.31f
        val limb = size * 0.29f

        linePaint.color = color
        linePaint.alpha = alpha
        linePaint.strokeWidth = (4f * density * actor.scale).coerceAtLeast(3f)
        fillPaint.color = color
        fillPaint.alpha = alpha

        val armSwing = when (actor.pose) {
            Pose.WALK -> cycle * limb * 0.65f
            Pose.RUN -> cycle * limb
            Pose.CLIMB -> cycle * limb * 0.75f
            else -> 0f
        }
        val legSwing = when (actor.pose) {
            Pose.WALK -> cycle * limb * 0.55f
            Pose.RUN -> cycle * limb * 0.9f
            Pose.CLIMB -> cycle * limb * 0.55f
            else -> 0f
        }

        // Pixel-like head: square silhouette plus two expressive face pixels.
        canvas.drawRect(
            x - headRadius,
            headY - headRadius,
            x + headRadius,
            headY + headRadius,
            fillPaint,
        )
        fillPaint.color = Color.rgb(7, 10, 18)
        fillPaint.alpha = alpha
        val eye = (2.3f * density).coerceAtLeast(2f)
        val lookOffset = when (actor.pose) {
            Pose.LOOK_AROUND -> direction * headRadius * 0.28f
            else -> direction * headRadius * 0.1f
        }
        canvas.drawRect(x - headRadius * 0.45f + lookOffset, headY - eye, x - headRadius * 0.12f + lookOffset, headY + eye, fillPaint)
        canvas.drawRect(x + headRadius * 0.12f + lookOffset, headY - eye, x + headRadius * 0.45f + lookOffset, headY + eye, fillPaint)

        linePaint.color = color
        canvas.drawLine(x, neckY, x, hipY, linePaint)

        val leftHand: Pair<Float, Float>
        val rightHand: Pair<Float, Float>
        when (actor.pose) {
            Pose.WAVE -> {
                leftHand = x - direction * limb * 0.75f to shoulderY + limb * 0.55f
                rightHand = x + direction * limb * 0.55f to shoulderY - limb * 0.8f
            }
            Pose.USE_OBJECT -> {
                leftHand = x - limb * 0.55f to shoulderY + limb * 0.35f
                rightHand = x + limb * 0.55f to shoulderY + limb * 0.35f
            }
            Pose.FALL -> {
                leftHand = x - limb * 0.8f to shoulderY - limb * 0.45f
                rightHand = x + limb * 0.8f to shoulderY - limb * 0.45f
            }
            Pose.CLIMB -> {
                leftHand = x - limb * 0.45f to shoulderY - armSwing
                rightHand = x + limb * 0.45f to shoulderY + armSwing
            }
            else -> {
                leftHand = x - limb * 0.65f to shoulderY + armSwing
                rightHand = x + limb * 0.65f to shoulderY - armSwing
            }
        }
        canvas.drawLine(x, shoulderY, leftHand.first, leftHand.second, linePaint)
        canvas.drawLine(x, shoulderY, rightHand.first, rightHand.second, linePaint)

        val crouch = if (actor.pose == Pose.GET_UP) size * 0.15f else 0f
        canvas.drawLine(x, hipY + crouch, x - limb * 0.55f + legSwing, groundY, linePaint)
        canvas.drawLine(x, hipY + crouch, x + limb * 0.55f - legSwing, groundY, linePaint)

        fillPaint.color = Color.rgb(7, 10, 18)
        fillPaint.alpha = alpha
        textPaint.color = fillPaint.color
        textPaint.alpha = alpha
        textPaint.textSize = size * 0.17f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.isFakeBoldText = true
        canvas.drawText("C", x, groundY - size * 0.42f, textPaint)
    }

    private fun drawEffect(
        canvas: Canvas,
        bounds: RectF,
        actor: ActorState,
        effect: ActiveEffect,
        density: Float,
        alpha: Int,
    ) {
        val x = bounds.left + actor.x * bounds.width()
        val y = bounds.top + actor.y * bounds.height() - 50f * density
        when (effect.type) {
            EffectType.PIXEL_BURST -> drawPixelBurst(canvas, x, y, effect, density, actor.colorArgb, alpha)
            EffectType.RETRO_WINDOW -> drawRetroWindows(canvas, bounds, effect, density, alpha)
            EffectType.SCREEN_GLITCH -> drawGlitch(canvas, bounds, effect, density, actor.colorArgb, alpha)
            EffectType.ROPE -> {
                linePaint.color = Color.LTGRAY
                linePaint.alpha = alpha
                linePaint.strokeWidth = 2f * density
                canvas.drawLine(x, bounds.top, x, bounds.bottom, linePaint)
            }
            EffectType.IMPACT -> drawImpact(canvas, x, y + 48f * density, effect, density, actor.colorArgb, alpha)
        }
    }

    private fun drawPixelBurst(
        canvas: Canvas,
        x: Float,
        y: Float,
        effect: ActiveEffect,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        fillPaint.color = color
        fillPaint.alpha = alpha
        val radius = (24f + effect.progress * 120f) * density * effect.intensity
        repeat(22) { index ->
            val angle = index * 2f * PI.toFloat() / 22f + effect.progress * 3f
            val distance = radius * (0.35f + (index % 5) * 0.13f)
            val px = x + cos(angle) * distance
            val py = y + sin(angle) * distance
            val pixel = (3f + index % 3 * 2f) * density
            canvas.drawRect(px, py, px + pixel, py + pixel, fillPaint)
        }
    }

    private fun drawRetroWindows(
        canvas: Canvas,
        bounds: RectF,
        effect: ActiveEffect,
        density: Float,
        alpha: Int,
    ) {
        val count = (1 + effect.progress * 5).toInt().coerceIn(1, 5)
        repeat(count) { index ->
            val width = (190f + index * 8f) * density
            val height = 84f * density
            val left = bounds.left + (18f + index * 31f) * density
            val top = bounds.top + (76f + index * 66f) * density
            fillPaint.color = Color.rgb(214, 214, 214)
            fillPaint.alpha = (alpha * 0.96f).toInt()
            canvas.drawRect(left, top, (left + width).coerceAtMost(bounds.right - 8f), top + height, fillPaint)
            fillPaint.color = Color.rgb(0, 0, 128)
            canvas.drawRect(left + 3f, top + 3f, (left + width - 3f).coerceAtMost(bounds.right - 11f), top + 24f * density, fillPaint)
            textPaint.color = Color.WHITE
            textPaint.alpha = alpha
            textPaint.textSize = 11f * density
            textPaint.textAlign = Paint.Align.LEFT
            textPaint.isFakeBoldText = true
            canvas.drawText("CREATIX'MAN.exe", left + 8f * density, top + 18f * density, textPaint)
            textPaint.color = Color.rgb(16, 16, 16)
            textPaint.textSize = 10f * density
            textPaint.isFakeBoldText = false
            canvas.drawText("Pas de panique : c'est pour rire 👾", left + 8f * density, top + 49f * density, textPaint)
            fillPaint.color = Color.rgb(192, 192, 192)
            canvas.drawRect(left + width - 55f * density, top + 57f * density, left + width - 8f * density, top + 76f * density, fillPaint)
            textPaint.color = Color.BLACK
            canvas.drawText("OK", left + width - 42f * density, top + 71f * density, textPaint)
        }
    }

    private fun drawGlitch(
        canvas: Canvas,
        bounds: RectF,
        effect: ActiveEffect,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        fillPaint.color = color
        fillPaint.alpha = (alpha * 0.28f * effect.intensity).toInt().coerceIn(0, 255)
        repeat(10) { index ->
            val top = bounds.top + ((index * 97 + effect.progress * 400f) % bounds.height())
            val offset = ((index % 3) - 1) * 28f * density
            canvas.drawRect(bounds.left + offset, top, bounds.right + offset, top + (2 + index % 4) * density, fillPaint)
        }
    }

    private fun drawImpact(
        canvas: Canvas,
        x: Float,
        y: Float,
        effect: ActiveEffect,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        linePaint.color = color
        linePaint.alpha = (alpha * (1f - effect.progress)).toInt().coerceIn(0, 255)
        linePaint.strokeWidth = 3f * density
        val radius = (12f + effect.progress * 70f) * density
        val path = Path()
        repeat(16) { index ->
            val angle = index * PI.toFloat() / 8f
            val px = x + cos(angle) * radius
            val py = y + sin(angle) * radius * 0.35f
            if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        canvas.drawPath(path, linePaint)
    }
}
