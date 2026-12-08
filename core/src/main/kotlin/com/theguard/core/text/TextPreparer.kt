package com.theguard.core.text

import java.text.Normalizer
import java.util.Locale

/**
 * O texto de uma mensagem pronto a analisar. As duas abordagens (regras e Naive Bayes)
 * recebem sempre isto, nunca o texto em bruto.
 *
 * @property normalized minúsculas, sem acentos, sem caracteres invisíveis e com os espaços
 * juntos. Mantém a pontuação, os algarismos e símbolos como `€` e `/`.
 * @property words só as palavras (letras e algarismos), pela ordem em que aparecem.
 * @property truncated a mensagem era demasiado longa e só o início foi lido.
 */
data class PreparedText(
    val normalized: String,
    val words: List<String>,
    val truncated: Boolean,
) {
    /** Falso quando a mensagem só tem emoji, símbolos ou algarismos. */
    val hasLetters: Boolean get() = words.any { word -> word.any(Char::isLetter) }
}

/** Transforma o texto colado pela pessoa num [PreparedText]. */
object TextPreparer {
    /** Uma mensagem maior que isto só é lida até aqui. Um SMS tem cerca de 160 caracteres. */
    const val MAX_ANALYZED_CHARS = 5000

    /** O que passa disto nem é limpo: limita o trabalho quando se cola um texto enorme. */
    const val MAX_RAW_CHARS = 10 * MAX_ANALYZED_CHARS

    // Os acentos, depois de separados da letra (forma NFKD), são "marcas" à parte.
    private val accentMarks = Regex("""\p{Mn}+""")

    // Caracteres invisíveis (hífen opcional, espaço de largura zero) que partiriam palavras.
    private val invisible = Regex("""\p{Cf}+""")

    // Inclui os espaços especiais, como o espaço que não parte linha antes de um "€".
    private val whitespace = Regex("""[\s\p{Z}]+""")

    // "nº", "n.º", "n°", "n.o" e "nr" querem dizer "número". Sem isto o "º" passava a "o" e
    // "o meu novo nº" não coincidia com nenhuma expressão das regras.
    private val numberAbbreviation =
        Regex("""(?<![\p{L}\p{N}])[Nn](?:\.?[º°]|\.o(?!\p{L})|[Rr](?!\p{L})\.?)""")

    // Uma palavra é uma sequência de letras (de qualquer alfabeto) ou algarismos.
    private val wordPattern = Regex("""[\p{L}\p{N}]+""")

    fun prepare(raw: String): PreparedText {
        val head = cutAt(raw, MAX_RAW_CHARS)
        // Os espaços juntam-se antes do corte, para não gastarem o limite.
        val cleaned = clean(head)
        val normalizedAll = normalize(cutAt(cleaned, MAX_ANALYZED_CHARS))
        // Alguns caracteres (por exemplo U+FDFA) dão muitas letras ao normalizar: corta-se de
        // novo, para o texto analisado nunca passar do limite.
        val normalized = cutAt(normalizedAll, MAX_ANALYZED_CHARS)
        val truncated = raw.length > MAX_RAW_CHARS || cleaned.length > MAX_ANALYZED_CHARS ||
            normalizedAll.length > MAX_ANALYZED_CHARS
        return PreparedText(normalized, words(normalized), truncated)
    }

    /**
     * Minúsculas, sem acentos e espaços juntos: "Código  URGENTE" passa a "codigo urgente".
     * Letras "decoradas" (negrito matemático, largura total) passam a letras normais.
     * As regras usam a mesma função nas suas expressões, para "código" e "codigo" coincidirem.
     */
    fun normalize(text: String): String =
        clean(
            Normalizer.normalize(text.replace(numberAbbreviation, "numero "), Normalizer.Form.NFKD)
                .replace(accentMarks, "")
                .lowercase(Locale.ROOT),
        )

    private fun clean(text: String): String =
        text.replace(invisible, "").replace(whitespace, " ").trim()

    internal fun words(normalized: String): List<String> =
        wordPattern.findAll(normalized).map { it.value }.toList()

    /**
     * Corta o texto em [limit] caracteres sem partir um emoji ao meio. Em Kotlin, a maior
     * parte dos emoji ocupa dois caracteres; se o corte cair entre os dois, tira-se também o
     * primeiro.
     */
    private fun cutAt(text: String, limit: Int): String {
        if (text.length <= limit) return text
        val cut = text.take(limit)
        return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
    }
}
