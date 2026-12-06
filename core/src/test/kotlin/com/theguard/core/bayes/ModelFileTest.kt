package com.theguard.core.bayes

import com.theguard.core.model.Label
import com.theguard.core.model.Message
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Só usa mensagens inventadas aqui: nunca lê a pasta `data/` do repositório. */
class ModelFileTest {
    private fun message(id: String, label: Label, text: String) =
        Message(id = id, label = label, hard = false, text = text)

    private val trained = NaiveBayesModel.train(
        listOf(
            message("A1-01", Label.SCAM, "pague agora em https://exemplo.pt/x ou perde 100 euros"),
            message("A1-02", Label.SCAM, "o seu código expira agora, responda já"),
            message("A1-03", Label.LEGITIMATE, "levas o pão para o jantar"),
            message("A1-04", Label.LEGITIMATE, "a consulta é amanhã às 10"),
        ),
    )

    private fun assertRejected(text: String, expectedPart: String) {
        try {
            ModelFile.read(text)
            fail("devia recusar: $text")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message, expectedPart in e.message.orEmpty())
        }
    }

    @Test
    fun `ler o que se escreveu da o mesmo modelo`() {
        val read = ModelFile.read(ModelFile.write(trained))

        assertEquals(trained.scam, read.scam)
        assertEquals(trained.legitimate, read.legitimate)
        assertEquals(trained.vocabulary, read.vocabulary)
    }

    @Test
    fun `o modelo lido da as mesmas pontuacoes`() {
        val read = ModelFile.read(ModelFile.write(trained))

        assertEquals(trained.priorScore, read.priorScore, 0.0)
        for (word in trained.vocabulary) {
            assertEquals(word, trained.wordScore(word), read.wordScore(word), 0.0)
        }
    }

    @Test
    fun `as marcas de ligacao e de numero sobrevivem`() {
        val read = ModelFile.read(ModelFile.write(trained))

        assertTrue(read.isKnown(BayesTokenizer.LINK))
        assertTrue(read.isKnown(BayesTokenizer.NUMBER))
    }

    @Test
    fun `escrever da sempre o mesmo texto, com as palavras por ordem`() {
        val text = ModelFile.write(trained)

        assertEquals(text, ModelFile.write(ModelFile.read(text)))
        val words = text.lines().filter { it.isNotBlank() && !it.startsWith("#") }
            .drop(2)
            .map { it.substringBefore('\t') }
        assertEquals(words.sorted(), words)
    }

    @Test
    fun `o ficheiro nao tem nenhuma mensagem`() {
        val text = ModelFile.write(trained)

        // Só palavras e contagens: nunca o texto de uma mensagem inteira.
        assertTrue("levas o pão" !in text)
        assertTrue("perde 100 euros" !in text)
    }

    @Test
    fun `comentarios, linhas vazias e fim de linha do Windows sao aceites`() {
        val text = "# nota\r\n\r\nburlas\t2\r\nlegitimas\t1\r\n\r\nalfa\t2\t0\r\nbeta\t0\t1\r\n"

        val model = ModelFile.read(text)

        assertEquals(2, model.scam.messages)
        assertEquals(mapOf("alfa" to 2), model.scam.words)
        assertEquals(mapOf("beta" to 1), model.legitimate.words)
    }

    @Test
    fun `recusa um ficheiro vazio ou sem palavras`() {
        assertRejected("", "está vazio")
        assertRejected("# só um comentário\n\n", "está vazio")
        assertRejected("burlas\t1\nlegitimas\t1\n", "não tem palavras")
    }

    @Test
    fun `recusa cabecalhos trocados ou em falta`() {
        assertRejected("legitimas\t1\nburlas\t1\nalfa\t1\t1\n", "burlas")
        assertRejected("burlas\t1\nalfa\t1\t1\nbeta\t1\t1\n", "legitimas")
    }

    @Test
    fun `recusa contagens que nao sao numeros ou sao negativas`() {
        assertRejected("burlas\tmuitas\nlegitimas\t1\nalfa\t1\t1\n", "linha 1")
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t-1\t2\n", "linha 3")
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t1,5\t2\n", "linha 3")
    }

    @Test
    fun `recusa linhas com campos a mais ou a menos`() {
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t1\n", "linha 3")
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t1\t1\t1\n", "linha 3")
    }

    @Test
    fun `recusa palavras repetidas, vazias ou que nunca aparecem`() {
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t1\t0\nalfa\t0\t1\n", "repetida")
        assertRejected("burlas\t1\nlegitimas\t1\n\t1\t1\n", "linha 3")
        assertRejected("burlas\t1\nlegitimas\t1\n alfa\t1\t1\n", "inválida")
        assertRejected("burlas\t1\nlegitimas\t1\nalfa\t0\t0\n", "nunca aparece")
    }

    @Test
    fun `recusa um modelo sem mensagens de um dos lados e diz a linha`() {
        assertRejected("burlas\t0\nlegitimas\t1\nalfa\t1\t1\n", "linha 1")
        assertRejected("burlas\t1\nlegitimas\t0\nalfa\t1\t1\n", "linha 2")
    }

    @Test
    fun `um ficheiro curto e mal formado diz o que falta`() {
        assertRejected("isto não é um modelo", "linha 1: esperava «burlas»")
        assertRejected("burlas\t1\n", "não tem a linha «legitimas»")
    }

    @Test
    fun `um cabecalho com campos a mais e recusado`() {
        assertRejected("burlas\t1\t1\nlegitimas\t1\nalfa\t1\t1\n", "linha 1")
    }

    @Test
    fun `o numero da linha conta comentarios e linhas vazias`() {
        val text = "# nota\n\nburlas\t1\n# outra\nlegitimas\t1\n\nalfa\t1\t1\nbeta\tx\t1\n"

        assertRejected(text, "linha 8")
    }

    @Test
    fun `recusa contagens que somam mais do que o modelo aceita`() {
        val text = "burlas\t1\nlegitimas\t1\nalfa\t${Int.MAX_VALUE}\t0\nbeta\t1\t0\n"

        assertRejected(text, "linha 4")
    }

    @Test
    fun `uma marca de ordem de bytes no inicio e aceite`() {
        val text = "﻿" + ModelFile.write(trained)

        assertEquals(trained.scam, ModelFile.read(text).scam)
    }

    @Test
    fun `escrever recusa palavras que nao se podem ler de volta`() {
        for (word in listOf("a\tb", "a\nb", " a", "a ", "#a")) {
            val model = NaiveBayesModel(
                scam = ClassCounts(messages = 1, words = mapOf(word to 1)),
                legitimate = ClassCounts(messages = 1, words = mapOf("outra" to 1)),
            )
            try {
                ModelFile.write(model)
                fail("devia recusar a palavra «$word»")
            } catch (e: IllegalArgumentException) {
                assertTrue(e.message, "não cabe" in e.message.orEmpty())
            }
        }
    }
}
