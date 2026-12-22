package com.theguard.detect

import com.theguard.R
import com.theguard.core.detect.ExplainedDetector
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import com.theguard.ui.arena.appUsesText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confirma que a escolha da abordagem chega ao ecrã e à arena. Os testes correm em `app/`. */
class ChosenApproachTest {

    @Test
    fun `a app decide com o Naive Bayes, a abordagem escolhida pelo teste`() {
        assertEquals(Approach.NAIVE_BAYES, CHOSEN_APPROACH)
        assertTrue(appDetector() is ExplainedDetector)
    }

    @Test
    fun `as regras nao leem o ficheiro do modelo`() {
        val detector = detectorFor(Approach.RULES) {
            throw AssertionError("as regras não precisam do modelo")
        }

        assertTrue(detector is RuleDetector)
    }

    @Test
    fun `com o Naive Bayes decide o modelo que a app traz e as regras explicam`() {
        var read = false
        val detector = detectorFor(Approach.NAIVE_BAYES) { bundledModelText.also { read = true } }

        assertTrue(detector is ExplainedDetector)
        assertTrue(read)
    }

    @Test
    fun `as duas abordagens analisam a mesma mensagem sem erro`() {
        val message = "O seu cartão foi bloqueado. Envie o código que recebeu por SMS."

        for (approach in Approach.entries) {
            MessageAnalyzer(detectorFor(approach) { bundledModelText }).analyze(message)
        }
    }

    @Test
    fun `a arena diz que abordagem a app usa`() {
        assertEquals(R.string.arena_app_uses, appUsesText(Approach.RULES))
        assertEquals(R.string.arena_app_uses_bayes, appUsesText(Approach.NAIVE_BAYES))
        assertEquals(R.string.arena_app_uses_bayes, appUsesText(CHOSEN_APPROACH))
    }
}
