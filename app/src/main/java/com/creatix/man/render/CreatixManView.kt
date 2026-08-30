package com.creatix.man.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.creatix.man.engine.EngineFrame

class CreatixManView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {
    private val renderer: CreatixRenderer = ProceduralStickmanRenderer()
    private val drawingBounds = RectF()
    private var frame: EngineFrame = EngineFrame.Empty

    init {
        setBackgroundColor(Color.TRANSPARENT)
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun updateFrame(nextFrame: EngineFrame) {
        frame = nextFrame
        postInvalidateOnAnimation()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawingBounds.set(0f, 0f, width.toFloat(), height.toFloat())
        renderer.drawScene(
            canvas = canvas,
            bounds = drawingBounds,
            effects = frame.sceneEffects,
            density = resources.displayMetrics.density,
        )
        frame.actors.values.forEach { actor ->
            renderer.draw(
                canvas = canvas,
                bounds = drawingBounds,
                actor = actor,
                effects = frame.effects.filter { it.actorId == actor.actorId },
                density = resources.displayMetrics.density,
            )
        }
    }
}
