package com.theguard.ui.analysis

import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.rules.RuleBook
import com.theguard.readStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertAdviceTest {
    private fun adviceFor(vararg ids: String) = alertAdvice(ids.map { Signal(it, "Motivo.") })

    @Test
    fun `falso familiar manda ligar para o numero guardado e oferece o percurso da familia`() {
        for (id in listOf("new-number", "phone-excuse")) {
            val advice = adviceFor(id, "money")

            assertEquals(id, R.string.result_advice_family, advice.textRes)
            assertTrue(id, advice.offersFamilyCheck)
        }
    }

    @Test
    fun `cada tipo de burla tem o seu conselho`() {
        assertEquals(R.string.result_advice_blackmail, adviceFor("blackmail").textRes)
        assertEquals(R.string.result_advice_remote, adviceFor("remote-access").textRes)
        assertEquals(R.string.result_advice_code, adviceFor("asks-for-code").textRes)
        assertEquals(R.string.result_advice_code, adviceFor("mentions-code").textRes)
    }

    @Test
    fun `a primeira ordem muda com a mensagem, e o link ganha`() {
        fun orders(vararg ids: String, notes: Set<InputNote> = emptySet()) =
            alertOrders(Analysis.Alert(ids.map { Signal(it, "Motivo.") }, notes))

        assertEquals(R.string.result_alert_now, orders("money", "new-number"))
        assertEquals(R.string.result_alert_now, orders())
        assertEquals(R.string.result_alert_now_install, orders("money", "remote-access"))
        assertEquals(R.string.result_alert_now_accept, orders("mbway-receive"))
        assertEquals(R.string.result_alert_now_install, orders("mbway-receive", "remote-access"))
        assertEquals(
            R.string.result_alert_now_link,
            orders("remote-access", "mbway-receive", notes = setOf(InputNote.HAS_LINK)),
        )
    }

    @Test
    fun `sao sempre tres ordens, e as duas ultimas sao as mesmas`() {
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            val texts = readStrings(path)
            fun lines(name: String) = texts.getValue(name).texts.getValue("").split("\\n")
            val usual = lines("result_alert_now")
            assertEquals(3, usual.size)
            for (name in listOf("result_alert_now_link", "result_alert_now_install", "result_alert_now_accept")) {
                assertEquals(name, usual.drop(1), lines(name).drop(1))
            }
        }
    }

    @Test
    fun `so o da familia oferece o botao`() {
        for (id in listOf("blackmail", "remote-access", "asks-for-code", "money")) {
            assertFalse(id, adviceFor(id).offersFamilyCheck)
        }
    }

    @Test
    fun `a familia ganha aos outros, e a chantagem ao codigo`() {
        assertEquals(
            R.string.result_advice_family,
            adviceFor("asks-for-code", "blackmail", "new-number").textRes,
        )
        assertEquals(R.string.result_advice_blackmail, adviceFor("mentions-code", "blackmail").textRes)
        assertEquals(R.string.result_advice_remote, adviceFor("asks-for-code", "remote-access").textRes)
    }

    @Test
    fun `o pedido de MB WAY manda nao aceitar o pedido`() {
        val advice = adviceFor("mbway-receive", "urgency", "money")

        assertEquals(R.string.result_advice_mbway, advice.textRes)
        assertFalse(advice.offersFamilyCheck)
    }

    @Test
    fun `so com o motivo geral diz que a app pode estar enganada`() {
        val advice = alertAdvice(listOf(NaiveBayesDetector.generalReason))

        assertEquals(R.string.result_advice_general_words, advice.textRes)
        assertFalse(advice.offersFamilyCheck)
    }

    @Test
    fun `os conselhos novos so substituem o geral, os outros motivos continuam a ganhar`() {
        assertEquals(R.string.result_advice_family, adviceFor("mbway-receive", "new-number").textRes)
        assertEquals(R.string.result_advice_code, adviceFor("mbway-receive", "asks-for-code").textRes)
        assertEquals(R.string.result_advice_remote, adviceFor("remote-access", "mbway-receive").textRes)
        assertEquals(R.string.result_advice_blackmail, adviceFor("mbway-receive", "blackmail").textRes)
        assertTrue(adviceFor("mbway-receive", "new-number").offersFamilyCheck)
    }

    @Test
    fun `um resultado reposto depois de o Android fechar a app tem o mesmo conselho`() {
        val mbway = RuleBook.rules.first { it.id == "mbway-receive" }
        val urgency = RuleBook.rules.first { it.id == "urgency" }
        val results = listOf(
            Analysis.Alert(
                listOf(Signal(mbway.id, mbway.reason), Signal(urgency.id, urgency.reason)),
                emptySet(),
            ),
            Analysis.Alert(listOf(NaiveBayesDetector.generalReason), emptySet()),
        )

        for (result in results) {
            val restored = loadResult(saveResult(result)) as Analysis.Alert
            assertEquals(alertAdvice(result.signals), alertAdvice(restored.signals))
        }
        assertEquals(R.string.result_advice_mbway, alertAdvice(results[0].signals).textRes)
        assertEquals(R.string.result_advice_general_words, alertAdvice(results[1].signals).textRes)
    }

    @Test
    fun `os textos dos conselhos novos existem nas duas linguas`() {
        val portuguese = readStrings(PORTUGUESE_STRINGS)
        val english = readStrings(ENGLISH_STRINGS)

        for (name in listOf("result_advice_mbway", "result_advice_general_words")) {
            assertTrue(name, portuguese[name]?.texts?.get("").orEmpty().isNotBlank())
            assertTrue(name, english[name]?.texts?.get("").orEmpty().isNotBlank())
        }
        assertEquals(
            "Não aceite o pedido. Para receber dinheiro não tem de aceitar nada.",
            portuguese.getValue("result_advice_mbway").texts.getValue(""),
        )
    }

    @Test
    fun `sem nenhum desses motivos fica o conselho geral`() {
        assertEquals(R.string.result_alert_advice, adviceFor("money", "urgency").textRes)
        // Os motivos do Naive Bayes nunca são de uma regra.
        assertEquals(R.string.result_alert_advice, adviceFor("word:pague").textRes)
        assertEquals(R.string.result_alert_advice, adviceFor().textRes)
    }
}
