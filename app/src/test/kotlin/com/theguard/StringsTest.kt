package com.theguard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Regras de texto que valem para toda a interface. Os testes da app correm na pasta `app/`.
 * Lê o ficheiro de textos do código-fonte, sem os comentários.
 */
class StringsTest {
    private val strings = File("src/main/res/values/strings.xml").readText(Charsets.UTF_8)
        .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")

    // O nome da app, «O Segurança», não conta: é um nome, não uma promessa.
    private val promise = Regex("""\bsegur[oa]s?\b""", RegexOption.IGNORE_CASE)

    @Test
    fun `nenhum texto diz que uma mensagem e segura`() {
        val found = promise.findAll(strings).map { it.value }.toList()

        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun `nenhum texto tem travessao`() {
        assertTrue("travessão em strings.xml", "—" !in strings && "–" !in strings)
    }
}
