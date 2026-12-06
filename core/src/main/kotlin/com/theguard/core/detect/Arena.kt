package com.theguard.core.detect

import com.theguard.core.bayes.NaiveBayesDetector

/** O que as duas abordagens disseram da mesma mensagem, em relação uma à outra. */
enum class Agreement {
    /** As duas dão alerta. */
    BOTH_ALERT,

    /** Só as regras dão alerta. */
    ONLY_RULES,

    /** Só o Naive Bayes dá alerta. */
    ONLY_BAYES,

    /** Nenhuma dá alerta. Não quer dizer que a mensagem seja de confiança. */
    NEITHER_ALERT,

    /**
     * O Naive Bayes não conhece nenhuma palavra da mensagem e não a avaliou: só as regras têm
     * opinião. Não é o mesmo que "sem alerta".
     */
    BAYES_NOT_EVALUATED,

    /** Não havia texto para analisar: nenhuma das duas tem opinião. */
    UNREADABLE,
}

/** As respostas das duas abordagens à mesma mensagem. */
data class SideBySide(val rules: Analysis, val bayes: Analysis) {

    /** Falso quando o Naive Bayes não conhecia nenhuma palavra: não pôde avaliar a mensagem. */
    val bayesEvaluated: Boolean
        get() = !(
            bayes is Analysis.NoAlert &&
                bayes.weakSignals.any { it.id == NaiveBayesDetector.noKnownWords.id }
            )

    val agreement: Agreement
        get() = when {
            rules is Analysis.Unreadable || bayes is Analysis.Unreadable -> Agreement.UNREADABLE
            !bayesEvaluated -> Agreement.BAYES_NOT_EVALUATED
            rules is Analysis.Alert && bayes is Analysis.Alert -> Agreement.BOTH_ALERT
            rules is Analysis.Alert -> Agreement.ONLY_RULES
            bayes is Analysis.Alert -> Agreement.ONLY_BAYES
            else -> Agreement.NEITHER_ALERT
        }
}

/**
 * Pergunta às duas abordagens o que acham da mesma mensagem, pelo mesmo caminho
 * ([MessageAnalyzer]): os casos limite (vazia, só emoji, muito longa) são tratados igual.
 */
class Arena(rules: Detector, bayes: Detector) {
    private val rulesAnalyzer = MessageAnalyzer(rules)
    private val bayesAnalyzer = MessageAnalyzer(bayes)

    fun compare(raw: String): SideBySide =
        SideBySide(rules = rulesAnalyzer.analyze(raw), bayes = bayesAnalyzer.analyze(raw))
}
