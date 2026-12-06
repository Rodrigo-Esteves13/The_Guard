package com.theguard.core.eval

import kotlin.math.abs

enum class Approach(val displayName: String) {
    RULES("Regras"),
    BAYES("Naive Bayes"),
}

/**
 * @property choice a abordagem que fica.
 * @property step o passo da regra que decidiu: 1, 2 ou 3.
 * @property reason esse passo, em palavras.
 */
data class Decision(val choice: Approach, val step: Int, val reason: String)

/**
 * A regra de decisão entre as duas abordagens, escrita antes de correr o conjunto de teste.
 *
 * Os números foram escolhidos para 50 burlas e 50 legítimas, onde uma mensagem vale 2 pontos
 * percentuais e diferenças de uma ou duas mensagens são ruído. Não mudar depois de ver o teste.
 */
object DecisionRule {
    /** Passo 1: burlas a mais que chegam para escolher. */
    const val MIN_EXTRA_SCAMS = 3

    /** Passo 1: falsos alarmes a mais que ainda se aceitam a quem deteta mais. */
    const val MAX_EXTRA_FALSE_ALARMS = 5

    /** Passo 2: até esta diferença, os falsos alarmes contam como iguais. */
    const val SIMILAR_FALSE_ALARMS = 2

    fun decide(rules: ConfusionMatrix, bayes: ConfusionMatrix): Decision {
        require(rules.scams == bayes.scams && rules.legitimate == bayes.legitimate) {
            "as duas abordagens têm de ser medidas nas mesmas mensagens"
        }
        // Valores positivos: o Naive Bayes tem mais do que as regras.
        val scams = bayes.truePositives - rules.truePositives
        val alarms = bayes.falsePositives - rules.falsePositives

        return when {
            scams >= MIN_EXTRA_SCAMS && alarms <= MAX_EXTRA_FALSE_ALARMS ->
                detectsMore(Approach.BAYES)

            -scams >= MIN_EXTRA_SCAMS && -alarms <= MAX_EXTRA_FALSE_ALARMS ->
                detectsMore(Approach.RULES)

            abs(alarms) <= SIMILAR_FALSE_ALARMS -> Decision(
                Approach.RULES,
                2,
                "os falsos alarmes diferem em $SIMILAR_FALSE_ALARMS ou menos: " +
                    "ficam as regras, que explicam melhor",
            )

            else -> Decision(
                if (alarms < 0) Approach.BAYES else Approach.RULES,
                3,
                "ganha a abordagem com menos falsos alarmes",
            )
        }
    }

    private fun detectsMore(approach: Approach): Decision =
        Decision(
            approach,
            1,
            "deteta pelo menos $MIN_EXTRA_SCAMS burlas a mais sem ter mais de " +
                "$MAX_EXTRA_FALSE_ALARMS falsos alarmes a mais",
        )
}
