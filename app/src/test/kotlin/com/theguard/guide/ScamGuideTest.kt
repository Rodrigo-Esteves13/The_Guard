package com.theguard.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class MemoryStore(var saved: String? = null) : ProgressStore {
    override fun load(): String? = saved

    override fun save(step: String?) {
        saved = step
    }
}

class ScamGuideTest {
    private val store = MemoryStore()

    @Test
    fun `quem pagou ve estes passos e nao outros`() {
        assertEquals(
            listOf(
                ScamStep.STOP, ScamStep.CALL_BANK, ScamStep.ASK_FOR_HELP,
                ScamStep.KEEP_EVIDENCE, ScamStep.REPORT, ScamStep.SECOND_SCAM,
            ),
            Situation.PAID.steps,
        )
    }

    @Test
    fun `sem nada guardado comeca pela pergunta`() {
        val guide = ScamGuide(store)

        assertTrue(guide.asksSituation)
        assertTrue(guide.isFirst)
        assertFalse(guide.isLast)
    }

    @Test
    fun `escolher a situacao mostra o primeiro passo dela e guarda`() {
        val guide = ScamGuide(store)

        guide.choose(Situation.PAID)

        assertFalse(guide.asksSituation)
        assertFalse(guide.isFirst)
        assertEquals(ScamStep.STOP, guide.step)
        assertEquals(1, guide.number)
        assertEquals(6, guide.total)
        assertEquals("PAID:STOP", store.saved)
    }

    @Test
    fun `cada situacao mostra so os seus passos, pela ordem do guia`() {
        for (situation in Situation.entries) {
            val guide = ScamGuide(MemoryStore())
            guide.choose(situation)
            val seen = mutableListOf(guide.step)
            while (!guide.isLast) {
                guide.next()
                seen += guide.step
            }

            assertEquals(situation.name, situation.steps, seen)
            assertEquals(situation.name, seen.sortedBy { it.ordinal }, seen)
            assertEquals(situation.name, seen.size, guide.total)
            assertEquals(situation.name, guide.total, guide.number)
        }
    }

    @Test
    fun `as situacoes tem os passos combinados`() {
        assertEquals(6, Situation.PAID.steps.size)
        assertEquals(7, Situation.GAVE_DATA.steps.size)
        assertEquals(5, Situation.ONLY_REPLIED.steps.size)
        assertEquals(ScamStep.entries, Situation.OTHER.steps)
        // Só respondeu: não há banco a avisar.
        assertFalse(ScamStep.CALL_BANK in Situation.ONLY_REPLIED.steps)
        assertTrue(ScamStep.CHANGE_PASSWORDS in Situation.GAVE_DATA.steps)
    }

    @Test
    fun `saltar passos da situacao conta os numeros dentro dela`() {
        val guide = ScamGuide(store)
        guide.choose(Situation.ONLY_REPLIED)

        guide.next()

        // Em ONLY_REPLIED o segundo passo é pedir ajuda: não há banco.
        assertEquals(ScamStep.ASK_FOR_HELP, guide.step)
        assertEquals(2, guide.number)
        assertEquals("ONLY_REPLIED:ASK_FOR_HELP", store.saved)
    }

    @Test
    fun `uma instancia nova le a situacao e o passo guardados`() {
        ScamGuide(store).apply {
            choose(Situation.GAVE_DATA)
            next()
            next()
        }

        val reopened = ScamGuide(store)

        assertEquals(ScamStep.ASK_FOR_HELP, reopened.step)
        assertEquals(3, reopened.number)
        assertEquals(7, reopened.total)
    }

    @Test
    fun `voltar atras tambem fica guardado`() {
        val guide = ScamGuide(store)
        guide.choose(Situation.PAID)
        guide.next()
        guide.next()

        guide.previous()

        assertEquals(ScamStep.CALL_BANK, ScamGuide(store).step)
    }

    @Test
    fun `voltar atras no primeiro passo volta a pergunta`() {
        val guide = ScamGuide(store)
        guide.choose(Situation.PAID)

        guide.previous()

        assertTrue(guide.asksSituation)
        assertTrue(guide.isFirst)
        assertNull(store.saved)
    }

    @Test
    fun `na pergunta avancar e recuar nao fazem nada`() {
        val guide = ScamGuide(store)

        guide.next()
        guide.previous()

        assertTrue(guide.asksSituation)
        assertNull(store.saved)
    }

    @Test
    fun `avancar no ultimo passo fica no ultimo`() {
        val guide = ScamGuide(store)
        guide.choose(Situation.OTHER)

        repeat(guide.total + 2) { guide.next() }

        assertTrue(guide.isLast)
        assertEquals(guide.total, guide.number)
    }

    @Test
    fun `recomecar volta a pergunta e apaga o guardado`() {
        val guide = ScamGuide(store)
        guide.choose(Situation.PAID)
        guide.next()

        guide.restart()

        assertTrue(guide.asksSituation)
        assertNull(store.saved)
    }

    @Test
    fun `um passo guardado pela versao antiga vale como situacao OTHER`() {
        val guide = ScamGuide(MemoryStore(saved = "CHECK_DEVICE"))

        assertFalse(guide.asksSituation)
        assertEquals(ScamStep.CHECK_DEVICE, guide.step)
        assertEquals(4, guide.number)
        assertEquals(ScamStep.entries.size, guide.total)
    }

    @Test
    fun `valor guardado desconhecido leva a pergunta`() {
        val unknown = listOf(
            "PASSO_QUE_JA_NAO_EXISTE",
            "SITUACAO_NOVA:STOP",
            "PAID:PASSO_NOVO",
            "A:B:STOP",
            "",
            // Passo que não é desta situação.
            "ONLY_REPLIED:CALL_BANK",
        )
        for (saved in unknown) {
            assertTrue(saved, ScamGuide(MemoryStore(saved = saved)).asksSituation)
        }
    }

    @Test
    fun `reload mostra o passo guardado por outra janela`() {
        val first = ScamGuide(store)
        ScamGuide(store).apply {
            choose(Situation.PAID)
            next()
        }

        first.reload()

        assertEquals(ScamStep.CALL_BANK, first.step)
        assertFalse(first.asksSituation)
    }
}
