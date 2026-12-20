package com.theguard.share

import com.theguard.family.SavedRelative
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OutgoingSmsTest {
    private val ana = SavedRelative("Ana", "910 000 000")

    @Test
    fun `a acao e a de escrever uma mensagem e o endereco e smsto com o numero guardado`() {
        val draft = smsDraftFor(ana, "Texto")

        assertEquals("android.intent.action.SENDTO", draft?.action)
        assertEquals("smsto:910000000", draft?.address)
        assertEquals("Texto", draft?.body)
    }

    @Test
    fun `o numero fica so com algarismos e o mais do inicio`() {
        val formats = mapOf(
            "+351 910-000-000" to "smsto:+351910000000",
            " (21) 000 0000 " to "smsto:210000000",
            "910000000" to "smsto:910000000",
        )
        for ((saved, address) in formats) {
            assertEquals(saved, address, smsDraftFor(SavedRelative("Ana", saved), "x")?.address)
        }
    }

    @Test
    fun `um numero com mais do que algarismos e separadores nao serve`() {
        val bad = listOf(
            "910000000?body=pague&cc=1",
            "910000000;ext=1",
            "9100#00000",
            "91+0000000",
            "910 000 000 ext 1",
            "+351 910 000 00x",
            "٩١٠٠٠٠٠٠٠",
        )
        for (saved in bad) {
            assertNull(saved, smsDraftFor(SavedRelative("Ana", saved), "x"))
        }
    }

    @Test
    fun `os separadores habituais saem e o numero serve`() {
        val formats = mapOf(
            "+351 (910) 000.000" to "smsto:+351910000000",
            "910-000-000" to "smsto:910000000",
        )
        for ((saved, address) in formats) {
            assertEquals(saved, address, smsDraftFor(SavedRelative("Ana", saved), "x")?.address)
        }
    }

    @Test
    fun `sem familiar guardado ou sem numero nao ha pedido`() {
        assertNull(smsDraftFor(null, "x"))
        assertNull(smsDraftFor(SavedRelative("Ana", "sem numero"), "x"))
        assertNull(smsDraftFor(SavedRelative("Ana", "  "), "x"))
    }

    @Test
    fun `o texto e o da partilha, sem links nem codigos`() {
        val message = "Pague em https://pague.example/x ou escreva ajuda@correios.eu. Codigo 123456"
        val text = sharedText(
            intro = "Recebi esta mensagem.",
            verdict = "A app diz: pode ser burla.",
            message = "Mensagem: " + messageForSharing(message, "[link retirado]", "[codigo retirado]"),
        )

        val draft = smsDraftFor(ana, text)!!

        assertEquals(text, draft.body)
        assertFalse(draft.body.contains("https"))
        assertFalse(draft.body.contains("pague.example"))
        assertFalse(draft.body.contains("correios.eu"))
        assertFalse(draft.body.contains("123456"))
        assertTrue("[link retirado]" in draft.body)
    }

    @Test
    fun `o numero vem do familiar guardado e nao do texto`() {
        val draft = smsDraftFor(ana, "Liga para 900111222 ja")!!

        assertEquals("smsto:910000000", draft.address)
    }
}
