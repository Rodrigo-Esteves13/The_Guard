package com.theguard.core.data

/**
 * Um problema encontrado nos dados.
 * A descrição nunca inclui o texto de uma mensagem, para que validar o conjunto de teste
 * não revele o seu conteúdo.
 *
 * @property source ficheiro ou pasta com o problema.
 * @property line número da linha (a primeira é a 1), quando o problema está numa linha.
 */
data class DataError(
    val source: String,
    val line: Int?,
    val problem: String,
) {
    override fun toString(): String =
        if (line == null) "$source: $problem" else "$source, linha $line: $problem"
}
