package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.detect.Signal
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
    fun `sem nenhum desses motivos fica o conselho geral`() {
        assertEquals(R.string.result_alert_advice, adviceFor("money", "urgency").textRes)
        // Os motivos do Naive Bayes nunca são de uma regra.
        assertEquals(R.string.result_alert_advice, adviceFor("word:pague").textRes)
        assertEquals(R.string.result_alert_advice, adviceFor().textRes)
    }
}
