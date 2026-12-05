package com.theguard.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Os valores escritos à mão são os que o Android envia.
private const val SEND = "android.intent.action.SEND"
private const val MAIN = "android.intent.action.MAIN"
private const val PLAIN = "text/plain"
private const val FROM_RECENTS = 0x00100000
private const val NEW_TASK = 0x10000000

class SharedInputTest {
    @Test
    fun `sem acao nao ha partilha`() {
        assertEquals(SharedInput.None, readSharedInput(null, PLAIN, "ola"))
    }

    @Test
    fun `abrir a app pelo icone nao e partilha`() {
        assertEquals(SharedInput.None, readSharedInput(MAIN, null, null))
    }

    @Test
    fun `texto partilhado chega tal como veio`() {
        assertEquals(SharedInput.Text("  Ola \n"), readSharedInput(SEND, PLAIN, "  Ola \n"))
    }

    @Test
    fun `qualquer sequencia de caracteres passa a String`() {
        val text = StringBuilder("ola")

        assertEquals(SharedInput.Text("ola"), readSharedInput(SEND, PLAIN, text))
    }

    @Test
    fun `outro tipo nao e suportado`() {
        assertEquals(SharedInput.Unsupported, readSharedInput(SEND, "image/png", "ola"))
    }

    @Test
    fun `sem tipo nao e suportado`() {
        assertEquals(SharedInput.Unsupported, readSharedInput(SEND, null, "ola"))
    }

    @Test
    fun `sem texto nao e suportado`() {
        assertEquals(SharedInput.Unsupported, readSharedInput(SEND, PLAIN, null))
    }

    @Test
    fun `so espacos nao e suportado`() {
        assertEquals(SharedInput.Unsupported, readSharedInput(SEND, PLAIN, " \n\t "))
    }

    @Test
    fun `partilha que cria a atividade e nova`() {
        assertTrue(isNewShare(recreated = false, intentFlags = 0))
    }

    @Test
    fun `atividade reposta nao repete a partilha`() {
        assertFalse(isNewShare(recreated = true, intentFlags = 0))
    }

    @Test
    fun `abrir pelos recentes nao repete a partilha`() {
        assertFalse(isNewShare(recreated = false, intentFlags = FROM_RECENTS or NEW_TASK))
    }
}
