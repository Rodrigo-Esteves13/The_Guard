package com.theguard.core.rules

/**
 * Quanto conta uma regra para o alerta. Os pontos de todas as regras que disparam somam-se e
 * comparam-se com [RuleDetector.ALERT_THRESHOLD].
 */
enum class Weight(val points: Int) {
    /** Aparece também em mensagens verdadeiras (por exemplo, uma ligação). Sozinho não chega. */
    WEAK(1),

    /** Comum em burlas, mas com explicações normais. Precisa de outro sinal. */
    MEDIUM(2),

    /** Quase só aparece em burlas. Sozinho já chega para avisar. */
    STRONG(3),
}

/**
 * Uma regra: o que procurar e o que dizer à pessoa quando se encontra.
 *
 * @property id identificador estável, em inglês e com hífens (`has-link`). Aparece no
 * relatório e nos testes.
 * @property reason motivo em linguagem simples, mostrado na app. Nunca dizer "seguro".
 */
data class Rule(
    val id: String,
    val reason: String,
    val weight: Weight,
    val matcher: Matcher,
)
