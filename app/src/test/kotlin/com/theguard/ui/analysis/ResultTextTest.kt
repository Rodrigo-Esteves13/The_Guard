package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import org.junit.Assert.assertEquals
import org.junit.Test

class ResultTextTest {
    private fun resource(id: Int) = Line.Resource(id)

    @Test
    fun `alerta le o titulo, o conselho, os motivos e os avisos`() {
        val result = Analysis.Alert(
            signals = listOf(Signal("a", "Motivo um."), Signal("b", "Motivo dois.")),
            notes = setOf(InputNote.TRUNCATED),
        )

        assertEquals(
            listOf(
                resource(R.string.result_alert_title),
                resource(R.string.result_alert_now),
                resource(R.string.result_alert_advice),
                resource(R.string.result_reasons_title),
                Line.Plain("Motivo um."),
                Line.Plain("Motivo dois."),
                resource(R.string.note_truncated),
            ),
            spokenLines(result),
        )
    }

    @Test
    fun `sem sinais le o pedido de confirmacao`() {
        val result = Analysis.NoAlert(weakSignals = emptyList(), notes = emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_no_alert_title),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result),
        )
    }

    @Test
    fun `com link o aviso vem logo a seguir e nao se repete nos avisos de leitura`() {
        val result = Analysis.NoAlert(emptyList(), setOf(InputNote.HAS_LINK, InputNote.TRUNCATED))

        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_link_warning),
                resource(R.string.result_link_help),
                resource(R.string.result_no_alert_explanation),
                resource(R.string.note_truncated),
            ),
            spokenLines(result),
        )
    }

    @Test
    fun `com um ponto a ter em atencao o titulo nao diz que nao ha sinais`() {
        val result = Analysis.NoAlert(listOf(Signal("a", "Motivo um.")), emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_explanation),
                resource(R.string.result_weak_signals_title),
                Line.Plain("Motivo um."),
            ),
            spokenLines(result),
        )
    }

    @Test
    fun `mensagem que nao se analisa le o titulo e a ajuda`() {
        assertEquals(
            listOf(
                resource(R.string.unreadable_no_words_title),
                resource(R.string.unreadable_no_words_help),
            ),
            spokenLines(Analysis.Unreadable(UnreadableReason.NO_WORDS)),
        )
    }

    @Test
    fun `o aviso por cima do resultado e lido primeiro`() {
        val result = Analysis.NoAlert(weakSignals = emptyList(), notes = emptySet())

        assertEquals(
            listOf(
                resource(R.string.problem_clipboard_empty),
                resource(R.string.result_no_alert_title),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result, InputProblem.CLIPBOARD_EMPTY),
        )
    }

    @Test
    fun `cada linha acaba com pontuacao para a voz fazer pausa`() {
        val text = joinForSpeech(listOf("Cuidado", " Não pague. ", "Porquê:", ""))

        assertEquals("Cuidado. Não pague. Porquê:", text)
    }
}
