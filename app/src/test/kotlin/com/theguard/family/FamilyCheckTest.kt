package com.theguard.family

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** A ordem das perguntas de "É mesmo da família?". */
class FamilyCheckTest {
    @Test
    fun `comeca por ligar para o numero antigo`() {
        assertEquals(FamilyCheck.CALL_OLD_NUMBER, FamilyCheck.entries.first())
        assertTrue(FamilyCheck.CALL_OLD_NUMBER.isFirst)
        assertEquals(1, FamilyCheck.entries.count { it.isFirst })
    }

    @Test
    fun `depois de ligar pergunta se a pessoa atendeu`() {
        assertEquals(FamilyCheck.DID_ANSWER, FamilyCheck.CALL_OLD_NUMBER.answer(yes = true))
    }

    @Test
    fun `nao atendeu da o resultado de nao pagar ainda`() {
        assertEquals(FamilyCheck.NO_ANSWER, FamilyCheck.DID_ANSWER.answer(yes = false))
    }

    @Test
    fun `atendeu pergunta se foi mesmo essa pessoa`() {
        assertEquals(FamilyCheck.WAS_THEM, FamilyCheck.DID_ANSWER.answer(yes = true))
    }

    @Test
    fun `se nao foi essa pessoa e burla, se foi a pessoa confirmou`() {
        assertEquals(FamilyCheck.SCAM, FamilyCheck.WAS_THEM.answer(yes = false))
        assertEquals(FamilyCheck.CONFIRMED, FamilyCheck.WAS_THEM.answer(yes = true))
    }

    @Test
    fun `so ha tres resultados e num resultado responder nao muda nada`() {
        val results = FamilyCheck.entries.filter { it.isResult }

        assertEquals(
            listOf(FamilyCheck.NO_ANSWER, FamilyCheck.SCAM, FamilyCheck.CONFIRMED),
            results,
        )
        for (result in results) {
            assertEquals(result, result.answer(yes = true))
            assertEquals(result, result.answer(yes = false))
        }
        assertFalse(FamilyCheck.CALL_OLD_NUMBER.isResult)
    }

    @Test
    fun `voltar recua uma pergunta e no inicio fica no inicio`() {
        assertEquals(FamilyCheck.CALL_OLD_NUMBER, FamilyCheck.CALL_OLD_NUMBER.previous())
        assertEquals(FamilyCheck.CALL_OLD_NUMBER, FamilyCheck.DID_ANSWER.previous())
        assertEquals(FamilyCheck.DID_ANSWER, FamilyCheck.WAS_THEM.previous())
        assertEquals(FamilyCheck.DID_ANSWER, FamilyCheck.NO_ANSWER.previous())
        assertEquals(FamilyCheck.WAS_THEM, FamilyCheck.SCAM.previous())
        assertEquals(FamilyCheck.WAS_THEM, FamilyCheck.CONFIRMED.previous())
    }

    @Test
    fun `voltar depois de responder leva sempre a pergunta respondida`() {
        for (check in FamilyCheck.entries.filter { !it.isResult }) {
            for (yes in listOf(true, false)) {
                val after = check.answer(yes)
                if (after != check) assertEquals("$check, $yes", check, after.previous())
            }
        }
    }
}
