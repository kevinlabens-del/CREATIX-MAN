package com.creatix.man.engine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreatixManEngineTest {
    @Test
    fun `stop cancels playback cleanly`() = runTest {
        val engine = CreatixManEngine(StandardTestDispatcher(testScheduler))
        engine.play(DemoSketches.find("walker")!!)

        assertTrue(engine.isRunning.value)
        engine.stop()
        advanceUntilIdle()

        assertFalse(engine.isRunning.value)
        engine.close()
    }
}
