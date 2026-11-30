package com.silentvoix.app.speech

/** Why listening stopped on its own. */
enum class ListenError {
    /** No speech-recognition service on the device. */
    NO_SERVICE,

    /** The microphone permission was taken away. */
    PERMISSION,

    /** The recognition service needs the network and could not reach it. */
    NETWORK,

    /** The microphone or recogniser is in use elsewhere. */
    BUSY,

    /** Vietnamese recognition is not installed or not supported. */
    LANGUAGE,
    OTHER,
}

/** What the recogniser reports during one utterance. Delivered on the main thread. */
sealed interface RecognitionEvent {
    /** Words so far; replaced by the next partial or the final result. */
    data class Partial(val text: String) : RecognitionEvent

    /** The utterance is over; the recogniser has stopped. */
    data class Final(val text: String) : RecognitionEvent

    /** The utterance ended with nothing recognised (silence, or speech it could not match). */
    data object NoSpeech : RecognitionEvent

    data class Failed(val error: ListenError) : RecognitionEvent
}

/**
 * Speech-to-text for one utterance at a time, in Vietnamese. After [start], events arrive until a
 * [RecognitionEvent.Final], [RecognitionEvent.NoSpeech] or [RecognitionEvent.Failed]; the caller
 * starts again to keep listening. Main thread only.
 */
interface RecognitionEngine {
    /** Whether the device has a recognition service at all. */
    val isAvailable: Boolean

    fun start(onEvent: (RecognitionEvent) -> Unit)

    /** Ends the utterance now; what was heard so far still arrives as a final result. */
    fun stop()

    /** Ends the utterance and discards it; no more events. */
    fun cancel()

    /** Frees the recogniser; [start] may be called again afterwards. */
    fun destroy()
}
