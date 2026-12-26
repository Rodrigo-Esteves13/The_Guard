package com.theguard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.util.Locale

/** A tradução inglesa acompanha os textos portugueses: os mesmos nomes e os mesmos espaços. */
class TranslationTest {
    private val portuguese = readStrings(PORTUGUESE_STRINGS)
    private val english = readStrings(ENGLISH_STRINGS)

    // %1$s, %2$d e semelhantes: os espaços que a app preenche.
    private val placeholder = Regex("""%\d+\$[sd]""")

    // Nomes próprios e palavras que se escrevem da mesma forma nas duas línguas.
    private val sameInBothLanguages = setOf("arena_bayes_title", "text_size_normal")

    private fun placeholders(text: String): List<String> =
        placeholder.findAll(text).map { it.value }.sorted().toList()

    @Test
    fun `todos os textos traduziveis estao em ingles e nao ha textos a mais`() {
        val translatable = portuguese.filterValues { it.translatable }.keys

        assertEquals(translatable, english.keys)
    }

    @Test
    fun `cada traducao preenche os mesmos espacos`() {
        for ((name, entry) in english) {
            val original = portuguese.getValue(name)
            assertEquals("$name: quantidades", original.texts.keys, entry.texts.keys)
            for ((quantity, text) in entry.texts) {
                assertEquals(name, placeholders(original.texts.getValue(quantity)), placeholders(text))
            }
        }
    }

    @Test
    fun `so ha espacos numerados e nenhum sinal de percentagem solto`() {
        for ((name, entry) in portuguese.entries + english.entries) {
            for (text in entry.texts.values) {
                assertFalse("$name: $text", "%" in text.replace(placeholder, ""))
            }
        }
    }

    @Test
    fun `nenhum texto ficou por traduzir`() {
        val untranslated = english.filter { (name, entry) ->
            name !in sameInBothLanguages && entry.texts == portuguese.getValue(name).texts
        }

        assertEquals(emptySet<String>(), untranslated.keys)
    }

    @Test
    fun `a voz tem a lingua dos textos`() {
        fun voiceLanguage(strings: Map<String, StringEntry>): String =
            Locale.forLanguageTag(strings.getValue("speech_language").texts.getValue("")).language

        assertEquals("pt", voiceLanguage(portuguese))
        assertEquals("en", voiceLanguage(english))
    }
}
