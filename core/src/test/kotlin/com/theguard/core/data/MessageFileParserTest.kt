package com.theguard.core.data

import com.theguard.core.model.Label
import com.theguard.core.model.Message
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Os textos são marcadores sem significado: não são exemplos de mensagens. */
class MessageFileParserTest {
    private fun parse(content: String) = MessageFileParser.parse("A1.txt", content)

    private fun assertSingleError(content: String, line: Int?, fragment: String) {
        val errors = parse(content).errors
        assertEquals(errors.toString(), 1, errors.size)
        assertEquals(line, errors.single().line)
        assertTrue(errors.single().problem, fragment in errors.single().problem)
    }

    @Test
    fun `le identificador, etiqueta, dificil e autor`() {
        val result = parse("### A1-01 burla\nalfa\n\n### A12-02 legitima dificil\nbeta\n")

        assertTrue(result.errors.isEmpty())
        assertEquals(
            listOf(
                Message("A1-01", Label.SCAM, false, "alfa"),
                Message("A12-02", Label.LEGITIMATE, true, "beta"),
            ),
            result.messages.map { it.message },
        )
        assertEquals(listOf("A1", "A12"), result.messages.map { it.message.author })
        assertEquals(listOf(1, 4), result.messages.map { it.line })
    }

    @Test
    fun `guarda virgulas, aspas, varias linhas, linhas vazias interiores e emoji`() {
        val text = "um, dois; \"tres\" 'quatro'\n\n  cinco # seis 😀"

        val result = parse("### A1-01 burla\n\n$text\n\n\n")

        assertEquals(text, result.messages.single().message.text)
    }

    @Test
    fun `aceita mensagem so com emoji`() {
        val result = parse("### A1-01 legitima\n😀😀")

        assertEquals("😀😀", result.messages.single().message.text)
    }

    @Test
    fun `aceita acentos, maiusculas, marca inicial e fins de linha do Windows`() {
        val result = parse("﻿###a1-01  Legítima   DIFÍCIL\r\nalfa\r\nbeta\r\n")

        assertTrue(result.errors.isEmpty())
        assertEquals(
            Message("A1-01", Label.LEGITIMATE, true, "alfa\nbeta"),
            result.messages.single().message,
        )
    }

    @Test
    fun `ficheiro vazio ou so com espacos e erro`() {
        assertSingleError("", null, "vazio")
        assertSingleError("  \n\n\t\n", null, "vazio")
    }

    @Test
    fun `texto antes do primeiro cabecalho e erro`() {
        assertSingleError("\nsolto\n### A1-01 burla\nalfa", 2, "antes do primeiro")
    }

    @Test
    fun `ficheiro sem nenhum cabecalho e erro`() {
        assertSingleError("alfa\nbeta", 1, "antes do primeiro")
    }

    @Test
    fun `cabecalho com palavras a menos ou a mais e erro`() {
        assertSingleError("### A1-01\nalfa", 1, "mal formado")
        assertSingleError("###\nalfa", 1, "mal formado")
        assertSingleError("### A1-01 burla dificil outra\nalfa", 1, "mal formado")
    }

    @Test
    fun `identificador fora do formato e erro`() {
        assertSingleError("### Maria-01 burla\nalfa", 1, "identificador inválido")
        assertSingleError("### A1 burla\nalfa", 1, "identificador inválido")
    }

    @Test
    fun `etiqueta desconhecida e erro`() {
        assertSingleError("### A1-01 spam\nalfa", 1, "etiqueta desconhecida em A1-01")
    }

    @Test
    fun `terceira palavra desconhecida e erro`() {
        assertSingleError("### A1-01 burla facil\nalfa", 1, "palavra desconhecida")
    }

    @Test
    fun `cabecalho sem texto e erro`() {
        assertSingleError("### A1-01 burla\n\n### A1-02 burla\nalfa", 1, "sem texto")
    }

    @Test
    fun `cabecalho com cardinais a menos ou indentado e erro`() {
        assertSingleError("### A1-01 burla\nalfa\n## A1-02 burla\nbeta", 3, "mal escrito")
        assertSingleError("### A1-01 burla\nalfa\n  ### A1-02 burla\nbeta", 3, "mal escrito")
    }

    @Test
    fun `junta todos os erros de uma vez`() {
        val errors = parse("### A1-01 spam\nalfa\n### A1-02 burla\n").errors

        assertEquals(listOf(1, 3), errors.map { it.line })
    }
}
