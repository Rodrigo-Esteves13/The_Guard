package com.theguard.family

/**
 * Onde vai a verificação "É mesmo da família?": uma pergunta de cada vez, até um resultado.
 *
 * Primeiro ligar para o número antigo; depois "A pessoa atendeu?"; depois "Foi mesmo essa
 * pessoa que fez o pedido?". Nenhum resultado diz que está tudo bem: o melhor que há é "a
 * pessoa confirmou", e só ela o pode dizer.
 */
enum class FamilyCheck {
    /** Instrução: ligar para o número que já tinha guardado. */
    CALL_OLD_NUMBER,

    /** Pergunta: a pessoa atendeu? */
    DID_ANSWER,

    /** Pergunta: foi mesmo essa pessoa que fez o pedido? */
    WAS_THEM,

    /** Resultado: não atendeu, por isso ainda não se paga. */
    NO_ANSWER,

    /** Resultado: a pessoa diz que não fez o pedido. */
    SCAM,

    /** Resultado: a pessoa confirmou o pedido. */
    CONFIRMED,
    ;

    /** Verdadeiro no início: não há pergunta para trás. */
    val isFirst: Boolean get() = this == CALL_OLD_NUMBER

    /** Verdadeiro nos resultados, onde já não há pergunta. */
    val isResult: Boolean get() = this == NO_ANSWER || this == SCAM || this == CONFIRMED

    /**
     * O que vem depois de responder. No início, "sim" é "já liguei". Num resultado não muda:
     * para recomeçar há [CALL_OLD_NUMBER].
     */
    fun answer(yes: Boolean): FamilyCheck = when (this) {
        CALL_OLD_NUMBER -> if (yes) DID_ANSWER else CALL_OLD_NUMBER
        DID_ANSWER -> if (yes) WAS_THEM else NO_ANSWER
        WAS_THEM -> if (yes) CONFIRMED else SCAM
        NO_ANSWER, SCAM, CONFIRMED -> this
    }

    /** A pergunta anterior, para o voltar do telemóvel. No início fica no início. */
    fun previous(): FamilyCheck = when (this) {
        CALL_OLD_NUMBER, DID_ANSWER -> CALL_OLD_NUMBER
        WAS_THEM, NO_ANSWER -> DID_ANSWER
        SCAM, CONFIRMED -> WAS_THEM
    }
}
