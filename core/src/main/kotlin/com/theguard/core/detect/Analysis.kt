package com.theguard.core.detect

/**
 * Uma coisa a ter em atenção: um motivo de suspeita, ou um aviso do próprio detetor.
 *
 * @property id de onde veio: o identificador da regra (ou, no Naive Bayes, da palavra).
 * @property reason explicação em linguagem simples, para mostrar à pessoa.
 */
data class Signal(val id: String, val reason: String)

/** Porque é que não houve análise. */
enum class UnreadableReason {
    /** Vazia ou só espaços. */
    EMPTY,

    /** Sem nenhuma letra: só emoji, símbolos ou algarismos. */
    NO_WORDS,

    /** Demasiado longa e sem letras na parte que foi lida. */
    TOO_LONG,
}

/** Avisos sobre a forma como a mensagem foi lida. Não mudam o resultado. */
enum class InputNote {
    /** A mensagem era muito longa e só o início foi lido. */
    TRUNCATED,

    /**
     * Parece não estar em português, e a deteção só foi feita para português. Reconhece inglês,
     * espanhol e francês; outras línguas passam sem aviso.
     */
    MAYBE_NOT_PORTUGUESE,

    /** Há um endereço da internet na mensagem: a app pede cuidado extra, qualquer que seja o resultado. */
    HAS_LINK,
}

/**
 * O resultado de analisar uma mensagem. Há só três casos e quem usa o resultado (a app, a
 * comparação) é obrigado pelo compilador a tratar os três.
 *
 * Nenhum dos casos quer dizer "segura": [NoAlert] quer dizer que não se encontraram sinais
 * suficientes, e a app pede sempre para confirmar por outro canal.
 */
sealed interface Analysis {
    /** Sinais suficientes para avisar a pessoa. [signals] dá os motivos. */
    data class Alert(val signals: List<Signal>, val notes: Set<InputNote>) : Analysis

    /** Sem sinais suficientes. [weakSignals] pode ter sinais fracos, abaixo do limiar. */
    data class NoAlert(val weakSignals: List<Signal>, val notes: Set<InputNote>) : Analysis

    /** Não havia texto para analisar. */
    data class Unreadable(val reason: UnreadableReason) : Analysis
}
