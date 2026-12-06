package com.theguard.ui.arena

import com.theguard.core.detect.SideBySide

/** Porque é que a comparação não aconteceu. */
enum class ArenaProblem {
    /** Carregou em colar e não havia texto copiado. */
    CLIPBOARD_EMPTY,

    /** Não foi possível ler o modelo do Naive Bayes que a app traz. */
    MODEL_UNAVAILABLE,
}

/**
 * Tudo o que o ecrã da arena mostra.
 *
 * @property message o texto no campo.
 * @property result as respostas das duas abordagens; nulo se o texto ainda não foi comparado.
 * @property problem o que impediu a comparação, se alguma coisa.
 */
data class ArenaUiState(
    val message: String = "",
    val result: SideBySide? = null,
    val problem: ArenaProblem? = null,
)
