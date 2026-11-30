package com.silentvoix.app.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

private const val VIETNAMESE = "vi-VN"

/**
 * [RecognitionEngine] backed by the device's [SpeechRecognizer] (Google's, on most phones),
 * asking for Vietnamese with partial results and on-device recognition where it is installed.
 * Audio goes to that service only; SilentVoix keeps neither the audio nor the text.
 */
class AndroidRecognitionEngine(context: Context) : RecognitionEngine {

    private val context = context.applicationContext
    private var recognizer: SpeechRecognizer? = null
    private var onEvent: ((RecognitionEvent) -> Unit)? = null

    override val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    override fun start(onEvent: (RecognitionEvent) -> Unit) {
        this.onEvent = onEvent
        val recognizer = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            it.setRecognitionListener(Listener())
            recognizer = it
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, VIETNAMESE)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, VIETNAMESE)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        recognizer.startListening(intent)
    }

    override fun stop() {
        recognizer?.stopListening()
    }

    override fun cancel() {
        onEvent = null
        recognizer?.cancel()
    }

    override fun destroy() {
        onEvent = null
        recognizer?.destroy()
        recognizer = null
    }

    private fun emit(event: RecognitionEvent) {
        onEvent?.invoke(event)
    }

    private inner class Listener : RecognitionListener {
        override fun onPartialResults(partialResults: Bundle?) {
            bestOf(partialResults)?.let { emit(RecognitionEvent.Partial(it)) }
        }

        override fun onResults(results: Bundle?) {
            emit(bestOf(results)?.let { RecognitionEvent.Final(it) } ?: RecognitionEvent.NoSpeech)
        }

        override fun onError(error: Int) {
            emit(eventFor(error))
        }

        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private companion object {
        /** Codes added after minSdk 24; the values are fixed by the platform. */
        const val ERROR_LANGUAGE_NOT_SUPPORTED = 12
        const val ERROR_LANGUAGE_UNAVAILABLE = 13
        const val ERROR_SERVER_DISCONNECTED = 11
        const val ERROR_TOO_MANY_REQUESTS = 10

        fun bestOf(bundle: Bundle?): String? =
            bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

        fun eventFor(error: Int): RecognitionEvent = when (error) {
            // Silence, or nothing it could match: an ordinary end to an utterance.
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> RecognitionEvent.NoSpeech
            // Some services report a client error when an utterance is restarted quickly.
            SpeechRecognizer.ERROR_CLIENT -> RecognitionEvent.NoSpeech
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> RecognitionEvent.Failed(ListenError.PERMISSION)
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER,
            ERROR_SERVER_DISCONNECTED, ERROR_TOO_MANY_REQUESTS,
            -> RecognitionEvent.Failed(ListenError.NETWORK)
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY, SpeechRecognizer.ERROR_AUDIO -> RecognitionEvent.Failed(ListenError.BUSY)
            ERROR_LANGUAGE_NOT_SUPPORTED, ERROR_LANGUAGE_UNAVAILABLE -> RecognitionEvent.Failed(ListenError.LANGUAGE)
            else -> RecognitionEvent.Failed(ListenError.OTHER)
        }
    }
}
