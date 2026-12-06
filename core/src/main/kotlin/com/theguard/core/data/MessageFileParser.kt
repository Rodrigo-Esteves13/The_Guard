package com.theguard.core.data

import com.theguard.core.model.Label
import com.theguard.core.model.Message

/** Uma mensagem lida e a linha do seu cabeçalho, para os erros poderem apontar para ela. */
data class ParsedMessage(
    val message: Message,
    val source: String,
    val line: Int,
)

data class ParsedFile(
    val messages: List<ParsedMessage>,
    val errors: List<DataError>,
)

/**
 * Lê o conteúdo de um ficheiro de mensagens.
 *
 * Formato: cada mensagem começa por um cabeçalho `### identificador etiqueta [dificil]`.
 * O texto são todas as linhas seguintes, até ao próximo cabeçalho ou ao fim do ficheiro.
 * As mensagens de erro nunca repetem o que está no ficheiro.
 */
object MessageFileParser {
    private const val HEADER_MARK = "###"
    private const val BYTE_ORDER_MARK = "\uFEFF"
    private const val HEADER_EXAMPLE = "### A1-01 burla"

    private val idPattern = Regex("A[0-9]+-[0-9]+")

    // Cardinais seguidos de um identificador fora do sítio: um cabeçalho mal escrito.
    private val brokenHeaderPattern = Regex("""\s*#+\s*[Aa][0-9]+-[0-9]+.*""")

    private val whitespace = Regex("""\s+""")

    // Aceita as palavras com e sem acento.
    private val labels = mapOf(
        "burla" to Label.SCAM,
        "legitima" to Label.LEGITIMATE,
        "legítima" to Label.LEGITIMATE,
    )
    private val hardWords = setOf("dificil", "difícil")

    private data class Header(val id: String, val label: Label, val hard: Boolean)

    fun parse(source: String, content: String): ParsedFile {
        // O Bloco de Notas pode pôr uma marca invisível no início do ficheiro.
        val lines = content.removePrefix(BYTE_ORDER_MARK).lines()
        if (lines.all { it.isBlank() }) {
            return ParsedFile(emptyList(), listOf(DataError(source, null, "ficheiro vazio")))
        }

        val messages = mutableListOf<ParsedMessage>()
        val errors = mutableListOf<DataError>()

        // Posição (a contar do zero) de cada linha que abre uma mensagem.
        val headerIndexes = lines.indices.filter { lines[it].startsWith(HEADER_MARK) }

        // Antes do primeiro cabeçalho só podem existir linhas vazias.
        val firstHeader = headerIndexes.firstOrNull() ?: lines.size
        val strayLine = (0 until firstHeader).firstOrNull { lines[it].isNotBlank() }
        if (strayLine != null) {
            errors += DataError(
                source,
                strayLine + 1,
                "texto antes do primeiro cabeçalho (exemplo de cabeçalho: $HEADER_EXAMPLE)",
            )
        }

        headerIndexes.forEachIndexed { position, start ->
            // A mensagem acaba no próximo cabeçalho ou no fim do ficheiro.
            val end = headerIndexes.getOrElse(position + 1) { lines.size }
            val body = lines.subList(start + 1, end)

            body.forEachIndexed { offset, line ->
                if (brokenHeaderPattern.matches(line)) {
                    errors += DataError(
                        source,
                        start + offset + 2,
                        "cabeçalho mal escrito: tem de começar na primeira coluna com $HEADER_MARK",
                    )
                }
            }

            val header = parseHeader(source, start + 1, lines[start], errors)
            val text = body
                .dropWhile { it.isBlank() }
                .dropLastWhile { it.isBlank() }
                .joinToString("\n")

            if (text.isEmpty()) {
                errors += DataError(source, start + 1, "mensagem sem texto")
            } else if (header != null) {
                val message = Message(header.id, header.label, header.hard, text)
                messages += ParsedMessage(message, source, start + 1)
            }
        }

        return ParsedFile(messages, errors)
    }

    /** Devolve null e acrescenta o motivo a [errors] se o cabeçalho estiver mal formado. */
    private fun parseHeader(
        source: String,
        lineNumber: Int,
        line: String,
        errors: MutableList<DataError>,
    ): Header? {
        fun fail(problem: String): Header? {
            errors += DataError(source, lineNumber, problem)
            return null
        }

        val words = line.removePrefix(HEADER_MARK).trim().split(whitespace)
        if (words.size !in 2..3) {
            return fail(
                "cabeçalho mal formado: esperado identificador, etiqueta e, se for o caso, " +
                    "dificil (exemplo: $HEADER_EXAMPLE)",
            )
        }

        val id = words[0].uppercase()
        if (!idPattern.matches(id)) {
            return fail("identificador inválido: usar o formato A1-01 (autor, hífen, número)")
        }
        val label = labels[words[1].lowercase()]
            ?: return fail("etiqueta desconhecida em $id: usar burla ou legitima")
        val hard = words.size == 3
        if (hard && words[2].lowercase() !in hardWords) {
            return fail("palavra desconhecida em $id: a terceira só pode ser dificil")
        }
        return Header(id, label, hard)
    }
}
