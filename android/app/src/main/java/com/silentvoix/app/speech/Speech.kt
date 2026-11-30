package com.silentvoix.app.speech

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Compose-facing speech: observable [status] and [isSpeaking] plus the [SpeechController] calls.
 * Main thread only.
 */
@Stable
class Speech internal constructor(
    context: Context,
    private val onDeferredOutcome: (SpeakOutcome) -> Unit,
) {
    var status: SpeechStatus by mutableStateOf(SpeechStatus.Initializing)
        private set

    /** True while a phrase is being read aloud. */
    var isSpeaking: Boolean by mutableStateOf(false)
        private set

    private val controller: SpeechController = SpeechController(
        AndroidSpeechEngine(
            context,
            onInitialized = { result ->
                val outcome = controller.onEngineInitialized(result)
                status = controller.status
                isSpeaking = controller.isSpeaking
                outcome?.let(onDeferredOutcome)
            },
            onUtteranceFinished = { id ->
                controller.onUtteranceFinished(id)
                isSpeaking = controller.isSpeaking
            },
        ),
    )

    fun speak(text: String): SpeakOutcome = controller.speak(text).also { isSpeaking = controller.isSpeaking }

    fun stop() {
        controller.stop()
        isSpeaking = controller.isSpeaking
    }

    fun setRate(rate: Float) = controller.setRate(rate)

    internal fun release() {
        controller.release()
        isSpeaking = false
    }
}

/**
 * App-scoped speech, released when it leaves the composition. [onDeferredOutcome] reports the
 * result of text that was queued while the engine was still starting.
 */
@Composable
fun rememberSpeech(onDeferredOutcome: (SpeakOutcome) -> Unit): Speech {
    val context = LocalContext.current.applicationContext
    val currentOnDeferredOutcome by rememberUpdatedState(onDeferredOutcome)
    val speech = remember { Speech(context) { currentOnDeferredOutcome(it) } }
    DisposableEffect(speech) {
        onDispose { speech.release() }
    }
    return speech
}
