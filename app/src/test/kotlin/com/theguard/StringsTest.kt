package com.theguard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regras de texto que valem para toda a interface, nas duas línguas. */
class StringsTest {
    private fun allTexts(path: String): List<String> =
        readStrings(path).values.flatMap { it.texts.values }

    private val portuguese = allTexts(PORTUGUESE_STRINGS)
    private val english = allTexts(ENGLISH_STRINGS)

    // O nome da app, «O Segurança», não conta: é um nome, não uma promessa.
    private val portuguesePromise = Regex("""\bsegur[oa]s?\b""", RegexOption.IGNORE_CASE)
    private val englishPromise = Regex(
        """\b(safe|safer|safely|secure|secured|trusted|harmless|risk-free|no risk)\b""",
        RegexOption.IGNORE_CASE,
    )

    // Nomes verdadeiros de serviços de apoio, que não são a app a prometer nada.
    private val properNames = listOf("Linha Internet Segura")

    private fun found(texts: List<String>, promise: Regex): List<String> =
        texts.filter { text ->
            promise.containsMatchIn(properNames.fold(text) { rest, name -> rest.replace(name, "") })
        }

    @Test
    fun `nenhum texto diz que uma mensagem e segura`() {
        assertEquals(emptyList<String>(), found(portuguese, portuguesePromise))
        assertEquals(emptyList<String>(), found(english, englishPromise))
    }

    @Test
    fun `nenhum texto tem travessao`() {
        val withDash = (portuguese + english).filter { "—" in it || "–" in it }

        assertTrue("texto com travessão: $withDash", withDash.isEmpty())
    }
}
