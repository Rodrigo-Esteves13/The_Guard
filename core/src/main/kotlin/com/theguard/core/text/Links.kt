package com.theguard.core.text

/**
 * Reconhece que há um endereço da internet no texto. Só vê que existe: nunca o abre, lê nem
 * avalia.
 *
 * É mais largo que a regra "has-link" de propósito e não a substitui: a regra foi afinada com o
 * conjunto de desenvolvimento e entra na comparação das duas abordagens. Aqui um aviso a mais
 * custa pouco, e um endereço que escape iria para a base de dados.
 */
object Links {
    // Terminações comuns, para apanhar um endereço sem "http", "www" nem "/". Ficam de fora "eu",
    // "me", "de" e "es": são palavras, e "Olá.Eu sou a neta", escrito sem espaço, não é um link.
    // Um endereço com essas só é apanhado com "http", "www" ou "/".
    private const val ENDINGS = "com|pt|net|org|info|biz|io|ly|co|app|xyz|top|online|site|shop|" +
        "click|link|live|icu|cc|vip|cfd|sbs|buzz|ru|br|fr|uk"

    // Um endereço começa por "http://" ou "www.", ou é "nome.terminacao" ou "nome.xx/". Os dois
    // últimos só contam no início de uma palavra: assim um email ("nome@sitio.pt") não é um link,
    // e o trabalho cresce a direito com o tamanho do texto. Antes do último ponto não pode haver
    // outro, para as reticências ("olha...top") não contarem.
    val pattern = Regex(
        """(?:https?://|www\.)\S*|""" +
            """(?<![@\p{L}\p{N}.-])[\p{L}\p{N}][\p{L}\p{N}.-]*""" +
            """(?:(?<![.-])\.(?:$ENDINGS)(?![\p{L}\p{N}@-])|\.\p{L}{2,}/)\S*""",
        RegexOption.IGNORE_CASE,
    )

    fun present(text: String): Boolean = pattern.containsMatchIn(text)
}
