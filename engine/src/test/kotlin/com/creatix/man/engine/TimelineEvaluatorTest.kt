package com.creatix.man.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineEvaluatorTest {
    private val evaluator = TimelineEvaluator()

    @Test
    fun `walker spawns moves and disappears`() {
        val sketch = DemoSketches.find("walker")!!

        val initial = evaluator.evaluate(sketch, 0L).actors.getValue("creatix")
        val moving = evaluator.evaluate(sketch, 1_200L).actors.getValue("creatix")
        val finished = evaluator.evaluate(sketch, sketch.durationMs).actors.getValue("creatix")

        assertTrue(initial.visible)
        assertEquals(Pose.WALK, moving.pose)
        assertTrue(moving.x > initial.x)
        assertFalse(finished.visible)
    }

    @Test
    fun `fall uses falling pose before getting up`() {
        val sketch = DemoSketches.find("fall")!!

        val falling = evaluator.evaluate(sketch, 700L).actors.getValue("creatix")
        val gettingUp = evaluator.evaluate(sketch, 2_000L).actors.getValue("creatix")

        assertEquals(Pose.FALL, falling.pose)
        assertEquals(Pose.GET_UP, gettingUp.pose)
    }

    @Test
    fun `versus evaluates both tracks concurrently`() {
        val sketch = DemoSketches.find("versus")!!
        val frame = evaluator.evaluate(sketch, 900L)

        assertEquals(2, frame.actors.size)
        assertTrue(frame.actors.values.all { it.visible })
        assertEquals(Direction.RIGHT, frame.actors.getValue("cyan").direction)
        assertEquals(Direction.LEFT, frame.actors.getValue("magenta").direction)
    }
}
