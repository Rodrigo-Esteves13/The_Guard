package com.theguard.scams

import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.readStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A lista "Burlas que andam por aí": completa nas duas línguas e sem nada que se possa carregar. */
class KnownScamsTest {
    private val portuguese = readStrings(PORTUGUESE_STRINGS)
    private val english = readStrings(ENGLISH_STRINGS)

    // Do número do texto ao seu nome no strings.xml.
    private val names: Map<Int, String> =
        R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private fun fields(scam: KnownScam) =
        listOf(scam.name, scam.appears, scam.example, scam.sign, scam.action).map { names.getValue(it) }

    // Os textos do ecrã: os da lista e os do próprio ecrã.
    private val screenTexts: List<Pair<String, String>> =
        listOf(portuguese, english).flatMap { strings ->
            strings.filterKeys { it.startsWith("scam_") || it.startsWith("scams_") }
                .map { (name, entry) -> name to entry.texts.getValue("") }
        }

    @Test
    fun `ha entre 6 e 8 tipos, cada um com um nome unico`() {
        assertTrue(KnownScams.all.size in 6..8)
        assertEquals(KnownScams.all.size, KnownScams.all.map { it.id }.toSet().size)
        assertEquals(KnownScams.all.size, KnownScams.all.map { it.name }.toSet().size)
    }

    @Test
    fun `todos os campos de cada tipo estao preenchidos em portugues e em ingles`() {
        for (scam in KnownScams.all) {
            for (name in fields(scam)) {
                for ((language, strings) in listOf("pt" to portuguese, "en" to english)) {
                    val text = strings[name]?.texts?.get("")
                    assertTrue("$language, ${scam.id}, $name", !text.isNullOrBlank())
                }
            }
        }
    }

    @Test
    fun `o exemplo vem entre aspas e e uma frase curta`() {
        for (scam in KnownScams.all) {
            val pt = portuguese.getValue(names.getValue(scam.example)).texts.getValue("")
            assertTrue(scam.id, pt.startsWith("«") && pt.endsWith("»"))
            assertTrue("${scam.id}: ${pt.length}", pt.length <= 140)
        }
    }

    @Test
    fun `nenhum texto tem link, endereco, numero comprido nem seguro`() {
        val link = Regex("""http|www\.|@|\b\w+\.(pt|com|org|gov|net)\b""", RegexOption.IGNORE_CASE)
        // Nove algarismos ou mais, mesmo com espaços ou pontos pelo meio.
        val longNumber = Regex("""(\d[ .-]?){9,}""")
        val promise = Regex("""\b(seguro|segura|safe|secure)\b""", RegexOption.IGNORE_CASE)
        assertTrue(screenTexts.isNotEmpty())
        for ((name, text) in screenTexts) {
            assertTrue("$name: $text", !link.containsMatchIn(text))
            assertTrue("$name: $text", !longNumber.containsMatchIn(text))
            assertTrue("$name: $text", !promise.containsMatchIn(text))
            // Sem emojis nem travessões.
            assertTrue("$name: $text", text.none { it.isSurrogate() })
            assertTrue("$name: $text", "—" !in text && "–" !in text)
        }
    }

    @Test
    fun `cada tipo diz o que fazer sem pedir para instalar, dar codigos ou seguir um link`() {
        val bad = Regex("""\b(instale|envie os códigos|carregue no link|clique)\b""", RegexOption.IGNORE_CASE)
        for (scam in KnownScams.all) {
            val text = portuguese.getValue(names.getValue(scam.action)).texts.getValue("")
            // A frase de "o que fazer" só pode dizer "não instale", "não carregue no link".
            for (match in bad.findAll(text)) {
                val before = text.substring(0, match.range.first).takeLast(5).lowercase()
                assertTrue("${scam.id}: $text", "não " in before)
            }
        }
    }
}
