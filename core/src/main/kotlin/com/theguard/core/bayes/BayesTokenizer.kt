package com.theguard.core.bayes

import com.theguard.core.text.Links
import com.theguard.core.text.PreparedText
import com.theguard.core.text.TextPreparer

/**
 * As "palavras" que o Naive Bayes conta numa mensagem: as palavras normais e duas marcas.
 *
 * Cada ligação inteira vira [LINK]: o modelo sabe que existe uma ligação sem nunca aprender o
 * endereço. Cada número vira [NUMBER]: não aprende valores nem referências concretas.
 */
object BayesTokenizer {
    // Com sinais "<" e ">", que uma palavra de uma mensagem nunca tem.
    const val LINK = "<ligacao>"
    const val NUMBER = "<numero>"

    // O que não é um link para [Links] mas parece um endereço (por exemplo, de correio): sai
    // inteiro, para o modelo nunca aprender pedaços de domínios.
    private val address = Regex("""@|[a-z0-9-]\.(pt|com|net|org|eu|info|io|ly|example)\b""")

    fun tokens(text: PreparedText): List<String> =
        text.normalized.split(" ").flatMap(::tokensOf)

    /** Um pedaço sem espaços: uma ligação, um endereço (ignorado) ou palavras. */
    private fun tokensOf(chunk: String): List<String> = when {
        // A mesma definição da regra "has-link" e do aviso do ecrã.
        Links.present(chunk) -> listOf(LINK)
        address.containsMatchIn(chunk) -> emptyList()
        else -> TextPreparer.words(chunk).map { word ->
            if (word.all(Char::isDigit)) NUMBER else word
        }
    }
}
