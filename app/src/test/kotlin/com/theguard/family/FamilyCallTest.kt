package com.theguard.family

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FamilyCallTest {
    private val dialled = mutableListOf<String?>()
    private val dialer: (String?) -> Boolean = { number ->
        dialled += number
        true
    }
    private val noDialer: (String?) -> Boolean = { false }

    @Test
    fun `com contactos nao abre o marcador antes de escolher`() {
        assertNull(startFamilyCall(openContacts = { true }, openDialer = dialer))

        assertEquals(emptyList<String?>(), dialled)
    }

    @Test
    fun `sem aplicacao de contactos abre o marcador vazio`() {
        assertNull(startFamilyCall(openContacts = { false }, openDialer = dialer))

        assertEquals(listOf<String?>(null), dialled)
    }

    @Test
    fun `sem contactos nem telefone explica o problema`() {
        val problem = startFamilyCall(openContacts = { false }, openDialer = noDialer)

        assertEquals(CallProblem.NO_PHONE_APP, problem)
    }

    @Test
    fun `abre o marcador com o numero escolhido`() {
        assertNull(dialContact("  900 000 000 ", dialer))

        assertEquals(listOf<String?>("900 000 000"), dialled)
    }

    @Test
    fun `contacto sem numero nao abre nada`() {
        listOf(null, "", "   ", "sem numero").forEach { number ->
            assertEquals(CallProblem.NO_NUMBER, dialContact(number, dialer))
        }

        assertEquals(emptyList<String?>(), dialled)
    }

    @Test
    fun `numero escolhido sem telefone explica o problema`() {
        assertEquals(CallProblem.NO_PHONE_APP, dialContact("900000000", noDialer))
    }
}
