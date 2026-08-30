package com.creatix.man.render

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import androidx.core.graphics.withSave
import com.creatix.man.engine.ActiveEffect
import com.creatix.man.engine.ActiveSceneEffect
import com.creatix.man.engine.ActorState
import com.creatix.man.engine.Direction
import com.creatix.man.engine.EffectType
import com.creatix.man.engine.Pose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class ProceduralStickmanRenderer : CreatixRenderer {
    private val iconAnchors = arrayOf(
        0.14f to 0.76f,
        0.35f to 0.65f,
        0.62f to 0.55f,
        0.84f to 0.44f,
        0.66f to 0.33f,
        0.40f to 0.24f,
        0.16f to 0.15f,
    )
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.SQUARE
        strokeJoin = Paint.Join.MITER
    }
    private val fillPaint = Paint().apply { style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.MONOSPACE
    }

    override fun drawScene(
        canvas: Canvas,
        bounds: RectF,
        effects: List<ActiveSceneEffect>,
        density: Float,
    ) {
        effects.forEach { effect -> drawSceneEffect(canvas, bounds, effect, density) }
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
            Pose.SLIDE -> if (actor.direction == Direction.RIGHT) -24f else 24f
            else -> 0f
        }
        val bodyBob = when (actor.pose) {
            Pose.DANCE -> sin(actor.framePhase * 4f * PI).toFloat() * size * 0.045f
            Pose.PANIC -> sin(actor.framePhase * 8f * PI).toFloat() * size * 0.025f
            else -> 0f
        }
        canvas.withSave {
            rotate(actor.rotation + poseRotation, x, groundY - size * 0.42f)
            drawBody(this, actor, x, groundY + bodyBob, size, density, alpha)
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
            Pose.PANIC -> cycle * limb * 0.9f
            Pose.DANCE -> cycle * limb
            else -> 0f
        }
        val legSwing = when (actor.pose) {
            Pose.WALK -> cycle * limb * 0.55f
            Pose.RUN -> cycle * limb * 0.9f
            Pose.CLIMB -> cycle * limb * 0.55f
            Pose.DANCE -> cycle * limb * 0.8f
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
        if (actor.pose == Pose.PANIC || actor.pose == Pose.FALL) {
            linePaint.color = fillPaint.color
            linePaint.strokeWidth = (1.8f * density).coerceAtLeast(2f)
            canvas.drawCircle(x, headY + headRadius * 0.48f, headRadius * 0.18f, linePaint)
        }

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
            Pose.JUMP -> {
                leftHand = x - limb * 0.72f to shoulderY - limb * 0.58f
                rightHand = x + limb * 0.72f to shoulderY - limb * 0.58f
            }
            Pose.HANG -> {
                leftHand = x - limb * 0.34f to shoulderY - limb
                rightHand = x + limb * 0.34f to shoulderY - limb
            }
            Pose.PUSH -> {
                leftHand = x + direction * limb * 0.92f to shoulderY - limb * 0.12f
                rightHand = x + direction * limb * 0.92f to shoulderY + limb * 0.28f
            }
            Pose.PANIC -> {
                leftHand = x - limb * 0.75f to shoulderY - limb * (0.65f + cycle * 0.15f)
                rightHand = x + limb * 0.75f to shoulderY - limb * (0.65f - cycle * 0.15f)
            }
            Pose.DANCE -> {
                leftHand = x - limb * 0.82f to shoulderY + armSwing * 0.55f
                rightHand = x + limb * 0.82f to shoulderY - armSwing * 0.55f
            }
            Pose.POINT -> {
                leftHand = x - direction * limb * 0.55f to shoulderY + limb * 0.45f
                rightHand = x + direction * limb * 1.05f to shoulderY - limb * 0.12f
            }
            Pose.CROUCH -> {
                leftHand = x - limb * 0.55f to hipY + limb * 0.2f
                rightHand = x + limb * 0.55f to hipY + limb * 0.2f
            }
            Pose.SLIDE -> {
                leftHand = x - direction * limb * 0.85f to shoulderY + limb * 0.12f
                rightHand = x - direction * limb * 0.48f to shoulderY - limb * 0.35f
            }
            Pose.KICK -> {
                leftHand = x - direction * limb * 0.65f to shoulderY - limb * 0.42f
                rightHand = x + direction * limb * 0.62f to shoulderY + limb * 0.35f
            }
            else -> {
                leftHand = x - limb * 0.65f to shoulderY + armSwing
                rightHand = x + limb * 0.65f to shoulderY - armSwing
            }
        }
        canvas.drawLine(x, shoulderY, leftHand.first, leftHand.second, linePaint)
        canvas.drawLine(x, shoulderY, rightHand.first, rightHand.second, linePaint)

        val crouch = if (actor.pose == Pose.GET_UP || actor.pose == Pose.CROUCH) size * 0.15f else 0f
        when (actor.pose) {
            Pose.HANG -> {
                canvas.drawLine(x, hipY, x - limb * 0.62f, groundY - limb * 0.18f, linePaint)
                canvas.drawLine(x, hipY, x + limb * 0.62f, groundY - limb * 0.18f, linePaint)
            }
            Pose.JUMP -> {
                canvas.drawLine(x, hipY, x - limb * 0.72f, groundY - limb * 0.08f, linePaint)
                canvas.drawLine(x, hipY, x + limb * 0.72f, groundY - limb * 0.08f, linePaint)
            }
            Pose.SLIDE -> {
                canvas.drawLine(x, hipY, x + direction * limb * 1.1f, groundY, linePaint)
                canvas.drawLine(x, hipY, x - direction * limb * 0.45f, groundY - limb * 0.35f, linePaint)
            }
            Pose.KICK -> {
                canvas.drawLine(x, hipY, x + direction * limb * 1.2f, groundY - limb * 0.32f, linePaint)
                canvas.drawLine(x, hipY, x - direction * limb * 0.48f, groundY, linePaint)
            }
            else -> {
                canvas.drawLine(x, hipY + crouch, x - limb * 0.55f + legSwing, groundY, linePaint)
                canvas.drawLine(x, hipY + crouch, x + limb * 0.55f - legSwing, groundY, linePaint)
            }
        }

        if (actor.pose == Pose.USE_OBJECT) {
            fillPaint.color = Color.rgb(214, 214, 214)
            fillPaint.alpha = alpha
            val objectSize = size * 0.13f
            canvas.drawRect(x - objectSize, shoulderY + limb * 0.23f, x + objectSize, shoulderY + limb * 0.23f + objectSize, fillPaint)
            fillPaint.color = actor.colorArgb
            canvas.drawRect(x - objectSize * 0.65f, shoulderY + limb * 0.29f, x + objectSize * 0.65f, shoulderY + limb * 0.34f, fillPaint)
        }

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
            EffectType.ROPE -> drawRope(canvas, bounds, x, effect.progress, density, alpha)
            EffectType.IMPACT -> drawImpact(canvas, x, y + 48f * density, effect, density, actor.colorArgb, alpha)
            EffectType.ICON_GRID -> drawIconGrid(canvas, bounds, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
            EffectType.SPEED_LINES -> drawSpeedLines(canvas, bounds, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
            EffectType.PORTAL -> drawPortal(canvas, x, y, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
            EffectType.CONFETTI -> drawConfetti(canvas, bounds, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
            EffectType.LIGHTNING -> drawLightning(canvas, bounds, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
            EffectType.SPOTLIGHT -> drawSpotlight(canvas, bounds, effect.progress, effect.intensity, actor.colorArgb, alpha)
            EffectType.LASER_GRID -> drawLaserGrid(canvas, bounds, effect.progress, effect.intensity, density, actor.colorArgb, alpha)
        }
    }

    private fun drawSceneEffect(
        canvas: Canvas,
        bounds: RectF,
        scene: ActiveSceneEffect,
        density: Float,
    ) {
        val alpha = (205f * scene.intensity.coerceAtMost(1.2f)).toInt().coerceIn(25, 245)
        val proxy = ActiveEffect(
            actorId = "scene",
            type = scene.type,
            progress = scene.progress,
            intensity = scene.intensity,
        )
        when (scene.type) {
            EffectType.PIXEL_BURST -> drawPixelBurst(canvas, bounds.centerX(), bounds.centerY(), proxy, density, scene.colorArgb, alpha)
            EffectType.RETRO_WINDOW -> drawRetroWindows(canvas, bounds, proxy, density, alpha)
            EffectType.SCREEN_GLITCH -> drawGlitch(canvas, bounds, proxy, density, scene.colorArgb, alpha)
            EffectType.ROPE -> drawRope(canvas, bounds, bounds.centerX(), scene.progress, density, alpha)
            EffectType.IMPACT -> drawImpact(canvas, bounds.centerX(), bounds.bottom * 0.82f, proxy, density, scene.colorArgb, alpha)
            EffectType.ICON_GRID -> drawIconGrid(canvas, bounds, scene.progress, scene.intensity, density, scene.colorArgb, alpha)
            EffectType.SPEED_LINES -> drawSpeedLines(canvas, bounds, scene.progress, scene.intensity, density, scene.colorArgb, alpha)
            EffectType.PORTAL -> drawPortal(canvas, bounds.centerX(), bounds.centerY(), scene.progress, scene.intensity, density, scene.colorArgb, alpha)
            EffectType.CONFETTI -> drawConfetti(canvas, bounds, scene.progress, scene.intensity, density, scene.colorArgb, alpha)
            EffectType.LIGHTNING -> drawLightning(canvas, bounds, scene.progress, scene.intensity, density, scene.colorArgb, alpha)
            EffectType.SPOTLIGHT -> drawSpotlight(canvas, bounds, scene.progress, scene.intensity, scene.colorArgb, alpha)
            EffectType.LASER_GRID -> drawLaserGrid(canvas, bounds, scene.progress, scene.intensity, density, scene.colorArgb, alpha)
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

    private fun drawIconGrid(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        val tile = (44f * density).coerceAtMost(bounds.width() * 0.14f)
        val activeIndex = ((progress * iconAnchors.size * 2f).toInt()).mod(iconAnchors.size)
        iconAnchors.forEachIndexed { index, anchor ->
            val centerX = bounds.left + anchor.first * bounds.width()
            val top = bounds.top + anchor.second * bounds.height() + 5f * density
            val pulse = (0.55f + 0.45f * sin(progress * 18f + index)).coerceIn(0.15f, 1f)
            val highlighted = index == activeIndex
            val localAlpha = (alpha * if (highlighted) 0.62f else 0.28f * pulse).toInt().coerceIn(20, 220)

            fillPaint.color = Color.rgb(7, 10, 18)
            fillPaint.alpha = (localAlpha * 0.72f).toInt()
            canvas.drawRect(centerX - tile * 0.48f, top, centerX + tile * 0.48f, top + tile, fillPaint)

            linePaint.color = color
            linePaint.alpha = localAlpha
            linePaint.strokeWidth = (if (highlighted) 3f else 1.5f) * density * intensity.coerceAtMost(1.5f)
            canvas.drawRect(centerX - tile * 0.48f, top, centerX + tile * 0.48f, top + tile, linePaint)

            fillPaint.color = color
            fillPaint.alpha = localAlpha
            val pixel = tile * 0.13f
            val glyphY = top + tile * 0.34f
            canvas.drawRect(centerX - pixel * 1.5f, glyphY, centerX - pixel * 0.5f, glyphY + pixel, fillPaint)
            canvas.drawRect(centerX + pixel * 0.5f, glyphY, centerX + pixel * 1.5f, glyphY + pixel, fillPaint)
            canvas.drawRect(centerX - pixel * 0.5f, glyphY + pixel, centerX + pixel * 0.5f, glyphY + pixel * 2f, fillPaint)

            textPaint.color = color
            textPaint.alpha = localAlpha
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = 7.5f * density
            textPaint.isFakeBoldText = true
            canvas.drawText("C${index + 1}", centerX, top + tile * 0.88f, textPaint)
        }
    }

    private fun drawSpeedLines(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        linePaint.color = color
        linePaint.alpha = (alpha * 0.38f).toInt().coerceIn(10, 150)
        linePaint.strokeWidth = 1.5f * density * intensity
        repeat(16) { index ->
            val y = bounds.top + ((index * 0.071f + progress * (0.7f + intensity * 0.2f)) % 1f) * bounds.height()
            val length = bounds.width() * (0.10f + (index % 5) * 0.045f)
            val right = bounds.right - ((index * 83f * density + progress * bounds.width()) % bounds.width())
            canvas.drawLine(right - length, y, right, y, linePaint)
        }
    }

    private fun drawPortal(
        canvas: Canvas,
        x: Float,
        y: Float,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        repeat(5) { index ->
            val phase = (progress * 3f + index * 0.17f) % 1f
            linePaint.color = color
            linePaint.alpha = (alpha * (1f - phase) * 0.8f).toInt().coerceIn(0, 220)
            linePaint.strokeWidth = (1.5f + (index % 2)) * density * intensity
            val radiusX = (16f + phase * 68f) * density * intensity
            val radiusY = radiusX * 0.48f
            canvas.drawOval(x - radiusX, y - radiusY, x + radiusX, y + radiusY, linePaint)
        }
    }

    private fun drawConfetti(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        repeat((30 * intensity).toInt().coerceIn(18, 54)) { index ->
            val x = bounds.left + ((index * 47 % 101) / 100f) * bounds.width()
            val fall = (progress * 1.7f + index * 0.079f) % 1f
            val y = bounds.top + fall * bounds.height()
            val pixel = (2.5f + index % 4) * density
            fillPaint.color = when (index % 3) {
                0 -> color
                1 -> Color.rgb(255, 60, 172)
                else -> Color.rgb(183, 255, 60)
            }
            fillPaint.alpha = (alpha * (0.45f + (index % 4) * 0.12f)).toInt().coerceIn(0, 230)
            canvas.drawRect(x, y, x + pixel, y + pixel * (1f + index % 2), fillPaint)
        }
    }

    private fun drawLightning(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        val flash = (0.35f + 0.65f * kotlin.math.abs(sin(progress * 28f))).coerceIn(0f, 1f)
        linePaint.color = color
        linePaint.alpha = (alpha * flash).toInt().coerceIn(0, 245)
        linePaint.strokeWidth = 2.2f * density * intensity
        repeat(3) { bolt ->
            val path = Path()
            repeat(12) { index ->
                val y = bounds.top + index / 11f * bounds.height()
                val baseX = bounds.left + bounds.width() * (0.28f + bolt * 0.22f)
                val jitter = sin(progress * 35f + index * 2.4f + bolt) * bounds.width() * 0.055f
                if (index == 0) path.moveTo(baseX + jitter, y) else path.lineTo(baseX + jitter, y)
            }
            canvas.drawPath(path, linePaint)
        }
    }

    private fun drawSpotlight(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        color: Int,
        alpha: Int,
    ) {
        val centerX = bounds.centerX() + sin(progress * 4f * PI).toFloat() * bounds.width() * 0.28f
        val path = Path().apply {
            moveTo(centerX - bounds.width() * 0.035f, bounds.top)
            lineTo(centerX - bounds.width() * 0.28f, bounds.bottom)
            lineTo(centerX + bounds.width() * 0.28f, bounds.bottom)
            lineTo(centerX + bounds.width() * 0.035f, bounds.top)
            close()
        }
        fillPaint.color = color
        fillPaint.alpha = (alpha * 0.075f * intensity).toInt().coerceIn(5, 42)
        canvas.drawPath(path, fillPaint)
    }

    private fun drawLaserGrid(
        canvas: Canvas,
        bounds: RectF,
        progress: Float,
        intensity: Float,
        density: Float,
        color: Int,
        alpha: Int,
    ) {
        val spacing = (52f * density).coerceAtLeast(bounds.width() / 8f)
        val offset = (progress * spacing * 4f) % spacing
        linePaint.color = color
        linePaint.alpha = (alpha * 0.22f * intensity).toInt().coerceIn(8, 90)
        linePaint.strokeWidth = density
        var x = bounds.left - spacing + offset
        while (x < bounds.right + spacing) {
            canvas.drawLine(x, bounds.top, x, bounds.bottom, linePaint)
            x += spacing
        }
        var y = bounds.top - spacing + offset
        while (y < bounds.bottom + spacing) {
            canvas.drawLine(bounds.left, y, bounds.right, y, linePaint)
            y += spacing
        }
    }

    private fun drawRope(
        canvas: Canvas,
        bounds: RectF,
        x: Float,
        progress: Float,
        density: Float,
        alpha: Int,
    ) {
        linePaint.color = Color.LTGRAY
        linePaint.alpha = alpha
        linePaint.strokeWidth = 2f * density
        val segment = 12f * density
        val count = (bounds.height() / segment).toInt().coerceAtLeast(1)
        repeat(count) { index ->
            val top = bounds.top + index * segment
            val sway = sin(progress * 8f * PI + index * 0.35f).toFloat() * 2f * density
            canvas.drawLine(x + sway, top, x - sway, (top + segment * 0.72f).coerceAtMost(bounds.bottom), linePaint)
        }
        fillPaint.color = Color.rgb(214, 214, 214)
        fillPaint.alpha = alpha
        canvas.drawRect(x - 5f * density, bounds.top, x + 5f * density, bounds.top + 8f * density, fillPaint)
    }
}
