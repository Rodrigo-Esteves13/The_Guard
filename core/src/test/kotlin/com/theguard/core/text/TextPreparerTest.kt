package com.theguard.core.text

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextPreparerTest {

    @Test
    fun `tira acentos, passa a minusculas e junta espacos`() {
        val text = TextPreparer.prepare("  Código   URGENTE, não\nresponda  ")

        assertEquals("codigo urgente, nao responda", text.normalized)
        assertEquals(listOf("codigo", "urgente", "nao", "responda"), text.words)
    }

    @Test
    fun `cedilha e til tambem saem`() {
        assertEquals("acao pao", TextPreparer.normalize("Ação PÃO"))
    }

    @Test
    fun `pontuacao, simbolos e emoji nao sao palavras`() {
        val text = TextPreparer.prepare("Pague 150€ já! 😀 mb-way")

        assertEquals(listOf("pague", "150", "ja", "mb", "way"), text.words)
        assertTrue("o símbolo do euro fica no texto normalizado", "150€" in text.normalized)
    }

    @Test
    fun `so emoji nao tem letras`() {
        assertFalse(TextPreparer.prepare("😀🙏").hasLetters)
    }

    @Test
    fun `so algarismos nao tem letras`() {
        assertFalse(TextPreparer.prepare("123 456").hasLetters)
    }

    @Test
    fun `um caractere que cresce ao normalizar nao passa o limite`() {
        // U+FDFA dá quatro palavras árabes (18 caracteres) ao normalizar.
        val text = TextPreparer.prepare("ﷺ".repeat(TextPreparer.MAX_ANALYZED_CHARS))

        assertTrue(text.normalized.length <= TextPreparer.MAX_ANALYZED_CHARS)
        assertTrue(text.truncated)
    }

    @Test
    fun `mensagem curta nao e cortada`() {
        assertFalse(TextPreparer.prepare("olá").truncated)
    }

    @Test
    fun `mensagem muito longa e cortada no limite`() {
        val text = TextPreparer.prepare("a".repeat(TextPreparer.MAX_ANALYZED_CHARS + 1))

        assertTrue(text.truncated)
        assertEquals(TextPreparer.MAX_ANALYZED_CHARS, text.normalized.length)
    }

    @Test
    fun `mensagem exatamente no limite nao e cortada`() {
        assertFalse(TextPreparer.prepare("a".repeat(TextPreparer.MAX_ANALYZED_CHARS)).truncated)
    }

    @Test
    fun `espacos no inicio nao gastam o limite`() {
        val text = TextPreparer.prepare(" ".repeat(TextPreparer.MAX_ANALYZED_CHARS) + "ola")

        assertFalse(text.truncated)
        assertEquals(listOf("ola"), text.words)
    }

    @Test
    fun `o corte nao parte um emoji ao meio`() {
        val emoji = "😀" // ocupa dois caracteres
        val raw = "a".repeat(TextPreparer.MAX_ANALYZED_CHARS - 1) + emoji

        val text = TextPreparer.prepare(raw)

        assertTrue(text.truncated)
        assertEquals(TextPreparer.MAX_ANALYZED_CHARS - 1, text.normalized.length)
        assertFalse(text.normalized.last().isHighSurrogate())
    }

    @Test
    fun `espacos no meio tambem nao gastam o limite`() {
        val raw = "ola" + " ".repeat(TextPreparer.MAX_ANALYZED_CHARS) + "adeus"

        val text = TextPreparer.prepare(raw)

        assertFalse(text.truncated)
        assertEquals(listOf("ola", "adeus"), text.words)
    }

    @Test
    fun `um texto enorme e cortado antes de ser limpo`() {
        val raw = " ".repeat(TextPreparer.MAX_RAW_CHARS) + "ola"

        val text = TextPreparer.prepare(raw)

        assertTrue(text.truncated)
        assertTrue(text.words.isEmpty())
    }

    @Test
    fun `espaco especial antes do euro conta como espaco`() {
        assertEquals("pague 20 €", TextPreparer.normalize("Pague 20 €"))
        assertEquals("20 €", TextPreparer.normalize("20 €"))
    }

    @Test
    fun `caracteres invisiveis nao partem palavras`() {
        assertEquals("bloqueada codigo", TextPreparer.normalize("blo­queada có​digo"))
    }

    @Test
    fun `letras de largura total passam a letras normais`() {
        // "CODIGO" escrito com letras de largura total.
        val fullWidth = "ＣＯＤＩＧＯ"

        assertEquals("codigo", TextPreparer.normalize(fullWidth))
    }
}
