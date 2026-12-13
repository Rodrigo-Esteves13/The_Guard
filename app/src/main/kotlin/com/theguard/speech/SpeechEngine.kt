package com.theguard.speech

/**
 * A parte que fala de facto. Na app é o `TextToSpeech` do Android ([AndroidSpeechEngine]); nos
 * testes é uma imitação, para experimentar a voz indisponível sem telemóvel.
 */
interface SpeechEngine {
    /** Prepara a voz e responde uma vez: `true` se consegue falar português. */
    fun prepare(onReady: (Boolean) -> Unit)

    /**
     * Começa a ler [text]. Devolve `false` se não conseguiu começar. Se começou, chama
     * [onFinished]: `true` se acabou ou foi parada, `false` se falhou.
     */
    fun speak(text: String, onFinished: (Boolean) -> Unit): Boolean

    /** Ler mais devagar ou à velocidade normal. Vale para as leituras que começarem depois. */
    fun setSlow(slow: Boolean)

    fun stop()

    /** Liberta a voz. Depois disto o motor não volta a ser usado. */
    fun shutdown()
}
