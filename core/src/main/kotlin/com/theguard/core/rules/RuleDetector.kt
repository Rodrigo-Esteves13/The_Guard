package com.theguard.core.rules

import com.theguard.core.detect.Detection
import com.theguard.core.detect.Detector
import com.theguard.core.detect.Signal
import com.theguard.core.text.PreparedText

/**
 * Abordagem A: regras escritas à mão.
 *
 * Vê que regras disparam, soma os pontos e avisa se a soma chegar ao limiar.
 */
class RuleDetector(
    private val rules: List<Rule> = RuleBook.rules,
    private val threshold: Int = ALERT_THRESHOLD,
) : Detector {

    init {
        // Com zero, uma mensagem sem nenhum sinal daria alerta sem motivo.
        require(threshold > 0) { "o limiar tem de ser positivo" }
    }

    override fun detect(text: PreparedText): Detection {
        val fired = rules.filter { it.matcher.matches(text) }
        val score = fired.sumOf { it.weight.points }
        // A ordenação mantém a ordem do livro de regras quando os pesos são iguais.
        val signals = fired
            .sortedByDescending { it.weight.points }
            .map { Signal(it.id, it.reason) }
        return Detection(isScam = score >= threshold, signals = signals)
    }

    companion object {
        /**
         * Pontos a partir dos quais se avisa. Com 3: um sinal forte chega; um médio precisa de
         * mais um sinal; um fraco precisa de mais 2 pontos. Afinar só com o desenvolvimento.
         */
        const val ALERT_THRESHOLD = 3
    }
}
