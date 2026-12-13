package com.theguard.family

import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.readStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Os contactos de apoio do passo "Faça queixa". */
class SupportContactsTest {
    @Test
    fun `o numero escrito no ecra e o que o botao marca, nas duas linguas`() {
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            val hint = readStrings(path).getValue("guide_helpline_hint").texts.getValue("")

            assertEquals(path, INTERNET_SAFE_HELPLINE, hint.filter { it.isDigit() })
        }
    }

    @Test
    fun `o numero so tem algarismos`() {
        assertTrue(INTERNET_SAFE_HELPLINE.all { it.isDigit() })
    }

    @Test
    fun `a queixa na internet abre o portal oficial por https`() {
        assertTrue(ONLINE_COMPLAINT_URL.startsWith("https://"))
        assertTrue(ONLINE_COMPLAINT_URL.contains(".gov.pt/"))
    }
}
