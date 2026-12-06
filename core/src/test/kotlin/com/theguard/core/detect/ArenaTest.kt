package com.theguard.core.detect

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.text.PreparedText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Detetores de mentira: o que se testa aqui é a comparação, não a deteção. */
class ArenaTest {
    private val alwaysAlert = Detector { Detection(true, listOf(Signal("a", "motivo A"))) }
    private val neverAlert = Detector { Detection(false, emptyList()) }

    private fun agreement(rules: Detector, bayes: Detector, text: String = "ola tudo bem") =
        Arena(rules, bayes).compare(text).agreement

    @Test
    fun `as duas dao alerta`() {
        assertEquals(Agreement.BOTH_ALERT, agreement(alwaysAlert, alwaysAlert))
    }

    @Test
    fun `so as regras dao alerta`() {
        assertEquals(Agreement.ONLY_RULES, agreement(alwaysAlert, neverAlert))
    }

    @Test
    fun `so o Naive Bayes da alerta`() {
        assertEquals(Agreement.ONLY_BAYES, agreement(neverAlert, alwaysAlert))
    }

    @Test
    fun `nenhuma da alerta`() {
        assertEquals(Agreement.NEITHER_ALERT, agreement(neverAlert, neverAlert))
    }

    @Test
    fun `cada abordagem responde com os seus motivos`() {
        val rules = Detector { Detection(true, listOf(Signal("r", "motivo das regras"))) }
        val bayes = Detector { Detection(false, listOf(Signal("b", "motivo do modelo"))) }

        val result = Arena(rules, bayes).compare("ola tudo bem")

        assertEquals(
            listOf(Signal("r", "motivo das regras")),
            (result.rules as Analysis.Alert).signals,
        )
        assertEquals(
            listOf(Signal("b", "motivo do modelo")),
            (result.bayes as Analysis.NoAlert).weakSignals,
        )
    }

    @Test
    fun `se o Naive Bayes nao conhece as palavras nao avaliou, nao e sem alerta`() {
        val notKnown = Detector { Detection(false, listOf(NaiveBayesDetector.noKnownWords)) }

        for (rules in listOf(alwaysAlert, neverAlert)) {
            val result = Arena(rules, notKnown).compare("ola tudo bem")

            assertEquals(Agreement.BAYES_NOT_EVALUATED, result.agreement)
            assertTrue(!result.bayesEvaluated)
        }
    }

    @Test
    fun `um motivo fraco qualquer nao conta como palavras desconhecidas`() {
        val weak = Detector { Detection(false, listOf(Signal("fraco", "um sinal fraco"))) }

        val result = Arena(neverAlert, weak).compare("ola tudo bem")

        assertEquals(Agreement.NEITHER_ALERT, result.agreement)
        assertTrue(result.bayesEvaluated)
    }

    @Test
    fun `casos limite sao tratados igual nas duas e nenhum detetor e chamado`() {
        val mustNotRun = Detector { error("não devia ser chamado") }

        for (text in listOf("", "   ", "😀😀", "123 456")) {
            val result = Arena(mustNotRun, mustNotRun).compare(text)

            assertEquals(Agreement.UNREADABLE, result.agreement)
            assertEquals(result.rules, result.bayes)
        }
    }

    @Test
    fun `os dois detetores recebem o mesmo texto preparado`() {
        val seen = mutableListOf<PreparedText>()
        val recorder = Detector { text -> seen += text; Detection(false, emptyList()) }

        Arena(recorder, recorder).compare("  Olá   MUNDO  ")

        assertEquals(2, seen.size)
        assertEquals(seen[0], seen[1])
        assertTrue(seen[0].hasLetters)
    }
}
