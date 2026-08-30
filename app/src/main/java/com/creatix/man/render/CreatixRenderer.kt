package com.creatix.man.render

import android.graphics.Canvas
import android.graphics.RectF
import com.creatix.man.engine.ActiveEffect
import com.creatix.man.engine.ActorState

interface CreatixRenderer {
    fun draw(
        canvas: Canvas,
        bounds: RectF,
        actor: ActorState,
        effects: List<ActiveEffect>,
        density: Float,
    )
}
