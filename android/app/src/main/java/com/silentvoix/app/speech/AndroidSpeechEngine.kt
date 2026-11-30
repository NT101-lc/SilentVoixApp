package com.silentvoix.app.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

private val Vietnamese: Locale = Locale.forLanguageTag("vi-VN")

/**
 * [SpeechEngine] backed by the device's [TextToSpeech] service, speaking Vietnamese.
 * [onInitialized] runs on the main thread once the service is bound and the voice checked;
 * [onUtteranceFinished] runs on the main thread when an utterance ends, fails or is stopped.
 */
class AndroidSpeechEngine(
    context: Context,
    onInitialized: (SpeechStatus) -> Unit,
    private val onUtteranceFinished: (utteranceId: String) -> Unit,
) : SpeechEngine {

    private val main = Handler(Looper.getMainLooper())
    private lateinit var tts: TextToSpeech

    init {
        tts = TextToSpeech(context.applicationContext) { initStatus ->
            onInitialized(
                when {
                    initStatus != TextToSpeech.SUCCESS ->
                        SpeechStatus.Unavailable(SpeechUnavailableReason.NO_ENGINE)
                    tts.setLanguage(Vietnamese) < TextToSpeech.LANG_AVAILABLE ->
                        SpeechStatus.Unavailable(SpeechUnavailableReason.LANGUAGE_MISSING)
                    else -> SpeechStatus.Ready
                },
            )
        }
        // Progress arrives on a binder thread; the controller is main-thread only.
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) = finished(utteranceId)

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = finished(utteranceId)

            override fun onError(utteranceId: String?, errorCode: Int) = finished(utteranceId)

            override fun onStop(utteranceId: String?, interrupted: Boolean) = finished(utteranceId)
        })
    }

    private fun finished(utteranceId: String?) {
        if (utteranceId != null) main.post { onUtteranceFinished(utteranceId) }
    }

    override fun setRate(rate: Float) {
        tts.setSpeechRate(rate)
    }

    override fun speak(text: String, utteranceId: String): Boolean =
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId) == TextToSpeech.SUCCESS

    override fun stop() {
        tts.stop()
    }

    override fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
