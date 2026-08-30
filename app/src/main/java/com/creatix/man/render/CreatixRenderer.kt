package com.creatix.man.render

import android.graphics.Canvas
import android.graphics.RectF
import com.creatix.man.engine.ActiveEffect
import com.creatix.man.engine.ActiveSceneEffect
import com.creatix.man.engine.ActorState

interface CreatixRenderer {
    fun drawScene(
        canvas: Canvas,
        bounds: RectF,
        effects: List<ActiveSceneEffect>,
        density: Float,
    )

    fun draw(
        canvas: Canvas,
        bounds: RectF,
        actor: ActorState,
        effects: List<ActiveEffect>,
        density: Float,
    )
}
