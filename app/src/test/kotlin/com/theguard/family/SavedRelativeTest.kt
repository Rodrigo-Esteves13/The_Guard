package com.theguard.family

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedRelativeTest {
    /** Guarda em memória, no lugar das preferências do telemóvel. */
    private class FakeStore : RelativeStore {
        private var saved: SavedRelative? = null

        override fun load(): SavedRelative? = saved

        override fun save(relative: SavedRelative) {
            saved = relative
        }

        override fun forget() {
            saved = null
        }
    }

    private val store = FakeStore()

    @Test
    fun `guarda o nome e o numero do contacto escolhido`() {
        assertNull(saveRelative(PickedContact(" Ana ", " 900 000 000 "), store))

        assertEquals(SavedRelative("Ana", "900 000 000"), store.load())
    }

    @Test
    fun `um contacto sem nome fica com o numero no lugar do nome`() {
        listOf(null, "", "   ").forEach { name ->
            assertNull(saveRelative(PickedContact(name, "900000000"), store))

            assertEquals(SavedRelative("900000000", "900000000"), store.load())
        }
    }

    @Test
    fun `um contacto sem numero nao e guardado`() {
        listOf(null, "", "   ", "sem numero").forEach { number ->
            assertEquals(CallProblem.NO_NUMBER, saveRelative(PickedContact("Ana", number), store))
        }

        assertNull(store.load())
    }

    @Test
    fun `um contacto sem numero nao apaga o familiar que ja estava`() {
        saveRelative(PickedContact("Ana", "900000000"), store)

        saveRelative(PickedContact("Rui", null), store)

        assertEquals(SavedRelative("Ana", "900000000"), store.load())
    }

    @Test
    fun `um contacto que nao se consegue ler da o mesmo erro`() {
        assertEquals(CallProblem.NO_NUMBER, saveRelative(null, store))

        assertNull(store.load())
    }

    @Test
    fun `trocar o familiar guardado pergunta primeiro e nao abre os contactos`() {
        var asked = 0
        var picked = 0

        startChange(SavedRelative("Ana", "900000000"), confirm = { asked++ }, pick = { picked++ })

        assertEquals(1, asked)
        assertEquals(0, picked)
    }

    @Test
    fun `sem familiar guardado escolher vai direto aos contactos`() {
        var asked = 0
        var picked = 0

        startChange(null, confirm = { asked++ }, pick = { picked++ })

        assertEquals(0, asked)
        assertEquals(1, picked)
    }

    @Test
    fun `escolher outro troca o familiar`() {
        saveRelative(PickedContact("Ana", "900000000"), store)

        saveRelative(PickedContact("Rui", "910000000"), store)

        assertEquals(SavedRelative("Rui", "910000000"), store.load())
    }
}
