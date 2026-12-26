package com.theguard.incidents

/** A resposta da pessoa a um aviso. Sem resposta, o aviso está por resolver. */
enum class Resolution {
    /** "Era burla". */
    SCAM,

    /** "Era verdadeira, confirmei". */
    GENUINE,

    /** "Já paguei ou dei dados": abre o guia "Já caí numa burla". */
    ACTED,
}

/**
 * Um "Cuidado: pode ser burla" que a app deu. Não tem, de propósito, nenhum sítio para o texto da
 * mensagem, nem para números, nomes ou links: só a hora, os identificadores das regras e o que a
 * pessoa fez depois.
 *
 * @param resolvedAtMillis quando se respondeu; nulo enquanto está por resolver.
 * @param summaryShared a partilha do resumo com este aviso foi aberta. A app não sabe se a mensagem
 * chegou a ser enviada.
 */
data class Incident(
    val id: Long,
    val atMillis: Long,
    val ruleIds: List<String>,
    val resolution: Resolution? = null,
    val resolvedAtMillis: Long? = null,
    val summaryShared: Boolean = false,
) {
    val pending: Boolean get() = resolution == null
}
