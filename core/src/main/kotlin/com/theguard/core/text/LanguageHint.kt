package com.theguard.core.text

/**
 * Palpite simples sobre a língua: conta palavras muito comuns em português e noutras três
 * línguas (inglês, espanhol e francês). A deteção só foi feita para português, por isso uma
 * mensagem noutra língua merece um aviso.
 *
 * Ficam de fora palavras que existem também em português ("a", "e", "o", "no", "for", "as",
 * "la", "es", "ha"). As palavras já estão em minúsculas e sem acentos ("não" aparece como "nao").
 */
object LanguageHint {
    private val portugueseWords = setOf(
        "que", "de", "nao", "para", "com", "um", "uma", "os", "da", "na", "em", "por",
        "seu", "sua", "voce", "esta", "mais", "ja", "foi", "tem", "pode", "sao", "ola",
    )

    /** O espanhol também usa estas, por isso não servem para as distinguir. */
    private val sharedWithSpanish = setOf("que", "de", "para", "por", "esta")

    private val englishWords = setOf(
        "the", "you", "your", "and", "is", "are", "of", "this", "that", "with", "have",
        "please", "we", "will", "it", "be", "has", "our", "hello", "hi",
    )

    private val spanishWords = setOf(
        "el", "los", "usted", "su", "pero", "muy", "hola", "tiene", "gracias", "dinero",
        "cuenta", "hoy", "ahora", "nuevo", "una", "un", "del", "con", "mi", "y", "necesito",
    )

    private val frenchWords = setOf(
        "le", "les", "vous", "votre", "est", "une", "pour", "avec", "bonjour", "merci",
        "je", "nous", "des", "et", "pas", "mon", "veuillez",
    )

    /**
     * Palavras de espanhol ou francês que é preciso encontrar. São línguas mais parecidas com o
     * português do que o inglês, por isso uma só palavra não chega.
     */
    private const val MIN_ROMANCE_WORDS = 2

    /** Verdadeiro quando há mais palavras comuns de outra língua do que de português. */
    fun looksNotPortuguese(words: List<String>): Boolean {
        val portuguese = words.count { it in portugueseWords }
        val english = words.count { it in englishWords }
        val spanish = words.count { it in spanishWords }
        val french = words.count { it in frenchWords }
        val onlyPortuguese = words.count { it in portugueseWords && it !in sharedWithSpanish }
        return english > portuguese ||
            (spanish >= MIN_ROMANCE_WORDS && spanish > onlyPortuguese) ||
            (french >= MIN_ROMANCE_WORDS && french > portuguese)
    }
}
