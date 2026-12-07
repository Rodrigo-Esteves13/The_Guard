package com.theguard.ui.analysis

import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.core.bayes.ModelFile
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Signal
import com.theguard.core.rules.RuleBook
import com.theguard.core.text.TextPreparer
import com.theguard.readStrings
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Cada motivo que o detetor pode dar tem um texto na app, e o texto português é igual ao do
 * detetor. Assim os motivos não ficam diferentes na app e no core sem se dar por isso.
 */
class SignalTextTest {
    private val strings = readStrings(PORTUGUESE_STRINGS)
    private val resourceNames: Map<Int, String> =
        R.string::class.java.fields.associate { it.getInt(null) to it.name }

    /** O texto português que a app mostraria para este motivo. */
    private fun shownText(signal: Signal): String {
        val line = signalLine(signal) as Line.Resource
        val text = strings.getValue(resourceNames.getValue(line.id)).texts.getValue("")
        return if (line.args.isEmpty()) text else text.format(*line.args.toTypedArray())
    }

    @Test
    fun `cada regra tem um texto na app igual ao motivo`() {
        for (rule in RuleBook.rules) {
            val signal = Signal(rule.id, rule.reason)
            val line = signalLine(signal) as Line.Resource

            assertEquals(
                rule.id,
                "reason_" + rule.id.replace('-', '_'),
                resourceNames.getValue(line.id),
            )
            assertEquals(rule.id, rule.reason, shownText(signal))
        }
    }

    @Test
    fun `os motivos do Naive Bayes sao iguais aos do detetor`() {
        // Um modelo inventado em que a palavra, a ligação e o número só aparecem em burlas. A
        // palavra das legítimas equilibra o total de palavras dos dois lados.
        val model = ModelFile.read(
            listOf(
                "burlas\t4",
                "legitimas\t4",
                "<ligacao>\t4\t0",
                "<numero>\t3\t0",
                "pague\t2\t0",
                "ola\t0\t9",
            ).joinToString("\n"),
        )
        val detection = NaiveBayesDetector(model)
            .detect(TextPreparer.prepare("Pague 20 em www.exemplo.test/"))

        assertEquals(3, detection.signals.size)
        for (signal in detection.signals) {
            assertEquals(signal.id, signal.reason, shownText(signal))
        }
    }

    @Test
    fun `os dois avisos do Naive Bayes sem palavra tambem`() {
        for (signal in listOf(NaiveBayesDetector.generalReason, NaiveBayesDetector.noKnownWords)) {
            assertEquals(signal.id, signal.reason, shownText(signal))
        }
    }

    @Test
    fun `um motivo desconhecido mostra o texto que trouxe`() {
        assertEquals(
            Line.Plain("Motivo novo."),
            signalLine(Signal("regra-sem-texto", "Motivo novo.")),
        )
    }
}
