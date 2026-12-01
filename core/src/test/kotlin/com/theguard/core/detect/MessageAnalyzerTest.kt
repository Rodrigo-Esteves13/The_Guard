package com.theguard.core.detect

import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Casos limite, iguais para as duas abordagens. Usa detetores falsos para testar só o
 * [MessageAnalyzer], sem depender das regras.
 */
class MessageAnalyzerTest {
    private val signal = Signal("test-signal", "motivo de teste")

    private var detectorWasCalled = false

    private fun analyzerThatAnswers(isScam: Boolean) = MessageAnalyzer { _ ->
        detectorWasCalled = true
        Detection(isScam, listOf(signal))
    }

    private val noSignals = analyzerThatAnswers(isScam = false)

    @Test
    fun `mensagem vazia nao e analisada`() {
        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), noSignals.analyze(""))
        assertFalse(detectorWasCalled)
    }

    @Test
    fun `so espacos e mudancas de linha conta como vazia`() {
        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), noSignals.analyze("  \n\t "))
    }

    @Test
    fun `so emoji nao e analisada`() {
        val result = noSignals.analyze("😀🙏💰")

        assertEquals(Analysis.Unreadable(UnreadableReason.NO_WORDS), result)
        assertFalse(detectorWasCalled)
    }

    @Test
    fun `so simbolos e algarismos nao e analisada`() {
        assertEquals(Analysis.Unreadable(UnreadableReason.NO_WORDS), noSignals.analyze("123 !!! €€"))
        assertFalse(detectorWasCalled)
    }

    @Test
    fun `emoji a encher o inicio nao e dito so emoji`() {
        val emoji = "😀".repeat(TextPreparer.MAX_ANALYZED_CHARS)

        val result = noSignals.analyze(emoji + " envie o resto")

        assertEquals(Analysis.Unreadable(UnreadableReason.TOO_LONG), result)
        assertFalse(detectorWasCalled)
    }

    @Test
    fun `detetor que encontra burla da alerta com os motivos`() {
        val result = analyzerThatAnswers(isScam = true).analyze("Mensagem qualquer")

        assertEquals(Analysis.Alert(listOf(signal), emptySet()), result)
    }

    @Test
    fun `detetor sem burla da NoAlert e guarda os sinais fracos`() {
        val result = noSignals.analyze("Mensagem qualquer")

        assertEquals(Analysis.NoAlert(listOf(signal), emptySet()), result)
    }

    @Test
    fun `mensagem muito longa e analisada com aviso`() {
        val result = noSignals.analyze("palavra ".repeat(TextPreparer.MAX_ANALYZED_CHARS))

        assertTrue(detectorWasCalled)
        assertEquals(setOf(InputNote.TRUNCATED), (result as Analysis.NoAlert).notes)
    }

    @Test
    fun `mensagem em ingles e analisada com aviso`() {
        val result = noSignals.analyze("Hello, this is your bank. Please call us.")

        assertEquals(setOf(InputNote.MAYBE_NOT_PORTUGUESE), (result as Analysis.NoAlert).notes)
    }

    @Test
    fun `emoji com texto e analisada`() {
        assertTrue(noSignals.analyze("Olá 😀") is Analysis.NoAlert)
    }
}
