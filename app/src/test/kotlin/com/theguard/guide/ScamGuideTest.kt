package com.theguard.guide

import org.junit.Assert.assertEquals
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
    fun `sem nada guardado comeca no primeiro passo`() {
        val guide = ScamGuide(store)

        assertEquals(ScamStep.STOP, guide.step)
        assertEquals(1, guide.number)
        assertTrue(guide.isFirst)
    }

    @Test
    fun `avancar guarda o passo`() {
        val guide = ScamGuide(store)

        guide.next()

        assertEquals(ScamStep.CALL_BANK, guide.step)
        assertEquals("CALL_BANK", store.saved)
    }

    @Test
    fun `uma instancia nova le o passo guardado`() {
        ScamGuide(store).apply {
            next()
            next()
        }

        val reopened = ScamGuide(store)

        assertEquals(ScamStep.ASK_FOR_HELP, reopened.step)
        assertEquals(3, reopened.number)
    }

    @Test
    fun `voltar atras tambem fica guardado`() {
        val guide = ScamGuide(store)
        guide.next()
        guide.next()

        guide.previous()

        assertEquals(ScamStep.CALL_BANK, ScamGuide(store).step)
    }

    @Test
    fun `voltar atras no primeiro passo fica no primeiro`() {
        val guide = ScamGuide(store)

        guide.previous()

        assertEquals(ScamStep.STOP, guide.step)
    }

    @Test
    fun `avancar no ultimo passo fica no ultimo`() {
        val guide = ScamGuide(store)

        repeat(guide.total + 2) { guide.next() }

        assertTrue(guide.isLast)
        assertEquals(guide.total, guide.number)
    }

    @Test
    fun `recomecar volta ao inicio e apaga o guardado`() {
        val guide = ScamGuide(store)
        guide.next()

        guide.restart()

        assertEquals(ScamStep.STOP, guide.step)
        assertNull(store.saved)
    }

    @Test
    fun `passo guardado desconhecido leva ao inicio`() {
        val guide = ScamGuide(MemoryStore(saved = "PASSO_QUE_JA_NAO_EXISTE"))

        assertEquals(ScamStep.STOP, guide.step)
    }

    @Test
    fun `reload mostra o passo guardado por outra janela`() {
        val first = ScamGuide(store)
        ScamGuide(store).next()

        first.reload()

        assertEquals(ScamStep.CALL_BANK, first.step)
    }
}
