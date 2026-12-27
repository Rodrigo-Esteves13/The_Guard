package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.guide.remoteAppsLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
                resource(R.string.result_report_title),
                resource(R.string.result_report_body),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `com Saber mais fechado le so o que se ve`() {
        val alert = Analysis.Alert(listOf(Signal("money", "Dinheiro.")), setOf(InputNote.TRUNCATED))
        val quiet = Analysis.NoAlert(listOf(Signal("money", "Dinheiro.")), emptySet())

        assertEquals(
            listOf(resource(R.string.result_alert_title), resource(R.string.result_alert_now)),
            spokenLines(alert),
        )
        assertEquals(
            listOf(resource(R.string.result_unsure_title), resource(R.string.result_no_alert_now)),
            spokenLines(quiet),
        )
    }

    @Test
    fun `sem sinais le o pedido de confirmacao`() {
        val result = Analysis.NoAlert(weakSignals = emptyList(), notes = emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_no_alert_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `com link o aviso vem logo a seguir e nao se repete nos avisos de leitura`() {
        val result = Analysis.NoAlert(emptyList(), setOf(InputNote.HAS_LINK))

        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_link_warning),
                resource(R.string.result_link_help),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `sem palavras conhecidas do Naive Bayes o titulo diz que nao avaliou`() {
        val result = Analysis.NoAlert(listOf(NaiveBayesDetector.noKnownWords), emptySet())

        assertEquals(R.string.result_not_portuguese_title, noAlertTitle(result))
        assertFalse(showsNoAlertNow(result))
    }

    @Test
    fun `mensagem noutra lingua nunca diz sem sinais e explica logo porque`() {
        val result = Analysis.NoAlert(emptyList(), setOf(InputNote.MAYBE_NOT_PORTUGUESE))

        assertEquals(R.string.result_not_portuguese_title, noAlertTitle(result))
        assertEquals(
            listOf(
                resource(R.string.result_not_portuguese_title),
                resource(R.string.note_maybe_not_portuguese),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `mensagem cortada diz que nao avaliou tudo, com o aviso logo a seguir ao titulo`() {
        val result = Analysis.NoAlert(emptyList(), setOf(InputNote.HAS_LINK, InputNote.TRUNCATED))

        assertEquals(
            listOf(
                resource(R.string.result_truncated_title),
                resource(R.string.note_truncated),
                resource(R.string.result_link_warning),
                resource(R.string.result_no_alert_explanation),
                resource(R.string.result_link_help),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `outra lingua pesa mais do que o corte no titulo`() {
        val notes = setOf(InputNote.TRUNCATED, InputNote.MAYBE_NOT_PORTUGUESE)

        assertEquals(
            R.string.result_not_portuguese_title,
            noAlertTitle(Analysis.NoAlert(listOf(Signal("a", "Motivo um.")), notes)),
        )
    }

    @Test
    fun `num alerta de falso familiar le o conselho da familia`() {
        val result = Analysis.Alert(listOf(Signal("new-number", "Motivo.")), emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_alert_title),
                resource(R.string.result_alert_now),
                resource(R.string.result_advice_family),
                resource(R.string.result_reasons_title),
                Line.Resource(R.string.reason_new_number),
                resource(R.string.result_report_title),
                resource(R.string.result_report_body),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `com a caixa do link o motivo do link nao se repete`() {
        val link = Signal("has-link", "Motivo do link.")
        val alert = Analysis.Alert(listOf(Signal("money", "Dinheiro."), link), setOf(InputNote.HAS_LINK))

        val lines = spokenLines(alert, details = true)

        assertEquals(1, lines.count { it == resource(R.string.result_link_warning) })
        assertTrue(Line.Resource(R.string.reason_has_link) !in lines)
        assertTrue(Line.Resource(R.string.reason_money) in lines)
    }

    @Test
    fun `sem outros motivos alem do link, nao le o titulo da lista`() {
        val link = Signal("has-link", "Motivo do link.")
        val result = Analysis.NoAlert(listOf(link), setOf(InputNote.HAS_LINK))

        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_link_warning),
                resource(R.string.result_link_help),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `sem a caixa do link, o motivo do link fica`() {
        val link = Signal("has-link", "Motivo do link.")

        assertEquals(listOf(link), shownSignals(listOf(link), emptySet()))
    }

    @Test
    fun `com um ponto a ter em atencao o titulo nao diz que nao ha sinais`() {
        val result = Analysis.NoAlert(listOf(Signal("a", "Motivo um.")), emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_no_alert_explanation),
                resource(R.string.result_weak_signals_title),
                Line.Plain("Motivo um."),
            ),
            spokenLines(result, details = true),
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
                resource(R.string.result_no_alert_now),
            ),
            spokenLines(result, InputProblem.CLIPBOARD_EMPTY),
        )
    }

    @Test
    fun `fala de dinheiro sai quando ha um motivo medio ou forte`() {
        val money = Signal("money", "Dinheiro.")
        val code = Signal("asks-for-code", "Pede um código.")
        val threat = Signal("threat", "Ameaça.")

        assertEquals(listOf(code), shownSignals(listOf(money, code), emptySet()))
        assertEquals(listOf(threat), shownSignals(listOf(threat, money), emptySet()))
    }

    @Test
    fun `fala de dinheiro fica quando os outros motivos sao fracos`() {
        val money = Signal("money", "Dinheiro.")
        val urgency = Signal("urgency", "Urgência.")
        val link = Signal("has-link", "Link.")

        assertEquals(listOf(money, urgency, link), shownSignals(listOf(money, urgency, link), emptySet()))
        // Uma palavra do Naive Bayes não é uma regra: não conta como motivo melhor.
        val word = Signal("euros", "Palavra.")
        assertEquals(listOf(word, money), shownSignals(listOf(word, money), emptySet()))
    }

    @Test
    fun `no alerta, fala de dinheiro nao se le quando ha um motivo melhor`() {
        val alert = Analysis.Alert(
            listOf(Signal("money", "Dinheiro."), Signal("new-number", "Número novo.")),
            emptySet(),
        )

        assertTrue(Line.Resource(R.string.reason_money) !in spokenLines(alert, details = true))
    }

    @Test
    fun `o aviso grande sem alerta so aparece quando a mensagem foi avaliada`() {
        assertTrue(showsNoAlertNow(Analysis.NoAlert(emptyList(), emptySet())))
        assertTrue(showsNoAlertNow(Analysis.NoAlert(emptyList(), setOf(InputNote.HAS_LINK))))
        assertFalse(showsNoAlertNow(Analysis.NoAlert(emptyList(), setOf(InputNote.TRUNCATED))))
        assertFalse(
            showsNoAlertNow(Analysis.NoAlert(emptyList(), setOf(InputNote.MAYBE_NOT_PORTUGUESE))),
        )
    }

    @Test
    fun `o aviso das apps de controlo remoto so vai no resultado que fala delas`() {
        val remote = Signal("remote-access", "Pede para instalar.")

        assertTrue(mentionsRemoteAccess(Analysis.Alert(listOf(remote), emptySet())))
        assertFalse(mentionsRemoteAccess(Analysis.Alert(listOf(Signal("money", "D.")), emptySet())))
        assertFalse(mentionsRemoteAccess(Analysis.Unreadable(UnreadableReason.EMPTY)))
        assertFalse(mentionsRemoteAccess(null))
    }

    @Test
    fun `o aviso das apps de controlo remoto e lido logo a seguir as ordens`() {
        val result = Analysis.Alert(listOf(Signal("remote-access", "Motivo.")), emptySet())
        val apps = listOf("AnyDesk", "RustDesk")

        assertEquals(
            listOf(
                resource(R.string.result_alert_title),
                resource(R.string.result_alert_now_install),
                resource(R.string.remote_warning_title),
                remoteAppsLine(apps),
                resource(R.string.result_advice_remote),
            ),
            spokenLines(result, remoteApps = apps, details = true).take(5),
        )
    }

    @Test
    fun `sem apps instaladas ou sem falar nelas o aviso nao e lido`() {
        val remote = Analysis.Alert(listOf(Signal("remote-access", "Motivo.")), emptySet())
        val other = Analysis.Alert(listOf(Signal("money", "Dinheiro.")), emptySet())
        val warning = resource(R.string.remote_warning_title)

        assertFalse(warning in spokenLines(remote))
        assertFalse(warning in spokenLines(other, remoteApps = listOf("AnyDesk")))
    }

    @Test
    fun `sem alerta mas com a regra do controlo remoto o aviso tambem vai, depois do link`() {
        // O Naive Bayes decide: pode não dar alerta numa mensagem em que a regra disparou.
        val quiet = Analysis.NoAlert(
            listOf(Signal("remote-access", "Motivo.")),
            setOf(InputNote.HAS_LINK),
        )
        val apps = listOf("AnyDesk")

        assertTrue(mentionsRemoteAccess(quiet))
        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_link_warning),
                resource(R.string.remote_warning_title),
                remoteAppsLine(apps),
                resource(R.string.result_link_help),
                resource(R.string.result_no_alert_explanation),
            ),
            spokenLines(quiet, remoteApps = apps, details = true).take(7),
        )
        assertFalse(resource(R.string.remote_warning_title) in spokenLines(quiet))
    }

    @Test
    fun `sem alerta com regras medias ou fortes le os pontos de atencao e nunca diz sem sinais`() {
        // O que a app mostra quando o Naive Bayes não dá alerta e as regras disparam.
        val result = Analysis.NoAlert(
            listOf(
                Signal("mbway-receive", "Forte."),
                Signal("threat", "Média."),
                Signal("money", "Fraca."),
            ),
            emptySet(),
        )

        assertEquals(R.string.result_unsure_title, resultTitle(result))
        assertTrue(showsNoAlertNow(result))
        assertEquals(
            listOf(
                resource(R.string.result_unsure_title),
                resource(R.string.result_no_alert_now),
                resource(R.string.result_no_alert_explanation),
                resource(R.string.result_weak_signals_title),
                resource(R.string.reason_mbway_receive),
                resource(R.string.reason_threat),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `alerta so com o motivo geral do Naive Bayes le esse motivo e o conselho de que pode errar`() {
        val result = Analysis.Alert(listOf(NaiveBayesDetector.generalReason), emptySet())

        assertEquals(
            listOf(
                resource(R.string.result_alert_title),
                resource(R.string.result_alert_now),
                resource(R.string.result_advice_general_words),
                resource(R.string.result_reasons_title),
                resource(R.string.reason_bayes_general),
                resource(R.string.result_report_title),
                resource(R.string.result_report_body),
            ),
            spokenLines(result, details = true),
        )
    }

    @Test
    fun `alerta do Naive Bayes com a regra do MB WAY le o motivo do MB WAY`() {
        val result = Analysis.Alert(
            listOf(Signal("mbway-receive", "Forte."), Signal("urgency", "Fraca.")),
            emptySet(),
        )

        assertTrue(resource(R.string.reason_mbway_receive) in spokenLines(result, details = true))
        // A primeira ordem é a do MB WAY, e a voz lê o conselho do MB WAY no lugar do geral.
        assertEquals(
            listOf(
                resource(R.string.result_alert_title),
                resource(R.string.result_alert_now_accept),
                resource(R.string.result_advice_mbway),
            ),
            spokenLines(result, details = true).take(3),
        )
        assertFalse(resource(R.string.result_alert_advice) in spokenLines(result, details = true))
    }

    @Test
    fun `o titulo do resultado e o do cartao`() {
        assertEquals(
            R.string.result_alert_title,
            resultTitle(Analysis.Alert(listOf(Signal("a", "Motivo.")), emptySet())),
        )
        assertEquals(
            R.string.result_no_alert_title,
            resultTitle(Analysis.NoAlert(emptyList(), emptySet())),
        )
        assertEquals(
            R.string.unreadable_empty_title,
            resultTitle(Analysis.Unreadable(UnreadableReason.EMPTY)),
        )
    }

    @Test
    fun `cada linha acaba com pontuacao para a voz fazer pausa`() {
        val text = joinForSpeech(listOf("Cuidado", " Não pague. ", "Porquê:", ""))

        assertEquals("Cuidado. Não pague. Porquê:", text)
    }
}
