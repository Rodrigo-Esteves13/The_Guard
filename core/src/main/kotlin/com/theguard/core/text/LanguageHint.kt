package com.theguard.core.text

/**
 * Palpite simples sobre a língua: conta palavras muito comuns em português e em inglês.
 * A deteção só foi feita para português, por isso uma mensagem noutra língua merece um aviso.
 *
 * Ficam de fora palavras que existem nas duas línguas ("a", "e", "o", "no", "for", "as").
 * As palavras já estão em minúsculas e sem acentos ("não" aparece como "nao").
 */
object LanguageHint {
    private val portugueseWords = setOf(
        "que", "de", "nao", "para", "com", "um", "uma", "os", "da", "na", "em", "por",
        "seu", "sua", "voce", "esta", "mais", "ja", "foi", "tem", "pode", "sao", "ola",
    )

    private val englishWords = setOf(
        "the", "you", "your", "and", "is", "are", "of", "this", "that", "with", "have",
        "please", "we", "will", "it", "be", "has", "our", "hello", "hi",
    )

    /** Verdadeiro quando há mais palavras comuns de inglês do que de português. */
    fun looksNotPortuguese(words: List<String>): Boolean {
        val portuguese = words.count { it in portugueseWords }
        val english = words.count { it in englishWords }
        return english > portuguese
    }
}
