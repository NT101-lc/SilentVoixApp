package com.silentvoix.app.ui.speak

import com.silentvoix.app.speech.ListenError
import com.silentvoix.app.speech.ListenStatus
import com.silentvoix.app.speech.RecognitionEngine
import com.silentvoix.app.speech.RecognitionEvent
import com.silentvoix.app.ui.fakes.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ListenViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    /** Records calls; the test plays the recogniser's events through [emit]. */
    private class FakeEngine(override val isAvailable: Boolean = true) : RecognitionEngine {
        var starts = 0
        var stops = 0
        var cancels = 0
        var destroys = 0
        private var listener: ((RecognitionEvent) -> Unit)? = null

        override fun start(onEvent: (RecognitionEvent) -> Unit) {
            starts++
            listener = onEvent
        }

        override fun stop() { stops++ }

        override fun cancel() {
            cancels++
            listener = null
        }

        override fun destroy() { destroys++ }

        fun emit(event: RecognitionEvent) = listener?.invoke(event)
    }

    private val engine = FakeEngine()
    private val viewModel = ListenViewModel(engine)

    @Test
    fun `listening carries on from one sentence to the next`() {
        viewModel.start(hasPermission = true)
        engine.emit(RecognitionEvent.Partial("Xin"))
        engine.emit(RecognitionEvent.Final("Xin chào"))

        assertEquals(listOf("Xin chào"), viewModel.session.value.lines)
        assertEquals(2, engine.starts)
    }

    @Test
    fun `the microphone waits for permission`() {
        viewModel.start(hasPermission = false)
        assertEquals(ListenStatus.AwaitingPermission, viewModel.session.value.status)
        assertEquals(0, engine.starts)

        viewModel.onPermissionResult(granted = true)

        assertEquals(1, engine.starts)
    }

    @Test
    fun `stopping lets the last sentence arrive without listening again`() {
        viewModel.start(hasPermission = true)
        viewModel.stop()
        engine.emit(RecognitionEvent.Final("Cảm ơn"))

        assertEquals(1, engine.stops)
        assertEquals(1, engine.starts)
        assertEquals(listOf("Cảm ơn"), viewModel.session.value.lines)
    }

    @Test
    fun `leaving the screen cancels listening`() {
        viewModel.start(hasPermission = true)
        engine.emit(RecognitionEvent.Partial("Tôi"))

        viewModel.cancel()

        assertEquals(1, engine.cancels)
        assertFalse(viewModel.session.value.isListening)
        assertEquals("", viewModel.session.value.partial)
    }

    @Test
    fun `a failure stops listening and rebuilds the recogniser next time`() {
        viewModel.start(hasPermission = true)
        engine.emit(RecognitionEvent.Failed(ListenError.BUSY))

        assertEquals(ListenStatus.Unavailable(ListenError.BUSY), viewModel.session.value.status)
        assertEquals(1, engine.destroys)
        assertEquals(1, engine.starts)
    }

    @Test
    fun `a device without recognition never starts the engine`() {
        val viewModel = ListenViewModel(FakeEngine(isAvailable = false))

        viewModel.start(hasPermission = true)

        assertTrue(viewModel.session.value.status is ListenStatus.Unavailable)
    }
}
