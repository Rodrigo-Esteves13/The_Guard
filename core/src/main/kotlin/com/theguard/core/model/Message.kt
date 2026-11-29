package com.theguard.core.model

/** Resposta certa de uma mensagem, decidida por quem a escreveu. */
enum class Label { SCAM, LEGITIMATE }

/**
 * Os dois conjuntos de dados, mantidos separados.
 * As regras e o modelo só usam [DEVELOPMENT]. [TEST] serve para a execução final.
 * [folderName] é o nome da subpasta de `data/`.
 */
enum class Dataset(val folderName: String) {
    DEVELOPMENT("desenvolvimento"),
    TEST("teste"),
}

/**
 * Uma mensagem dos dados.
 *
 * @property id identificador único, no formato `A1-01` (autor, hífen, número).
 * @property hard caso difícil: uma burla que parece legítima, ou o contrário.
 */
data class Message(
    val id: String,
    val label: Label,
    val hard: Boolean,
    val text: String,
) {
    /** Código anónimo de quem escreveu: a parte do identificador antes do hífen. */
    val author: String get() = id.substringBefore('-')
}
