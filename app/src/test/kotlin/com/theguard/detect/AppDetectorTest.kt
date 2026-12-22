package com.theguard.detect

import com.theguard.R
import com.theguard.core.bayes.ModelFile
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.core.model.Dataset
import com.theguard.core.model.Message
import com.theguard.core.rules.RuleBook
import com.theguard.core.text.TextPreparer
import com.theguard.ui.analysis.resultTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** A burla típica do README: número novo e pressa. */
private const val TYPICAL_SCAM =
    "Ola, mudei de numero. Guarda este contacto. Preciso de dinheiro urgente."

/** Do desenvolvimento, A0-067: uma burla que o Naive Bayes deixa escapar. */
private const val ESCAPES =
    "FNAC Clube: O seu saldo promocional de 120,00 EUR vence hoje as 23:59. Use ja na loja " +
        "online em https://saldo.fnac-clube-pt.example"

/** Do desenvolvimento, A0-030: a burla calma que as regras deixam escapar. */
private const val CALM_SCAM =
    "Da parte dos serviços de logística, comunicamos que o volume dirigido à sua morada " +
        "apresenta uma divergência no código postal. Para reagendar a entrega durante a próxima " +
        "semana, responda com o endereço correto."

/**
 * Inventada para este teste (nenhuma legítima do desenvolvimento dá falso alarme no Naive Bayes,
 * que foi treinado nelas): uma mensagem carinhosa de um neto.
 */
private const val FALSE_ALARM =
    "Querida avó, estou com saudades. Quando é que posso ir aí lanchar contigo?"

/**
 * O detetor que a app usa: o Naive Bayes decide, as regras explicam. Os casos a documentar e as
 * 200 mensagens de desenvolvimento. Os testes correm em `app/`.
 */
class AppDetectorTest {
    private val app = MessageAnalyzer(appDetector())
    private val pureBayes = MessageAnalyzer(NaiveBayesDetector(ModelFile.read(bundledModelText)))

    private val development: List<Message> by lazy {
        val loaded = DatasetLoader.load(File("../data"), setOf(Dataset.DEVELOPMENT))
        (loaded as LoadResult.Valid).messages.getValue(Dataset.DEVELOPMENT)
    }

    /** Os únicos motivos que a app pode mostrar: todos com texto fixo, sem nada da mensagem. */
    private val fixedSignals: Set<Signal> =
        RuleBook.rules.map { Signal(it.id, it.reason) }.toSet() +
            NaiveBayesDetector.generalReason + NaiveBayesDetector.noKnownWords

    private fun signalsOf(result: Analysis): List<Signal> = when (result) {
        is Analysis.Alert -> result.signals
        is Analysis.NoAlert -> result.weakSignals
        is Analysis.Unreadable -> emptyList()
    }

    private fun ids(result: Analysis) = signalsOf(result).map { it.id }

    @Test
    fun `nas 200 mensagens de desenvolvimento o veredito e sempre o do Naive Bayes puro`() {
        assertEquals(200, development.size)
        for (message in development) {
            assertEquals(
                message.id,
                pureBayes.analyze(message.text)::class,
                app.analyze(message.text)::class,
            )
        }
    }

    @Test
    fun `nenhum motivo mostrado tem palavras da mensagem`() {
        val texts = development.map { it.text } +
            listOf(TYPICAL_SCAM, ESCAPES, CALM_SCAM, FALSE_ALARM)
        for (text in texts) {
            for (signal in signalsOf(app.analyze(text))) {
                assertTrue(signal.id, signal in fixedSignals)
                assertFalse(signal.id.startsWith(NaiveBayesDetector.WORD_ID_PREFIX))
            }
        }
    }

    @Test
    fun `normal - a burla tipica da alerta com os motivos das regras`() {
        val result = app.analyze(TYPICAL_SCAM)

        assertTrue(result is Analysis.Alert)
        assertEquals(listOf("new-number", "urgency"), ids(result))
    }

    @Test
    fun `falha - uma burla que o Naive Bayes deixa escapar mostra os pontos de atencao`() {
        val result = app.analyze(ESCAPES)

        assertTrue(result is Analysis.NoAlert)
        assertEquals(listOf("has-link", "urgency", "money"), ids(result))
        // Há sinais: o título não diz "Sem sinais detetados".
        assertEquals(R.string.result_unsure_title, resultTitle(result))
    }

    @Test
    fun `a burla calma do desenvolvimento da alerta so com o motivo geral`() {
        // As regras deixam-na escapar; o Naive Bayes, treinado com ela, apanha-a.
        val result = app.analyze(CALM_SCAM)

        assertEquals(Analysis.Alert(listOf(NaiveBayesDetector.generalReason), emptySet()), result)
    }

    @Test
    fun `falso alarme - uma mensagem carinhosa da alerta so com o motivo geral`() {
        val result = app.analyze(FALSE_ALARM)

        assertEquals(Analysis.Alert(listOf(NaiveBayesDetector.generalReason), emptySet()), result)
    }

    @Test
    fun `limite - vazia e so emoji nao se analisam`() {
        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), app.analyze("   "))
        assertEquals(Analysis.Unreadable(UnreadableReason.NO_WORDS), app.analyze("😀🙏🎉"))
    }

    @Test
    fun `limite - muito longa so le o inicio, avisa, e o veredito e o do Naive Bayes`() {
        val long = "Levas o pão para o jantar? ".repeat(TextPreparer.MAX_ANALYZED_CHARS / 10)
        val result = app.analyze(long)

        assertTrue(result is Analysis.NoAlert)
        assertTrue(InputNote.TRUNCATED in (result as Analysis.NoAlert).notes)
        assertEquals(R.string.result_truncated_title, resultTitle(result))
        assertEquals(pureBayes.analyze(long)::class, result::class)
    }

    @Test
    fun `limite - ingles sem palavras conhecidas diz que nao avaliou`() {
        val result = app.analyze("Your package is waiting. Pay the customs fee today.")

        assertEquals(
            Analysis.NoAlert(
                listOf(NaiveBayesDetector.noKnownWords),
                setOf(InputNote.MAYBE_NOT_PORTUGUESE),
            ),
            result,
        )
        assertEquals(R.string.result_not_portuguese_title, resultTitle(result))
    }
}
