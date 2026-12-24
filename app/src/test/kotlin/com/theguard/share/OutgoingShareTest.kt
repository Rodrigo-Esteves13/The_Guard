package com.theguard.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OutgoingShareTest {
    private val removed = "[link retirado]"
    private val code = "[código retirado]"

    @Test
    fun `os links saem da mensagem`() {
        val shared = messageForSharing(
            "Pague em https://exemplo-inventado.com/pagar ou em www.outro-exemplo.pt hoje.",
            removed,
            code,
        )

        assertEquals("Pague em $removed ou em $removed hoje.", shared)
    }

    @Test
    fun `mensagem sem links fica igual, sem espacos a volta`() {
        assertEquals("Olá, sou eu.", messageForSharing("  Olá, sou eu.\n", removed, code))
    }

    @Test
    fun `mensagem comprida e cortada e diz que foi cortada`() {
        val shared = messageForSharing("a".repeat(SHARED_MESSAGE_MAX_CHARS * 2), removed, code)

        assertTrue(shared.endsWith("..."))
        assertEquals(SHARED_MESSAGE_MAX_CHARS + "...".length, shared.length)
    }

    @Test
    fun `o corte nao parte um emoji ao meio`() {
        // O emoji ocupa dois caracteres e começa no último lugar que cabe.
        val text = "a".repeat(SHARED_MESSAGE_MAX_CHARS - 1) + "😀" + "fim"

        val shared = messageForSharing(text, removed, code)

        assertFalse(shared.removeSuffix("...").last().isHighSurrogate())
    }

    @Test
    fun `um link no fim de uma mensagem comprida nao fica a meio`() {
        val text = "a ".repeat(SHARED_MESSAGE_MAX_CHARS / 2 - 2) + "https://exemplo-inventado.com/x"

        val shared = messageForSharing(text, removed, code)

        assertFalse(shared.contains("exemplo-inventado"))
    }

    @Test
    fun `emails e enderecos que a app nao reconhece como link tambem saem`() {
        val shared = messageForSharing(
            "Escreva para apoio@exemplo-inventado.pt ou abra correios.eu.",
            removed,
            code,
        )

        assertEquals("Escreva para $removed ou abra $removed.", shared)
    }

    @Test
    fun `um codigo sai e o telefone fica`() {
        val shared = messageForSharing("O seu código é 483-920. Ligue 912 000 000.", removed, code)

        assertEquals("O seu código é $code. Ligue 912 000 000.", shared)
    }

    @Test(timeout = 5_000)
    fun `uma palavra enorme nao bloqueia a partilha`() {
        val shared = messageForSharing("a".repeat(50_000), removed, code)

        assertEquals(SHARED_MESSAGE_MAX_CHARS + "...".length, shared.length)
    }

    @Test
    fun `o texto junta o pedido, o veredito e a mensagem em paragrafos`() {
        assertEquals(
            "Pedido.\n\nVeredito.\n\nMensagem.",
            sharedText("Pedido.", "Veredito.", "Mensagem."),
        )
    }
}
