package com.silentvoix.app.speech

sealed interface ListenStatus {
    /** Not listening. [stoppedForSilence]: it stopped by itself after a while with nobody talking. */
    data class Idle(val stoppedForSilence: Boolean = false) : ListenStatus

    data object AwaitingPermission : ListenStatus
    data object PermissionDenied : ListenStatus
    data object Listening : ListenStatus
    data class Unavailable(val error: ListenError) : ListenStatus
}

/**
 * The "Nghe" mode's state machine: what was heard (finished [lines], oldest first, plus the
 * [partial] utterance still coming) and whether it is listening. The recogniser hears one
 * utterance at a time, so the caller starts it again after every utterance that ends while
 * [isListening] ([needsEngineAfter]); after [MAX_SILENT_RESTARTS] utterances in a row that hear
 * nothing it stops by itself. Pure and immutable; the caller drives the engine.
 */
data class ListenSession(
    val status: ListenStatus = ListenStatus.Idle(),
    val lines: List<String> = emptyList(),
    val partial: String = "",
    private val silentUtterances: Int = 0,
) {
    val isListening: Boolean get() = status == ListenStatus.Listening

    /** [hasPermission]: the microphone is granted; [available]: the device can recognise speech. */
    fun onStartRequested(hasPermission: Boolean, available: Boolean): ListenSession = when {
        !available -> copy(status = ListenStatus.Unavailable(ListenError.NO_SERVICE))
        !hasPermission -> copy(status = ListenStatus.AwaitingPermission)
        else -> listening()
    }

    /** The answer to the permission request; listening starts if it was granted. */
    fun onPermissionResult(granted: Boolean): ListenSession =
        if (granted) listening() else copy(status = ListenStatus.PermissionDenied)

    /** The person stopped it; a final result for what was said so far may still arrive. */
    fun onStopRequested(): ListenSession = copy(status = ListenStatus.Idle(), silentUtterances = 0)

    fun onEvent(event: RecognitionEvent): ListenSession = when (event) {
        is RecognitionEvent.Partial ->
            if (status is ListenStatus.Unavailable) this else copy(partial = event.text, silentUtterances = 0)
        is RecognitionEvent.Final ->
            copy(lines = (lines + event.text).takeLast(MAX_LINES), partial = "", silentUtterances = 0)
        RecognitionEvent.NoSpeech -> when {
            !isListening -> copy(partial = "")
            silentUtterances + 1 >= MAX_SILENT_RESTARTS ->
                copy(status = ListenStatus.Idle(stoppedForSilence = true), partial = "", silentUtterances = 0)
            else -> copy(partial = "", silentUtterances = silentUtterances + 1)
        }
        is RecognitionEvent.Failed -> copy(
            status = if (event.error == ListenError.PERMISSION) {
                ListenStatus.PermissionDenied
            } else {
                ListenStatus.Unavailable(event.error)
            },
            partial = "",
            silentUtterances = 0,
        )
    }

    /** Forgets everything heard; keeps listening if it was. */
    fun cleared(): ListenSession = copy(lines = emptyList(), partial = "")

    private fun listening() = copy(status = ListenStatus.Listening, silentUtterances = 0)

    companion object {
        /** Utterances in a row with nothing heard before listening stops (about 15–25 s of silence). */
        const val MAX_SILENT_RESTARTS = 4

        /** How many finished lines are kept on screen. */
        const val MAX_LINES = 60

        /** Whether the engine must be started again after [event] left the session as [after]. */
        fun needsEngineAfter(event: RecognitionEvent, after: ListenSession): Boolean =
            after.isListening && (event is RecognitionEvent.Final || event == RecognitionEvent.NoSpeech)
    }
}
