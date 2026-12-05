package com.theguard.core.bayes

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

    // A mesma definição da regra "has-link" (um teste confirma). Só vê se há uma ligação.
    private val link = Regex("""https?://|www\.|[a-z0-9]\.[a-z]{2,}/""")

    // Endereços que a regra não conta como ligação (sem "http" nem "/", ou de correio): saem
    // inteiros, para o modelo nunca aprender pedaços de domínios.
    private val address = Regex("""@|[a-z0-9-]\.(pt|com|net|org|eu|info|io|ly|example)\b""")

    fun tokens(text: PreparedText): List<String> =
        text.normalized.split(" ").flatMap(::tokensOf)

    /** Um pedaço sem espaços: uma ligação, um endereço (ignorado) ou palavras. */
    private fun tokensOf(chunk: String): List<String> = when {
        link.containsMatchIn(chunk) -> listOf(LINK)
        address.containsMatchIn(chunk) -> emptyList()
        else -> TextPreparer.words(chunk).map { word ->
            if (word.all(Char::isDigit)) NUMBER else word
        }
    }
}
