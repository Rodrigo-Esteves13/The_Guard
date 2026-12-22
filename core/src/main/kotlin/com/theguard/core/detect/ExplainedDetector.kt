package com.theguard.core.detect

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.text.PreparedText

/**
 * Um detetor feito de dois: um decide, o outro explica. Na app, o Naive Bayes decide (foi o que
 * detetou mais burlas no teste, `docs/decisoes/0026`) e as regras dão os motivos, porque os
 * motivos das regras dizem em linguagem simples o que se encontrou e nunca repetem palavras da
 * mensagem.
 *
 * O veredito ([Detection.isScam]) é sempre o de [decider], sem nada mudado: por isso a medida
 * feita no teste com o Naive Bayes vale para a app. Só os motivos mudam.
 *
 * - Com alerta: os motivos são as regras de [explainer] que dispararam. Se nenhuma disparou,
 *   fica o motivo geral do Naive Bayes ("o conjunto das palavras é mais comum em burlas").
 * - Sem alerta: as regras que dispararam ficam como pontos a ter em atenção.
 * - Se [decider] não conhece nenhuma palavra da mensagem, fica só esse aviso: a mensagem não foi
 *   avaliada, e os motivos das regras dariam a entender o contrário.
 *
 * Os motivos de [decider] (no Naive Bayes, palavras da mensagem) nunca passam para o resultado.
 */
class ExplainedDetector(
    private val decider: Detector,
    private val explainer: Detector,
) : Detector {

    override fun detect(text: PreparedText): Detection {
        val decision = decider.detect(text)
        if (decision.signals.any { it.id == NaiveBayesDetector.noKnownWords.id }) {
            return Detection(decision.isScam, listOf(NaiveBayesDetector.noKnownWords))
        }
        val reasons = explainer.detect(text).signals
        val signals = if (decision.isScam) {
            // Um alerta nunca fica sem motivo.
            reasons.ifEmpty { listOf(NaiveBayesDetector.generalReason) }
        } else {
            reasons
        }
        return Detection(decision.isScam, signals)
    }
}
