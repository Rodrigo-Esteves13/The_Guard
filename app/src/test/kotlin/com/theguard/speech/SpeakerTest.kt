package com.theguard.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeakerTest {
    /** Voz imitada: o teste decide quando fica pronta e quando acaba cada leitura. */
    private class FakeEngine(private val canStart: Boolean = true) : SpeechEngine {
        lateinit var ready: (Boolean) -> Unit
        val spoken = mutableListOf<String>()
        val endings = mutableListOf<(Boolean) -> Unit>()
        var stops = 0
        var shutDown = false
        var slow: Boolean? = null

        override fun setSlow(slow: Boolean) {
            this.slow = slow
        }

        override fun prepare(onReady: (Boolean) -> Unit) {
            ready = onReady
        }

        override fun speak(text: String, onFinished: (Boolean) -> Unit): Boolean {
            if (!canStart) return false
            spoken += text
            endings += onFinished
            return true
        }

        override fun stop() {
            stops++
        }

        override fun shutdown() {
            shutDown = true
        }
    }

    private val engine = FakeEngine()
    private val speaker = Speaker(engine)

    @Test
    fun `le o texto e volta ao inicio quando acaba`() {
        engine.ready(true)

        speaker.speak("aviso")
        assertEquals(SpeechState.SPEAKING, speaker.state)
        engine.endings.single()(true)

        assertEquals(listOf("aviso"), engine.spoken)
        assertEquals(SpeechState.IDLE, speaker.state)
    }

    @Test
    fun `um pedido antes de a voz estar pronta e lido depois`() {
        speaker.speak("aviso")
        assertEquals(emptyList<String>(), engine.spoken)

        engine.ready(true)

        assertEquals(listOf("aviso"), engine.spoken)
        assertEquals(SpeechState.SPEAKING, speaker.state)
    }

    @Test
    fun `sem voz em portugues avisa quando a pessoa pede para ouvir`() {
        engine.ready(false)
        assertEquals(SpeechState.IDLE, speaker.state)

        speaker.speak("aviso")

        assertEquals(SpeechState.UNAVAILABLE, speaker.state)
        assertEquals(emptyList<String>(), engine.spoken)
    }

    @Test
    fun `a voz falha a preparar depois de a pessoa pedir`() {
        speaker.speak("aviso")

        engine.ready(false)

        assertEquals(SpeechState.UNAVAILABLE, speaker.state)
    }

    @Test
    fun `a leitura que nao comeca fica como indisponivel`() {
        val broken = FakeEngine(canStart = false)
        val speaker = Speaker(broken)
        broken.ready(true)

        speaker.speak("aviso")

        assertEquals(SpeechState.UNAVAILABLE, speaker.state)
    }

    @Test
    fun `um erro a meio da leitura fica como indisponivel`() {
        engine.ready(true)
        speaker.speak("aviso")

        engine.endings.single()(false)

        assertEquals(SpeechState.UNAVAILABLE, speaker.state)
    }

    @Test
    fun `parar cala a voz`() {
        engine.ready(true)
        speaker.speak("aviso")

        speaker.stop()

        assertEquals(1, engine.stops)
        assertEquals(SpeechState.IDLE, speaker.state)
    }

    @Test
    fun `parar antes de a voz estar pronta cancela o pedido`() {
        speaker.speak("aviso")
        speaker.stop()

        engine.ready(true)

        assertEquals(emptyList<String>(), engine.spoken)
        assertEquals(SpeechState.IDLE, speaker.state)
    }

    @Test
    fun `a resposta de uma leitura antiga nao muda a atual`() {
        engine.ready(true)
        speaker.speak("primeiro")
        speaker.stop()
        speaker.speak("segundo")

        engine.endings.first()(true)

        assertEquals(SpeechState.SPEAKING, speaker.state)
    }

    @Test
    fun `sem escolha a voz fica a velocidade normal`() {
        assertEquals(false, speaker.slow)
        assertEquals(false, engine.slow)
    }

    @Test
    fun `a velocidade guardada e aplicada ao abrir a app`() {
        val saved = MemoryVoicePreferences()
        saved.saveSlow(true)
        val engine = FakeEngine()

        val speaker = Speaker(engine, saved)

        assertEquals(true, speaker.slow)
        assertEquals(true, engine.slow)
    }

    @Test
    fun `escolher mais devagar muda a voz e fica guardado`() {
        val saved = MemoryVoicePreferences()
        val engine = FakeEngine()
        val speaker = Speaker(engine, saved)

        speaker.chooseSlow(true)

        assertEquals(true, speaker.slow)
        assertEquals(true, engine.slow)
        assertEquals(true, saved.isSlow())

        speaker.chooseSlow(false)

        assertEquals(false, speaker.slow)
        assertEquals(false, engine.slow)
        assertEquals(false, saved.isSlow())
    }

    @Test
    fun `depois de libertada nao volta a falar`() {
        speaker.speak("aviso")
        speaker.release()

        engine.ready(true)
        speaker.speak("outro")

        assertEquals(true, engine.shutDown)
        assertEquals(emptyList<String>(), engine.spoken)
        assertEquals(SpeechState.IDLE, speaker.state)
    }
}
