package com.theguard.core.bayes

import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.detect.UnreadableReason
import com.theguard.core.model.Label
import com.theguard.core.model.Message
import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.ln

private const val TOLERANCE = 1e-9

/**
 * Treino pequeno e inventado, para as contas se poderem fazer à mão.
 *
 * Burlas: pague 2, hoje 1, agora 1 (4 palavras).
 * Legítimas: ate 2, amanha 1, obrigado 1, logo 1 (5 palavras).
 * Vocabulário: 7 palavras diferentes.
 */
class NaiveBayesTest {
    private fun scam(text: String) = Message("A0-1", Label.SCAM, hard = false, text = text)

    private fun legitimate(text: String) =
        Message("A0-2", Label.LEGITIMATE, hard = false, text = text)

    private val model = NaiveBayesModel.train(
        listOf(
            scam("pague hoje"),
            scam("pague agora"),
            legitimate("até amanhã"),
            legitimate("obrigado, até logo"),
        ),
    )
    private val detector = NaiveBayesDetector(model)

    private fun detect(raw: String) = detector.detect(TextPreparer.prepare(raw))

    @Test
    fun `treinar e contar palavras`() {
        assertEquals(2, model.scam.count("pague"))
        assertEquals(4, model.scam.totalWords)
        assertEquals(2, model.legitimate.count("ate"))
        assertEquals(5, model.legitimate.totalWords)
        assertEquals(7, model.vocabulary.size)
    }

    @Test
    fun `pontos de uma palavra com mais um`() {
        // Burlas: (2 + 1) / (4 + 7). Legítimas: (0 + 1) / (5 + 7).
        val expected = ln(3.0 / 11) - ln(1.0 / 12)

        assertEquals(expected, model.wordScore("pague"), TOLERANCE)
    }

    @Test
    fun `palavra nunca vista num lado nao da infinito`() {
        assertTrue(model.wordScore("pague").isFinite())
        assertTrue(model.wordScore("amanha").isFinite())
        assertTrue(model.wordScore("amanha") < 0)
    }

    @Test
    fun `ponto de partida e zero com os dois lados iguais`() {
        assertEquals(0.0, model.priorScore, TOLERANCE)
    }

    @Test
    fun `ponto de partida pende para o lado com mais mensagens`() {
        val unbalanced = NaiveBayesModel.train(
            listOf(scam("a"), scam("b"), legitimate("c")),
        )

        assertEquals(ln(2.0), unbalanced.priorScore, TOLERANCE)
    }

    @Test
    fun `normal - palavras de burla dao burla com os motivos`() {
        val detection = detect("pague hoje")

        assertTrue(detection.isScam)
        assertEquals(listOf("word:pague", "word:hoje"), detection.signals.map { it.id })
        assertEquals("A palavra «pague» é mais comum em burlas.", detection.signals.first().reason)
    }

    @Test
    fun `palavras de mensagens legitimas nao dao burla nem motivos`() {
        val detection = detect("até amanhã")

        assertFalse(detection.isScam)
        assertTrue(detection.signals.isEmpty())
    }

    @Test
    fun `limite - sem nenhuma palavra conhecida nao julga e avisa`() {
        val detection = detect("zulu xadrez")

        assertFalse(detection.isScam)
        assertEquals(listOf(NaiveBayesDetector.noKnownWords), detection.signals)
    }

    @Test
    fun `palavras desconhecidas sao ignoradas`() {
        assertEquals(detect("pague"), detect("zulu pague xadrez"))
    }

    @Test
    fun `falha - burla escrita com palavras legitimas escapa`() {
        // Limitação: o modelo só sabe as palavras que viu.
        assertFalse(detect("obrigado, até logo, pague").isScam)
    }

    @Test
    fun `no maximo tres motivos`() {
        val many = NaiveBayesModel.train(
            listOf(scam("um dois tres quatro cinco"), legitimate("seis")),
        )

        val detection = NaiveBayesDetector(many)
            .detect(TextPreparer.prepare("um dois tres quatro cinco"))

        assertEquals(NaiveBayesDetector.MAX_REASONS, detection.signals.size)
    }

    @Test
    fun `serve no mesmo analisador que as regras`() {
        val analyzer = MessageAnalyzer(detector)

        assertTrue(analyzer.analyze("pague hoje") is Analysis.Alert)
        assertTrue(analyzer.analyze("até amanhã") is Analysis.NoAlert)
        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), analyzer.analyze("  "))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `treinar so com um dos lados e um erro`() {
        NaiveBayesModel.train(listOf(scam("pague")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `treinar sem nenhuma palavra e um erro`() {
        NaiveBayesModel.train(listOf(scam("!!!"), legitimate("😀")))
    }

    @Test
    fun `palavra nunca vista vale zero`() {
        assertEquals(0.0, model.wordScore("xadrez"), TOLERANCE)
    }

    @Test
    fun `uma palavra repetida conta cada vez`() {
        // pague +1,19 e obrigado -0,61: uma vez fica burla, duas vezes já não.
        assertTrue(detect("pague obrigado").isScam)
        assertFalse(detect("pague obrigado obrigado").isScam)
    }

    @Test
    fun `o ponto de partida decide e o alerta nunca fica sem motivo`() {
        // "x" vale exatamente 0: só o ponto de partida (3 burlas, 1 legítima) pesa.
        val unbalanced = NaiveBayesModel.train(
            listOf(scam("x a"), scam("x b"), scam("x c"), legitimate("x")),
        )

        val detection = NaiveBayesDetector(unbalanced).detect(TextPreparer.prepare("x"))

        assertTrue(detection.isScam)
        assertEquals(listOf(NaiveBayesDetector.generalReason), detection.signals)
    }

    @Test
    fun `palavras sem significado e seguro nao aparecem nos motivos`() {
        val words = NaiveBayesModel.train(listOf(scam("de seguro pague"), legitimate("ola")))

        val detection = NaiveBayesDetector(words)
            .detect(TextPreparer.prepare("de seguro pague"))

        assertEquals(listOf("word:pague"), detection.signals.map { it.id })
    }

    @Test
    fun `limite - mensagem enorme da resultado com poucos motivos`() {
        val result = MessageAnalyzer(detector).analyze("pague hoje agora ".repeat(2000))

        val signals = (result as Analysis.Alert).signals
        assertTrue(signals.size <= NaiveBayesDetector.MAX_REASONS)
    }
}
