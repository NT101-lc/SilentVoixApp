package com.silentvoix.app.ui.speak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.silentvoix.app.AppContainer
import com.silentvoix.app.speech.ListenSession
import com.silentvoix.app.speech.RecognitionEngine
import com.silentvoix.app.speech.RecognitionEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The Speak tab's "Nghe" mode: turns what the other person says into text with a
 * [RecognitionEngine], keeping it listening utterance after utterance. Nothing heard is stored.
 */
class ListenViewModel(private val engine: RecognitionEngine) : ViewModel() {

    constructor(container: AppContainer) : this(container.createRecognitionEngine())

    private val _session = MutableStateFlow(ListenSession())
    val session: StateFlow<ListenSession> = _session.asStateFlow()

    /** [hasPermission]: the microphone is already granted (otherwise the screen asks for it). */
    fun start(hasPermission: Boolean) {
        _session.value = _session.value.onStartRequested(hasPermission, engine.isAvailable)
        if (_session.value.isListening) engine.start(::onEvent)
    }

    fun onPermissionResult(granted: Boolean) {
        _session.value = _session.value.onPermissionResult(granted)
        if (_session.value.isListening) engine.start(::onEvent)
    }

    /** Stops listening; what was said so far still becomes a line. */
    fun stop() {
        if (!_session.value.isListening) return
        _session.update { it.onStopRequested() }
        engine.stop()
    }

    /** Stops listening and drops the utterance in progress (leaving the screen, the app going away). */
    fun cancel() {
        if (!_session.value.isListening) return
        _session.update { it.onStopRequested().copy(partial = "") }
        engine.cancel()
    }

    fun clear() {
        _session.update { it.cleared() }
    }

    private fun onEvent(event: RecognitionEvent) {
        val next = _session.value.onEvent(event)
        _session.value = next
        when {
            ListenSession.needsEngineAfter(event, next) ->
                // Started again from the next main-loop turn, not from inside the recogniser's callback.
                viewModelScope.launch(Dispatchers.Main) {
                    if (_session.value.isListening) engine.start(::onEvent)
                }
            // A failed recogniser is rebuilt on the next start, which clears a stuck "busy" state.
            event is RecognitionEvent.Failed -> engine.destroy()
        }
    }

    override fun onCleared() {
        engine.destroy()
    }
}
