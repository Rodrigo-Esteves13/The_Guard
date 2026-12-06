package com.theguard.arena

import com.theguard.core.bayes.ModelFile
import com.theguard.core.detect.Agreement
import com.theguard.core.detect.Analysis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Confirma o ficheiro do modelo que a app traz. Os testes da app correm na pasta `app/`.
 * Que o ficheiro corresponde aos dados de desenvolvimento verifica-se com `:core:checkModel`.
 */
class BundledArenaTest {
    private val text = File("src/main/assets/$MODEL_ASSET").readText(Charsets.UTF_8)

    @Test
    fun `o ficheiro do modelo e lido sem erros`() {
        val model = ModelFile.read(text)

        assertTrue(model.scam.messages > 0)
        assertTrue(model.legitimate.messages > 0)
        assertTrue(model.vocabulary.size > 100)
    }

    @Test
    fun `o ficheiro nao tem marca de ordem de bytes`() {
        assertFalse(text.startsWith("﻿"))
    }

    @Test
    fun `as duas abordagens respondem a uma mensagem normal`() {
        val result = arenaFrom(text).compare("Ola, mudei de numero. Guarda este contacto.")

        assertTrue(result.rules is Analysis.Alert)
        assertTrue(result.bayes !is Analysis.Unreadable)
    }

    @Test
    fun `a burla tipica do README da alerta nas duas`() {
        val result = arenaFrom(text).compare(
            "Ola, mudei de numero. Guarda este contacto. Preciso de dinheiro urgente.",
        )

        assertEquals(Agreement.BOTH_ALERT, result.agreement)
    }

    @Test
    fun `palavras que o modelo nao conhece nao sao avaliadas`() {
        val result = arenaFrom(text).compare("zzzzqqqq xxxxwwww")

        // O Naive Bayes diz que não conhece as palavras: não é o mesmo que "sem alerta".
        val bayes = result.bayes as Analysis.NoAlert
        assertEquals(1, bayes.weakSignals.size)
        assertEquals("no-known-words", bayes.weakSignals.single().id)
        assertEquals(Agreement.BAYES_NOT_EVALUATED, result.agreement)
        assertFalse(result.bayesEvaluated)
    }

    @Test
    fun `um ficheiro mal formado e recusado com a linha`() {
        try {
            arenaFrom("isto não é um modelo")
            throw AssertionError("devia recusar")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message, "linha 1" in e.message.orEmpty())
        }
    }
}
