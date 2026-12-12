package com.theguard.core.text

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageHintTest {
    private fun looksNotPortuguese(raw: String) =
        LanguageHint.looksNotPortuguese(TextPreparer.prepare(raw).words)

    @Test
    fun `mensagem em ingles`() {
        assertTrue(looksNotPortuguese("Hello, your package is waiting. Please confirm the address."))
    }

    @Test
    fun `mensagem em portugues`() {
        assertFalse(looksNotPortuguese("Olá, a sua encomenda está à espera. Confirme a morada."))
    }

    @Test
    fun `portugues com uma palavra inglesa continua portugues`() {
        assertFalse(looksNotPortuguese("Já tem o código para o email? Diga-me por favor, é para hoje."))
    }

    @Test
    fun `mensagem em espanhol`() {
        assertTrue(looksNotPortuguese("Hola, usted tiene un paquete. Necesito su dirección hoy."))
    }

    @Test
    fun `mensagem em frances`() {
        assertTrue(looksNotPortuguese("Bonjour, votre colis est en attente. Veuillez payer les frais."))
    }

    @Test
    fun `portugues com palavras que o espanhol tambem tem continua portugues`() {
        assertFalse(looksNotPortuguese("Que bom, esta semana vou de comboio para casa por Coimbra."))
    }

    @Test
    fun `uma so palavra espanhola ou francesa nao chega`() {
        assertFalse(looksNotPortuguese("Gracias, amigo"))
        assertFalse(looksNotPortuguese("Merci beaucoup"))
    }

    @Test
    fun `sem palavras comuns nao da aviso`() {
        assertFalse(looksNotPortuguese("Obrigado"))
    }
}
