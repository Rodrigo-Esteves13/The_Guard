package com.theguard.core.bayes

/**
 * Guarda um modelo treinado num ficheiro de texto e lê-o outra vez.
 *
 * A app traz o modelo já treinado, em vez das mensagens de desenvolvimento: assim não leva
 * os textos nem os códigos de quem os escreveu, só quantas vezes cada palavra apareceu.
 *
 * Formato, um valor por linha, separado por tabulação:
 *
 * ```
 * # comentário (linhas começadas por # são ignoradas)
 * burlas<TAB>100
 * legitimas<TAB>100
 * palavra<TAB>vezes nas burlas<TAB>vezes nas legítimas
 * ```
 */
object ModelFile {
    private const val SEPARATOR = "\t"
    private const val COMMENT_MARK = "#"
    private const val BYTE_ORDER_MARK = "﻿"
    private const val SCAM_KEY = "burlas"
    private const val LEGITIMATE_KEY = "legitimas"
    private const val HEADER_LINES = 2
    private const val WORD_FIELDS = 3

    private const val COMMENT =
        "# Contagens do Naive Bayes. Gerado por :core:exportModel; não editar à mão."

    /**
     * O texto do ficheiro. As palavras saem por ordem alfabética: o resultado é sempre igual.
     *
     * @throws IllegalArgumentException se uma palavra não puder ser escrita e lida de volta
     * (vazia, com tabulação, mudança de linha, espaços nas pontas ou começada por `#`).
     */
    fun write(model: NaiveBayesModel): String = buildString {
        appendLine(COMMENT)
        appendLine(SCAM_KEY + SEPARATOR + model.scam.messages)
        appendLine(LEGITIMATE_KEY + SEPARATOR + model.legitimate.messages)
        for (word in model.vocabulary.sorted()) {
            require(isWritable(word)) { "a palavra «$word» não cabe no ficheiro" }
            appendLine(
                listOf(word, model.scam.count(word), model.legitimate.count(word))
                    .joinToString(SEPARATOR),
            )
        }
    }

    /**
     * Lê o texto de um ficheiro.
     *
     * @throws IllegalArgumentException se o ficheiro estiver mal formado, com a linha em causa.
     */
    fun read(text: String): NaiveBayesModel {
        val lines = text.removePrefix(BYTE_ORDER_MARK).lines()
            .withIndex()
            .filter { (_, line) -> line.isNotBlank() && !line.startsWith(COMMENT_MARK) }
            .map { (index, line) -> index + 1 to line }
        require(lines.isNotEmpty()) { "o ficheiro está vazio" }

        val scamMessages = header(lines.getOrNull(0), SCAM_KEY)
        val legitimateMessages = header(lines.getOrNull(1), LEGITIMATE_KEY)
        require(lines.size > HEADER_LINES) { "o ficheiro não tem palavras" }

        val scam = mutableMapOf<String, Int>()
        val legitimate = mutableMapOf<String, Int>()
        val seen = mutableSetOf<String>()
        var scamTotal = 0L
        var legitimateTotal = 0L
        for ((number, line) in lines.drop(HEADER_LINES)) {
            val fields = line.split(SEPARATOR)
            require(fields.size == WORD_FIELDS) {
                "linha $number: esperava a palavra e duas contagens"
            }
            val word = fields[0]
            require(isWritable(word)) { "linha $number: palavra inválida" }
            require(seen.add(word)) { "linha $number: palavra repetida" }

            val inScams = count(fields[1], number)
            val inLegitimate = count(fields[2], number)
            require(inScams + inLegitimate > 0) { "linha $number: a palavra nunca aparece" }
            scamTotal += inScams
            legitimateTotal += inLegitimate
            // O modelo soma as palavras de cada lado em Int: um total maior estoiraria sem aviso.
            require(scamTotal <= Int.MAX_VALUE && legitimateTotal <= Int.MAX_VALUE) {
                "linha $number: as contagens somam mais do que o modelo aceita"
            }
            if (inScams > 0) scam[word] = inScams
            if (inLegitimate > 0) legitimate[word] = inLegitimate
        }
        return NaiveBayesModel(
            scam = ClassCounts(scamMessages, scam),
            legitimate = ClassCounts(legitimateMessages, legitimate),
        )
    }

    private fun isWritable(word: String): Boolean =
        word.isNotEmpty() &&
            word == word.trim() &&
            !word.startsWith(COMMENT_MARK) &&
            word.none { it == '\t' || it == '\n' || it == '\r' }

    private fun header(line: Pair<Int, String>?, key: String): Int {
        require(line != null) { "o ficheiro não tem a linha «$key»" }
        val (number, text) = line
        val fields = text.split(SEPARATOR)
        require(fields.size == 2 && fields[0] == key) { "linha $number: esperava «$key»" }
        val messages = count(fields[1], number)
        require(messages > 0) { "linha $number: tem de haver pelo menos uma mensagem" }
        return messages
    }

    private fun count(text: String, lineNumber: Int): Int {
        val value = text.toIntOrNull()
        require(value != null && value >= 0) { "linha $lineNumber: «$text» não é uma contagem" }
        return value
    }
}
