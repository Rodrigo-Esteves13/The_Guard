package com.theguard.core.rules

import com.theguard.core.detect.Signal
import com.theguard.core.rules.Matcher.AnyPhrase
import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Usa regras e limiar próprios para testar a soma, sem depender do livro de regras nem do
 * limiar afinado (que pode mudar).
 */
class RuleDetectorTest {
    private val weak = Rule("weak", "fraco", Weight.WEAK, AnyPhrase("alfa"))
    private val medium = Rule("medium", "medio", Weight.MEDIUM, AnyPhrase("beta"))
    private val strong = Rule("strong", "forte", Weight.STRONG, AnyPhrase("gama"))

    private val detector = RuleDetector(listOf(weak, medium, strong), threshold = 3)

    private fun detect(raw: String) = detector.detect(TextPreparer.prepare(raw))

    @Test
    fun `nenhuma regra nao da burla nem sinais`() {
        val detection = detect("nada a ver")

        assertFalse(detection.isScam)
        assertTrue(detection.signals.isEmpty())
    }

    @Test
    fun `um sinal fraco sozinho fica abaixo do limiar mas e devolvido`() {
        val detection = detect("alfa")

        assertFalse(detection.isScam)
        assertEquals(listOf(Signal("weak", "fraco")), detection.signals)
    }

    @Test
    fun `um sinal forte chega para avisar`() {
        assertTrue(detect("gama").isScam)
    }

    @Test
    fun `fraco mais medio chega a 3 pontos`() {
        assertTrue(detect("alfa beta").isScam)
    }

    @Test
    fun `medio sozinho fica abaixo de 3 pontos`() {
        assertFalse(detect("beta").isScam)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `limiar zero e um erro`() {
        RuleDetector(listOf(weak), threshold = 0)
    }

    @Test
    fun `motivos vem do mais forte para o mais fraco`() {
        val ids = detect("alfa beta gama").signals.map { it.id }

        assertEquals(listOf("strong", "medium", "weak"), ids)
    }
}
