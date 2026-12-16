package com.theguard.detect

import com.theguard.R
import com.theguard.arena.MODEL_ASSET
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import com.theguard.ui.arena.appUsesText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Confirma que a escolha da abordagem chega ao ecrã e à arena. Os testes correm em `app/`. */
class ChosenApproachTest {
    private val modelText = File("src/main/assets/$MODEL_ASSET").readText(Charsets.UTF_8)

    @Test
    fun `as regras nao leem o ficheiro do modelo`() {
        val detector = detectorFor(Approach.RULES) {
            throw AssertionError("as regras não precisam do modelo")
        }

        assertTrue(detector is RuleDetector)
    }

    @Test
    fun `o Naive Bayes usa o modelo que a app traz`() {
        val detector = detectorFor(Approach.NAIVE_BAYES) { modelText }

        assertTrue(detector is NaiveBayesDetector)
    }

    @Test
    fun `as duas abordagens analisam a mesma mensagem sem erro`() {
        val message = "O seu cartão foi bloqueado. Envie o código que recebeu por SMS."

        for (approach in Approach.entries) {
            MessageAnalyzer(detectorFor(approach) { modelText }).analyze(message)
        }
    }

    @Test
    fun `a arena diz que abordagem a app usa`() {
        assertEquals(R.string.arena_app_uses, appUsesText(Approach.RULES))
        assertEquals(R.string.arena_app_uses_bayes, appUsesText(Approach.NAIVE_BAYES))
    }
}
