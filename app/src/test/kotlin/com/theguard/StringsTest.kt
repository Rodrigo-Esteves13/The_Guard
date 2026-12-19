package com.theguard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regras de texto que valem para toda a interface, nas duas línguas. */
class StringsTest {
    private fun allTexts(path: String): List<String> =
        readStrings(path).values.flatMap { it.texts.values }

    private val portuguese = allTexts(PORTUGUESE_STRINGS)
    private val english = allTexts(ENGLISH_STRINGS)

    private val ptStrings = readStrings(PORTUGUESE_STRINGS)
    private val enStrings = readStrings(ENGLISH_STRINGS)

    private fun ptText(name: String) = ptStrings.getValue(name).texts.getValue("")
    private fun enText(name: String) = enStrings.getValue(name).texts.getValue("")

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
    fun `os textos sobre guardar mensagens nao prometem que a limpeza tira tudo`() {
        val honest = listOf("consent_removed", "consent_where", "settings_messages_help", "home_privacy_sharing")
        val promise = Regex("""\b(tiramos|sem telefones|we remove|without phone)\b""", RegexOption.IGNORE_CASE)
        for ((path, strings) in listOf(PORTUGUESE_STRINGS to ptStrings, ENGLISH_STRINGS to enStrings)) {
            for (name in honest) {
                val text = strings.getValue(name).texts.getValue("")
                assertFalse("$path, $name: $text", promise.containsMatchIn(text))
            }
        }
        for (name in listOf("consent_removed", "settings_messages_help")) {
            assertTrue(name, "pode escapar" in ptText(name))
            assertTrue(name, "may slip through" in enText(name))
        }
        // Desinstalar sem escolher «Não guardar» deixa as mensagens na base de dados.
        for (name in listOf("consent_where", "settings_messages_help")) {
            assertTrue(name, "desinstalar" in ptText(name))
            assertTrue(name, "uninstall" in enText(name))
        }
    }

    @Test
    fun `os erros de abrir outra app dizem o que fazer a seguir`() {
        val nextStep = mapOf(
            "share_problem" to ("familiar" to "relative"),
            "settings_relative_no_contacts" to ("familiar" to "relative"),
            "helper_problem_no_contacts" to ("familiar" to "relative"),
            "sms_problem" to ("familiar" to "relative"),
            "guide_report_online_problem" to ("Polícia Judiciária" to "Polícia Judiciária"),
        )
        for ((name, words) in nextStep) {
            assertTrue(name, words.first in ptText(name))
            assertTrue(name, words.second in enText(name))
        }
    }

    @Test
    fun `um link chama-se sempre link, porque ligar e telefonar`() {
        val withLigacao = portuguese.filter { Regex("""liga[cç](ão|ões)""", RegexOption.IGNORE_CASE).containsMatchIn(it) }

        assertEquals(emptyList<String>(), withLigacao)
    }

    @Test
    fun `nenhum texto tem travessao`() {
        val withDash = (portuguese + english).filter { "—" in it || "–" in it }

        assertTrue("texto com travessão: $withDash", withDash.isEmpty())
    }
}
