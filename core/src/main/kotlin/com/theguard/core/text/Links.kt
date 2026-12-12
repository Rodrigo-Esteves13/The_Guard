package com.theguard.core.text

/**
 * Reconhece que há um endereço da internet no texto. Só vê que existe: nunca o abre, lê nem
 * avalia.
 *
 * É a única definição de "link" da app: usam-na a regra "has-link", o Naive Bayes, o aviso do
 * ecrã e a limpeza antes de guardar. Assim o ecrã nunca diz "Tem um link" sem a pontuação o
 * contar, e o contrário.
 *
 * Ainda escapam: uma terminação que não está na lista sem "/" a seguir ("exemplo.portal"),
 * "nome.eu" sem hífen nem algarismo ("correios.eu") ou acabado em pronome ("compra-me.eu"), e
 * endereços disfarçados ("exemplo . com", "exemplo[.]com", "exemplo ponto com"). E há avisos a
 * mais: "segunda-feira.De manhã", escrito sem espaço, parece um link.
 */
object Links {
    // Terminações comuns, para apanhar um endereço sem "http", "www" nem "/". Ficam de fora "eu",
    // "me", "de" e "es": são palavras, e "Olá.Eu sou a neta", escrito sem espaço, não é um link.
    // Também ficam de fora "ca" e "ai", porque "Vem.Cá" sem acento dá "vem.ca".
    private const val ENDINGS = "com|pt|net|org|info|biz|io|ly|co|app|xyz|top|online|site|shop|" +
        "click|link|live|icu|cc|vip|cfd|sbs|buzz|ru|br|fr|uk|tk|store|ws|pw|gq|cf|ga|ch|nl|tv|" +
        "website|space|fun|win|bid|loan"

    // As terminações que também são palavras. Um endereço com elas só conta se o nome tiver um
    // hífen ("ctt-entregas.eu") ou um algarismo depois de uma letra ("ctt24.eu").
    private const val WORD_ENDINGS = "eu|me|de|es"

    // Pronomes que se escrevem depois de um hífen: "Liga-me.De manhã" é uma frase, não um link.
    private const val PRONOUNS = "me|te|se|lhe|lhes|nos|vos|o|a|os|as|lo|la|los|las|no|na|nas"

    // O começo de um nome: no início de uma palavra, nunca a seguir a "@", a um ponto ou a um
    // hífen. Assim um email ("nome@sitio.pt") não é um link, e o trabalho cresce a direito com o
    // tamanho do texto.
    private const val START = """(?<![@\p{L}\p{N}.-])"""
    private const val NAME = """[\p{L}\p{N}][\p{L}\p{N}.-]*"""

    // Depois da terminação não pode vir uma letra, um algarismo, "@" nem hífen.
    private const val END = """(?![\p{L}\p{N}@-])"""

    // O nome tem um hífen, ou começa por uma letra e tem um algarismo. Os "*+" não voltam atrás,
    // para a verificação não empatar num texto comprido.
    private const val HYPHEN_OR_DIGIT = """(?=[\p{L}\p{N}.]*+-|\p{L}[\p{L}.]*+\p{N})"""

    // Um endereço é uma de três formas:
    // 1. começa por "http://" ou "www.";
    // 2. "nome.terminacao" ou "nome.xx/";
    // 3. "nome.eu" (ou "me", "de", "es") com hífen ou algarismo no nome e sem pronome no fim.
    // Antes do último ponto não pode haver outro ponto nem hífen, para as reticências
    // ("olha...top") não contarem.
    val pattern = Regex(
        """(?:https?://|www\.)\S*""" +
            """|$START$NAME(?:(?<![.-])\.(?:$ENDINGS)$END|\.\p{L}{2,}/)\S*""" +
            """|$START$HYPHEN_OR_DIGIT$NAME(?<![.-])(?<!-(?:$PRONOUNS))\.(?:$WORD_ENDINGS)$END\S*""",
        RegexOption.IGNORE_CASE,
    )

    fun present(text: String): Boolean = pattern.containsMatchIn(text)
}
