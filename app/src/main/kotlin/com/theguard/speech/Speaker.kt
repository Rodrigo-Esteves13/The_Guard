package com.theguard.speech

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** O que o ecrã precisa de saber sobre a leitura em voz alta. */
enum class SpeechState {
    IDLE,
    SPEAKING,

    /** Pediram para ler e o telemóvel não conseguiu. O texto continua no ecrã. */
    UNAVAILABLE,
}

/**
 * Decide o que fazer quando a pessoa pede para ouvir ou para parar. Não conhece o Android:
 * fala através de um [SpeechEngine].
 *
 * @param preferences onde fica a velocidade escolhida nas Definições.
 */
class Speaker(
    private val engine: SpeechEngine,
    private val preferences: VoicePreferences = MemoryVoicePreferences(),
) {
    var state: SpeechState by mutableStateOf(SpeechState.IDLE)
        private set

    /** Se a voz lê mais devagar. */
    var slow: Boolean by mutableStateOf(preferences.isSlow())
        private set

    /** Se o resultado de uma análise se lê sem carregar em "Ouvir em voz alta". */
    var autoRead: Boolean by mutableStateOf(preferences.isAutoRead())
        private set

    // Nulo enquanto a voz ainda se prepara.
    private var ready: Boolean? = null

    // Texto pedido antes de a voz estar pronta.
    private var waiting: String? = null

    // Número da leitura atual: a resposta de uma leitura anterior já não conta.
    private var current = 0

    private var released = false

    init {
        engine.setSlow(slow)
        engine.prepare(::onPrepared)
    }

    /** Muda a velocidade e guarda-a. Conta a partir da leitura seguinte. */
    fun chooseSlow(slow: Boolean) {
        preferences.saveSlow(slow)
        this.slow = slow
        engine.setSlow(slow)
    }

    fun chooseAutoRead(auto: Boolean) {
        preferences.saveAutoRead(auto)
        autoRead = auto
    }

    fun speak(text: String) {
        if (released) return
        when (ready) {
            null -> {
                waiting = text
                state = SpeechState.SPEAKING
            }
            true -> start(text)
            false -> state = SpeechState.UNAVAILABLE
        }
    }

    fun stop() {
        waiting = null
        current++
        if (ready == true && !released) engine.stop()
        state = SpeechState.IDLE
    }

    fun release() {
        stop()
        released = true
        engine.shutdown()
    }

    private fun onPrepared(success: Boolean) {
        if (released) return
        ready = success
        val text = waiting ?: return
        waiting = null
        if (success) start(text) else state = SpeechState.UNAVAILABLE
    }

    private fun start(text: String) {
        val reading = ++current
        state = SpeechState.SPEAKING
        val started = engine.speak(text) { finishedWell ->
            if (reading == current) {
                state = if (finishedWell) SpeechState.IDLE else SpeechState.UNAVAILABLE
            }
        }
        if (!started) state = SpeechState.UNAVAILABLE
    }
}
