package com.theguard.core.detect

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.bayes.NaiveBayesModel
import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.model.Dataset
import com.theguard.core.model.Message
import com.theguard.core.rules.RuleBook
import com.theguard.core.rules.RuleDetector
import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * O detetor da app: o Naive Bayes decide, as regras explicam. Primeiro com detetores de mentira
 * (os quatro casos), depois com as 200 mensagens de desenvolvimento. Os testes correm em `core/`.
 */
class ExplainedDetectorTest {
    private val wordSignal = Signal("word:premio", "A palavra «premio» é mais comum em burlas.")
    private val ruleSignal = Signal("new-number", "motivo da regra")

    private fun decides(isScam: Boolean) = Detector { Detection(isScam, listOf(wordSignal)) }

    private val ruleFires = Detector { Detection(true, listOf(ruleSignal)) }
    private val noRuleFires = Detector { Detection(false, emptyList()) }

    private fun detect(decider: Detector, explainer: Detector) =
        ExplainedDetector(decider, explainer).detect(TextPreparer.prepare("ola tudo bem"))

    @Test
    fun `com alerta os motivos sao as regras que dispararam`() {
        assertEquals(Detection(true, listOf(ruleSignal)), detect(decides(true), ruleFires))
    }

    @Test
    fun `com alerta e nenhuma regra fica o motivo geral`() {
        assertEquals(
            Detection(true, listOf(NaiveBayesDetector.generalReason)),
            detect(decides(true), noRuleFires),
        )
    }

    @Test
    fun `sem alerta as regras ficam como pontos de atencao e nao mudam o veredito`() {
        // As regras sozinhas dariam alerta: quem decide é o outro detetor.
        assertEquals(Detection(false, listOf(ruleSignal)), detect(decides(false), ruleFires))
        assertEquals(Detection(false, emptyList()), detect(decides(false), noRuleFires))
    }

    @Test
    fun `sem palavras conhecidas fica so esse aviso`() {
        val unknown = Detector { Detection(false, listOf(NaiveBayesDetector.noKnownWords)) }

        assertEquals(
            Detection(false, listOf(NaiveBayesDetector.noKnownWords)),
            detect(unknown, ruleFires),
        )
    }

    @Test
    fun `os motivos de quem decide nunca passam`() {
        for (isScam in listOf(true, false)) {
            for (explainer in listOf(ruleFires, noRuleFires)) {
                assertFalse(wordSignal in detect(decides(isScam), explainer).signals)
            }
        }
    }

    // Com os dados de desenvolvimento e o modelo treinado neles (o mesmo que a app traz, o que
    // `:core:checkModel` confirma).

    private val development: List<Message> by lazy {
        val loaded = DatasetLoader.load(File("../data"), setOf(Dataset.DEVELOPMENT))
        (loaded as LoadResult.Valid).messages.getValue(Dataset.DEVELOPMENT)
    }

    private val bayes by lazy { NaiveBayesDetector(NaiveBayesModel.train(development)) }
    private val app by lazy { ExplainedDetector(decider = bayes, explainer = RuleDetector()) }

    /** Os únicos motivos possíveis: nenhum deles tem palavras da mensagem. */
    private val fixedSignals: Set<Signal> =
        RuleBook.rules.map { Signal(it.id, it.reason) }.toSet() +
            NaiveBayesDetector.generalReason + NaiveBayesDetector.noKnownWords

    @Test
    fun `nas 200 mensagens de desenvolvimento o veredito e sempre o do Naive Bayes`() {
        assertEquals(200, development.size)
        val bayesAnalyzer = MessageAnalyzer(bayes)
        val appAnalyzer = MessageAnalyzer(app)

        for (message in development) {
            val pure = bayesAnalyzer.analyze(message.text)
            val explained = appAnalyzer.analyze(message.text)
            assertEquals(message.id, pure::class, explained::class)
        }
    }

    @Test
    fun `nenhum sinal das 200 mensagens tem palavras da mensagem`() {
        for (message in development) {
            val signals = app.detect(TextPreparer.prepare(message.text)).signals
            for (signal in signals) {
                assertTrue("${message.id}: ${signal.id}", signal in fixedSignals)
                assertFalse(signal.id.startsWith(NaiveBayesDetector.WORD_ID_PREFIX))
            }
        }
    }

    @Test
    fun `um alerta nas 200 mensagens tem sempre pelo menos um motivo`() {
        for (message in development) {
            val detection = app.detect(TextPreparer.prepare(message.text))
            if (detection.isScam) assertTrue(message.id, detection.signals.isNotEmpty())
        }
    }
}
