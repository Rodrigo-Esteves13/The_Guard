package com.theguard.core.bayes

import com.theguard.core.detect.Detection
import com.theguard.core.detect.Detector
import com.theguard.core.detect.Signal
import com.theguard.core.text.PreparedText

/**
 * Abordagem B: Naive Bayes escrito de raiz.
 *
 * Soma o ponto de partida com os pontos de cada palavra conhecida da mensagem. Acima do
 * limiar é burla.
 */
class NaiveBayesDetector(
    private val model: NaiveBayesModel,
    private val threshold: Double = DECISION_THRESHOLD,
) : Detector {

    override fun detect(text: PreparedText): Detection {
        // Uma palavra nunca vista no treino não diz nada sobre nenhum dos lados.
        val known = BayesTokenizer.tokens(text).filter(model::isKnown)
        if (known.isEmpty()) return Detection(isScam = false, signals = listOf(noKnownWords))

        val score = model.priorScore + known.sumOf(model::wordScore)
        if (score <= threshold) return Detection(isScam = false, signals = emptyList())
        // Um alerta nunca fica sem motivo.
        val reasons = strongestWords(known).ifEmpty { listOf(generalReason) }
        return Detection(isScam = true, signals = reasons)
    }

    /** Os motivos: as palavras da mensagem que mais puxaram para burla. */
    private fun strongestWords(known: List<String>): List<Signal> =
        known.distinct()
            .filterNot { it in neverShown }
            .map { word -> word to model.wordScore(word) }
            .filter { (_, score) -> score > 0 }
            .sortedByDescending { (_, score) -> score }
            .take(MAX_REASONS)
            .map { (word, _) -> Signal(WORD_ID_PREFIX + word, reasonFor(word)) }

    private fun reasonFor(word: String): String =
        markReasons[word] ?: "A palavra «$word» é mais comum em burlas."

    companion object {
        /** Com 0, é burla quando a mensagem é mais provável como burla do que como legítima. */
        const val DECISION_THRESHOLD = 0.0

        const val MAX_REASONS = 3
        const val WORD_ID_PREFIX = "word:"

        private val markReasons = mapOf(
            BayesTokenizer.LINK to "Tem uma ligação, o que é mais comum em burlas.",
            BayesTokenizer.NUMBER to "Tem números, o que é mais comum em burlas.",
        )

        // Contam para a soma, mas não explicam nada à pessoa. "Seguro" nunca se mostra.
        private val neverShown = setOf(
            "a", "o", "e", "de", "do", "da", "dos", "das", "em", "no", "na", "um", "uma",
            "os", "as", "ao", "que", "se", "para", "por", "com", "me", "te", "seu", "sua",
            "nao", "seguro", "segura", "seguros", "seguras",
        )

        /** Motivo usado quando nenhuma palavra, sozinha, explica o alerta. */
        val generalReason = Signal(
            id = "general-words",
            reason = "O conjunto das palavras é mais comum em burlas.",
        )

        /** Caso à parte: o modelo não conhece nenhuma palavra e não pode julgar. */
        val noKnownWords = Signal(
            id = "no-known-words",
            reason = "Não reconheço as palavras desta mensagem, por isso não a consigo avaliar.",
        )
    }
}
