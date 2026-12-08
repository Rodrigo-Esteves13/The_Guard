package com.theguard.ui.analysis

import com.theguard.core.detect.Analysis

/** Porque é que não se conseguiu obter texto para analisar. */
enum class InputProblem {
    /** Carregou em colar e não havia texto copiado. */
    CLIPBOARD_EMPTY,

    /** Partilharam com a app uma coisa sem texto. */
    SHARE_WITHOUT_TEXT,
}

/**
 * Tudo o que o ecrã "Isto é burla?" mostra.
 *
 * @property message o texto no campo.
 * @property result resultado da última análise; nulo se o texto ainda não foi analisado.
 * @property problem não foi possível obter texto ao colar ou ao partilhar.
 * @property answerId número da análise, diferente de cada vez, mesmo que a resposta saia igual:
 * é assim que o ecrã sabe que há uma resposta nova. Zero quando não há resposta.
 */
data class AnalysisUiState(
    val message: String = "",
    val result: Analysis? = null,
    val problem: InputProblem? = null,
    val answerId: Int = 0,
)
