package com.silentvoix.app.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenSessionTest {

    private val listening = ListenSession().onStartRequested(hasPermission = true, available = true)

    @Test
    fun `starting without a recognition service says so`() {
        val session = ListenSession().onStartRequested(hasPermission = true, available = false)

        assertEquals(ListenStatus.Unavailable(ListenError.NO_SERVICE), session.status)
    }

    @Test
    fun `starting without the microphone waits for permission`() {
        val session = ListenSession().onStartRequested(hasPermission = false, available = true)

        assertEquals(ListenStatus.AwaitingPermission, session.status)
        assertTrue(session.onPermissionResult(granted = true).isListening)
        assertEquals(ListenStatus.PermissionDenied, session.onPermissionResult(granted = false).status)
    }

    @Test
    fun `partial words are replaced by the final sentence`() {
        val session = listening
            .onEvent(RecognitionEvent.Partial("Xin"))
            .onEvent(RecognitionEvent.Partial("Xin chào bạn"))

        assertEquals("Xin chào bạn", session.partial)

        val finished = session.onEvent(RecognitionEvent.Final("Xin chào bạn"))
        assertEquals(listOf("Xin chào bạn"), finished.lines)
        assertEquals("", finished.partial)
    }

    @Test
    fun `the engine is restarted after every utterance while listening`() {
        val event = RecognitionEvent.Final("Chào")
        assertTrue(ListenSession.needsEngineAfter(event, listening.onEvent(event)))
        assertTrue(ListenSession.needsEngineAfter(RecognitionEvent.NoSpeech, listening.onEvent(RecognitionEvent.NoSpeech)))
        assertFalse(ListenSession.needsEngineAfter(RecognitionEvent.Partial("Ch"), listening.onEvent(RecognitionEvent.Partial("Ch"))))
    }

    @Test
    fun `stopping keeps the sentence still on its way but does not restart`() {
        val stopped = listening.onEvent(RecognitionEvent.Partial("Tôi cần")).onStopRequested()
        val event = RecognitionEvent.Final("Tôi cần giúp đỡ")
        val after = stopped.onEvent(event)

        assertEquals(listOf("Tôi cần giúp đỡ"), after.lines)
        assertFalse(ListenSession.needsEngineAfter(event, after))
    }

    @Test
    fun `a long silence stops listening by itself`() {
        var session = listening
        repeat(ListenSession.MAX_SILENT_RESTARTS - 1) { session = session.onEvent(RecognitionEvent.NoSpeech) }
        assertTrue(session.isListening)

        session = session.onEvent(RecognitionEvent.NoSpeech)

        assertEquals(ListenStatus.Idle(stoppedForSilence = true), session.status)
    }

    @Test
    fun `hearing something resets the silence count`() {
        var session = listening
        repeat(ListenSession.MAX_SILENT_RESTARTS - 1) { session = session.onEvent(RecognitionEvent.NoSpeech) }
        session = session.onEvent(RecognitionEvent.Final("Vâng"))
        repeat(ListenSession.MAX_SILENT_RESTARTS - 1) { session = session.onEvent(RecognitionEvent.NoSpeech) }

        assertTrue(session.isListening)
    }

    @Test
    fun `a failure stops listening with the reason`() {
        assertEquals(
            ListenStatus.Unavailable(ListenError.NETWORK),
            listening.onEvent(RecognitionEvent.Failed(ListenError.NETWORK)).status,
        )
        assertEquals(
            ListenStatus.PermissionDenied,
            listening.onEvent(RecognitionEvent.Failed(ListenError.PERMISSION)).status,
        )
    }

    @Test
    fun `only the newest lines are kept`() {
        var session = listening
        repeat(ListenSession.MAX_LINES + 5) { session = session.onEvent(RecognitionEvent.Final("Câu $it")) }

        assertEquals(ListenSession.MAX_LINES, session.lines.size)
        assertEquals("Câu ${ListenSession.MAX_LINES + 4}", session.lines.last())
    }

    @Test
    fun `clearing forgets what was heard but keeps listening`() {
        val cleared = listening.onEvent(RecognitionEvent.Final("Chào")).cleared()

        assertTrue(cleared.lines.isEmpty())
        assertTrue(cleared.isListening)
    }
}
