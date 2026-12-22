package com.theguard.ui.analysis

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.core.rules.RuleBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedResultTest {
    private val rule = RuleBook.rules.first()
    private val signal = Signal(rule.id, rule.reason)

    @Test
    fun `um alerta guarda-se e volta igual`() {
        val alert = Analysis.Alert(listOf(signal), setOf(InputNote.HAS_LINK, InputNote.TRUNCATED))

        assertEquals(alert, loadResult(saveResult(alert)))
    }

    @Test
    fun `sem alerta guarda-se com os sinais fracos e volta igual`() {
        val none = Analysis.NoAlert(listOf(signal), setOf(InputNote.MAYBE_NOT_PORTUGUESE))

        assertEquals(none, loadResult(saveResult(none)))
    }

    @Test
    fun `sem sinais nem avisos tambem volta igual`() {
        assertEquals(Analysis.NoAlert(emptyList(), emptySet()), loadResult(saveResult(Analysis.NoAlert(emptyList(), emptySet()))))
        assertEquals(Analysis.Alert(emptyList(), emptySet()), loadResult(saveResult(Analysis.Alert(emptyList(), emptySet()))))
    }

    @Test
    fun `todas as regras do livro voltam com a mesma explicacao`() {
        val all = RuleBook.rules.map { Signal(it.id, it.reason) }
        val alert = Analysis.Alert(all, emptySet())

        assertEquals(alert, loadResult(saveResult(alert)))
    }

    @Test
    fun `o motivo geral do Naive Bayes guarda-se e volta igual`() {
        val alert = Analysis.Alert(listOf(NaiveBayesDetector.generalReason), emptySet())

        assertEquals("A||general-words", saveResult(alert))
        assertEquals(alert, loadResult(saveResult(alert)))
    }

    @Test
    fun `o aviso de palavras desconhecidas guarda-se e volta igual`() {
        val none = Analysis.NoAlert(
            listOf(NaiveBayesDetector.noKnownWords),
            setOf(InputNote.MAYBE_NOT_PORTUGUESE),
        )

        assertEquals(none, loadResult(saveResult(none)))
    }

    @Test
    fun `nao ha nada para guardar sem resposta`() {
        assertNull(saveResult(null))
        assertNull(saveResult(Analysis.Unreadable(UnreadableReason.EMPTY)))
    }

    @Test
    fun `um sinal que nao e uma regra nao se guarda, porque podia ser texto da mensagem`() {
        val word = Analysis.Alert(listOf(Signal("word:premio", "palavra")), emptySet())

        assertNull(saveResult(word))
    }

    @Test
    fun `valores estragados dao nulo`() {
        for (bad in listOf(null, "", "A", "A|x", "X||", "A|NADA|", "A||regra-que-nao-existe", "A|||")) {
            assertNull(bad ?: "nulo", loadResult(bad))
        }
    }
}
