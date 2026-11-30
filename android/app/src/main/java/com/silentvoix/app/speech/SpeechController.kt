package com.silentvoix.app.speech

/** Speech rate bounds shared by the settings slider and the engine. 1.0 is the engine's normal speed. */
object SpeechRate {
    const val MIN = 0.5f
    const val MAX = 2.0f
    const val DEFAULT = 1.0f
}

enum class SpeechUnavailableReason { NO_ENGINE, LANGUAGE_MISSING }

sealed interface SpeechStatus {
    data object Initializing : SpeechStatus
    data object Ready : SpeechStatus
    data class Unavailable(val reason: SpeechUnavailableReason) : SpeechStatus
}

sealed interface SpeakOutcome {
    data object Spoken : SpeakOutcome

    /** The engine is still starting; the text is spoken once it is ready. */
    data object Queued : SpeakOutcome
    data object Failed : SpeakOutcome
    data class Unavailable(val reason: SpeechUnavailableReason) : SpeakOutcome
}

/** The text-to-speech engine, behind the few calls [SpeechController] needs. */
interface SpeechEngine {
    fun setRate(rate: Float)

    /**
     * Speaks [text] as utterance [utteranceId], interrupting anything already playing. Returns
     * false on engine error. The engine later reports the utterance's end to
     * [SpeechController.onUtteranceFinished], on the main thread.
     */
    fun speak(text: String, utteranceId: String): Boolean

    /** Stops whatever is playing. */
    fun stop()
    fun shutdown()
}

/**
 * Speech playback policy on top of a [SpeechEngine]: holds the latest request while the engine
 * starts, keeps the rate within [SpeechRate] bounds, and reports why speech is unavailable.
 * Call from the main thread.
 */
class SpeechController(private val engine: SpeechEngine) {
    var status: SpeechStatus = SpeechStatus.Initializing
        private set

    /** True from a successful [speak] until that utterance ends or [stop] is called. */
    val isSpeaking: Boolean get() = speakingId != null

    private var rate = SpeechRate.DEFAULT
    private var pending: String? = null
    private var utteranceCount = 0
    private var speakingId: String? = null

    /**
     * Called once the engine has started (or failed to). Returns the outcome for text queued
     * while it was starting, or null if nothing was queued.
     */
    fun onEngineInitialized(result: SpeechStatus): SpeakOutcome? {
        status = result
        if (result == SpeechStatus.Ready) engine.setRate(rate)
        val queued = pending ?: return null
        pending = null
        return speak(queued)
    }

    fun setRate(rate: Float) {
        this.rate = rate.coerceIn(SpeechRate.MIN, SpeechRate.MAX)
        if (status == SpeechStatus.Ready) engine.setRate(this.rate)
    }

    fun speak(text: String): SpeakOutcome = when (val current = status) {
        SpeechStatus.Initializing -> {
            pending = text
            SpeakOutcome.Queued
        }
        SpeechStatus.Ready -> {
            val id = "silentvoix-${++utteranceCount}"
            if (engine.speak(text, id)) {
                speakingId = id
                SpeakOutcome.Spoken
            } else {
                speakingId = null
                SpeakOutcome.Failed
            }
        }
        is SpeechStatus.Unavailable -> SpeakOutcome.Unavailable(current.reason)
    }

    /**
     * An utterance finished, failed or was interrupted. Only the latest one counts: an older one
     * cut off by a newer [speak] does not end "speaking".
     */
    fun onUtteranceFinished(utteranceId: String) {
        if (utteranceId == speakingId) speakingId = null
    }

    /** Stops playback and drops text still waiting for the engine. */
    fun stop() {
        pending = null
        if (speakingId != null) {
            speakingId = null
            engine.stop()
        }
    }

    fun release() {
        pending = null
        speakingId = null
        engine.shutdown()
    }
}
