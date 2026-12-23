package com.theguard.family

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedRelativeTest {
    /** Guarda em memória, no lugar das preferências do telemóvel. */
    private class FakeStore : RelativeStore {
        private var saved: SavedRelative? = null
        private var second: SavedRelative? = null

        override fun load(): SavedRelative? = saved

        override fun save(relative: SavedRelative) {
            saved = relative
        }

        override fun forget() {
            saved = null
            second = null
        }

        // Como nas preferências: sem primeira pessoa não há segunda.
        override fun loadSecond(): SavedRelative? = if (saved == null) null else second

        override fun saveSecond(relative: SavedRelative) {
            second = relative
        }

        override fun forgetSecond() {
            second = null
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

    private val rui = PickedContact("Rui (filho)", "910000000")
    private val ana = PickedContact("Ana (vizinha)", "910000001")

    private fun twoPeople() {
        saveRelative(rui, store)
        saveSecondRelative(ana, store)
    }

    @Test
    fun `guarda a segunda pessoa por baixo da primeira`() {
        saveRelative(rui, store)

        assertNull(saveSecondRelative(ana, store))

        assertEquals(SavedRelative("Rui (filho)", "910000000"), store.load())
        assertEquals(SavedRelative("Ana (vizinha)", "910000001"), store.loadSecond())
    }

    @Test
    fun `sem primeira pessoa nao ha segunda`() {
        assertEquals(CallProblem.NO_NUMBER, saveSecondRelative(ana, store))

        assertNull(store.loadSecond())
    }

    @Test
    fun `um contacto sem numero nao e guardado como segunda e a segunda que la estava mantem-se`() {
        twoPeople()

        assertEquals(CallProblem.NO_NUMBER, saveSecondRelative(PickedContact("Zé", null), store))
        assertEquals(CallProblem.NO_NUMBER, saveSecondRelative(null, store))

        assertEquals(SavedRelative("Ana (vizinha)", "910000001"), store.loadSecond())
    }

    @Test
    fun `trocar a segunda pessoa nao mexe na primeira`() {
        twoPeople()

        saveSecondRelative(PickedContact("Eva", "920000000"), store)

        assertEquals(SavedRelative("Rui (filho)", "910000000"), store.load())
        assertEquals(SavedRelative("Eva", "920000000"), store.loadSecond())
    }

    @Test
    fun `trocar a primeira pessoa nao mexe na segunda`() {
        twoPeople()

        saveRelative(PickedContact("Eva", "920000000"), store)

        assertEquals(SavedRelative("Eva", "920000000"), store.load())
        assertEquals(SavedRelative("Ana (vizinha)", "910000001"), store.loadSecond())
    }

    @Test
    fun `apagar a segunda deixa a primeira`() {
        twoPeople()

        store.forgetSecond()

        assertEquals(SavedRelative("Rui (filho)", "910000000"), store.load())
        assertNull(store.loadSecond())
    }

    @Test
    fun `apagar a primeira com uma segunda guardada promove a segunda`() {
        twoPeople()

        forgetFirst(store)

        assertEquals(SavedRelative("Ana (vizinha)", "910000001"), store.load())
        assertNull(store.loadSecond())
    }

    @Test
    fun `apagar a primeira sem segunda nao deixa ninguem`() {
        saveRelative(rui, store)

        forgetFirst(store)

        assertNull(store.load())
        assertNull(store.loadSecond())
    }

    @Test
    fun `a mesma pessoa nao pode ser guardada duas vezes`() {
        saveRelative(rui, store)

        assertEquals(CallProblem.SAME_PERSON, saveSecondRelative(PickedContact("Outro nome", "910 000 000"), store))

        assertNull(store.loadSecond())
    }

    @Test
    fun `a primeira tambem nao pode ficar igual a segunda`() {
        twoPeople()

        assertEquals(CallProblem.SAME_PERSON, saveRelative(PickedContact("Outro nome", "910-000-001"), store))

        assertEquals(SavedRelative("Rui (filho)", "910000000"), store.load())
    }

    @Test
    fun `o mesmo numero com ou sem indicativo e a mesma pessoa`() {
        saveRelative(rui, store)

        for (number in listOf("+351 910 000 000", "00351910000000", "351910000000", "(910) 000.000")) {
            assertEquals(number, CallProblem.SAME_PERSON, saveSecondRelative(PickedContact("Rui", number), store))
        }
        // Outro numero parecido e outra pessoa.
        assertNull(saveSecondRelative(PickedContact("Rui", "910000002"), store))
    }

    @Test
    fun `os numeros comparam-se sem o indicativo e sem separadores`() {
        assertEquals("910000000", comparableNumber("+351 910 000 000"))
        assertEquals("910000000", comparableNumber("910-000-000"))
        // Um numero estrangeiro nao perde digitos.
        assertEquals("447700900123", comparableNumber("+44 7700 900123"))
    }

    @Test
    fun `depois de o Android fechar a app as duas pessoas continuam guardadas`() {
        twoPeople()

        // A app volta a abrir: lê-se tudo outra vez do mesmo armazém.
        assertEquals(SavedRelative("Rui (filho)", "910000000"), store.load())
        assertEquals(SavedRelative("Ana (vizinha)", "910000001"), store.loadSecond())
    }
}
