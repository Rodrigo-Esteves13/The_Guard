package com.theguard.core.rules

import com.theguard.core.rules.Matcher.AllOf
import com.theguard.core.rules.Matcher.AnyOf
import com.theguard.core.rules.Matcher.AnyPhrase
import com.theguard.core.rules.Matcher.Pattern
import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatcherTest {
    private fun Matcher.matches(raw: String) = matches(TextPreparer.prepare(raw))

    @Test
    fun `expressao encontrada ignora maiusculas e acentos dos dois lados`() {
        assertTrue(AnyPhrase("código").matches("Envie o CODIGO"))
        assertTrue(AnyPhrase("codigo").matches("Envie o código"))
    }

    @Test
    fun `so apanha palavras inteiras`() {
        assertFalse(AnyPhrase("pin").matches("O senhor Pinto ligou"))
    }

    @Test
    fun `asterisco aceita o inicio da palavra`() {
        val matcher = AnyPhrase("transfer*")

        assertTrue(matcher.matches("Faça a transferência hoje"))
        assertTrue(matcher.matches("Pode transferir?"))
        assertFalse(matcher.matches("Vou fazer a trans"))
    }

    @Test
    fun `expressao de varias palavras tem de estar seguida`() {
        val matcher = AnyPhrase("novo numero")

        assertTrue(matcher.matches("Mãe, este é o meu novo número."))
        assertFalse(matcher.matches("O número dele é novo"))
    }

    @Test
    fun `pontuacao entre as palavras nao atrapalha`() {
        assertTrue(AnyPhrase("mb way").matches("Pague por MB-WAY"))
    }

    @Test
    fun `basta uma das expressoes`() {
        val matcher = AnyPhrase("urgente", "hoje mesmo")

        assertTrue(matcher.matches("Tem de ser hoje mesmo"))
        assertFalse(matcher.matches("Quando puder"))
    }

    @Test
    fun `padrao procura no texto normalizado`() {
        val euros = Pattern("""\d+ ?(€|euros?)""")

        assertTrue(euros.matches("Envie 150€"))
        assertTrue(euros.matches("São 20 EUROS"))
        assertFalse(euros.matches("Chego às 20 horas"))
    }

    @Test
    fun `basta uma das partes`() {
        val matcher = AnyOf(Pattern("""\d ?€"""), AnyPhrase("transfer*"))

        assertTrue(matcher.matches("São 20€"))
        assertTrue(matcher.matches("Faça a transferência"))
        assertFalse(matcher.matches("Até logo"))
    }

    @Test
    fun `todas as partes tem de aparecer`() {
        val matcher = AllOf(AnyPhrase("novo numero"), AnyPhrase("dinheiro"))

        assertTrue(matcher.matches("Dinheiro para hoje, é o meu novo número"))
        assertFalse(matcher.matches("Este é o meu novo número"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `expressao sem palavras e um erro`() {
        AnyPhrase("!!!")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `expressao com um simbolo e um erro`() {
        AnyPhrase("20€")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `asterisco no inicio e um erro`() {
        AnyPhrase("*transfer")
    }

    @Test
    fun `expressao com hifen e aceite`() {
        assertTrue(AnyPhrase("mb-way").matches("Pague por MB WAY"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `lista sem expressoes e um erro`() {
        AnyPhrase()
    }
}
