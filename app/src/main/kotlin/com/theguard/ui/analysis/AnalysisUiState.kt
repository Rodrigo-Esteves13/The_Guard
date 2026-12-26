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
 * @property realHowShown a pessoa carregou em "Acho que esta mensagem é verdadeira": mostra-se como
 * confirmar e o botão "Já confirmei". Volta a falso com qualquer mensagem ou análise nova.
 * @property realThanked a pessoa disse que já confirmou: mostra-se o agradecimento.
 * @property sampleId a mensagem desta análise na base de dados, se a recolha a enviou. Só serve para
 * responder sobre esta análise e não sobre a de outra janela; nunca é o texto da mensagem.
 * @property writing a pessoa pediu no início para escrever: o campo aparece logo.
 * @property analyzedAt quando se fez a análise, em milissegundos: serve para saber se já se copiou
 * outra coisa depois. Nulo sem resposta.
 * @property readPending a resposta acabou de sair e o ecrã ainda não a viu: é quando se pode ler
 * sozinha. Falso num resultado reposto, para não se repetir.
 */
data class AnalysisUiState(
    val message: String = "",
    val result: Analysis? = null,
    val problem: InputProblem? = null,
    val answerId: Int = 0,
    val realHowShown: Boolean = false,
    val realThanked: Boolean = false,
    val sampleId: String? = null,
    val writing: Boolean = false,
    val analyzedAt: Long? = null,
    val readPending: Boolean = false,
)
