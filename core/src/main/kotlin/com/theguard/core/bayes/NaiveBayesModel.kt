package com.theguard.core.bayes

import com.theguard.core.model.Label
import com.theguard.core.model.Message
import com.theguard.core.text.TextPreparer
import kotlin.math.ln

/**
 * As contagens de um dos lados (as burlas ou as legítimas).
 *
 * @property messages quantas mensagens deste lado entraram no treino.
 * @property words quantas vezes apareceu cada palavra.
 */
data class ClassCounts(val messages: Int, val words: Map<String, Int>) {
    val totalWords: Int = words.values.sum()

    fun count(word: String): Int = words[word] ?: 0
}

/**
 * O que o Naive Bayes aprende. Treinar é só contar palavras nos dois lados.
 *
 * Usar sempre o conjunto de desenvolvimento para treinar, nunca o de teste.
 */
class NaiveBayesModel(val scam: ClassCounts, val legitimate: ClassCounts) {

    /** Todas as palavras diferentes vistas no treino, de um lado ou do outro. */
    val vocabulary: Set<String> = scam.words.keys + legitimate.words.keys

    init {
        require(scam.messages > 0 && legitimate.messages > 0) {
            "o treino precisa de burlas e de mensagens legítimas"
        }
        require(vocabulary.isNotEmpty()) { "o treino não tem nenhuma palavra" }
    }

    /** Ponto de partida: 0 quando há tantas burlas como legítimas no treino. */
    val priorScore: Double = ln(scam.messages.toDouble() / legitimate.messages)

    fun isKnown(word: String): Boolean = word in vocabulary

    /**
     * Quanto uma palavra puxa para burla (positivo) ou para legítima (negativo): o logaritmo
     * de quantas vezes é mais provável nas burlas do que nas legítimas. Uma palavra nunca
     * vista vale 0.
     */
    fun wordScore(word: String): Double =
        if (isKnown(word)) {
            ln(probability(word, scam)) - ln(probability(word, legitimate))
        } else {
            0.0
        }

    // "Mais um" a cada palavra: uma palavra nunca vista num lado não fica com probabilidade 0.
    private fun probability(word: String, side: ClassCounts): Double =
        (side.count(word) + SMOOTHING).toDouble() /
            (side.totalWords + SMOOTHING * vocabulary.size)

    companion object {
        const val SMOOTHING = 1

        fun train(messages: List<Message>): NaiveBayesModel =
            NaiveBayesModel(
                scam = countWords(messages.filter { it.label == Label.SCAM }),
                legitimate = countWords(messages.filter { it.label == Label.LEGITIMATE }),
            )

        private fun countWords(messages: List<Message>): ClassCounts =
            ClassCounts(
                messages = messages.size,
                words = messages
                    .flatMap { BayesTokenizer.tokens(TextPreparer.prepare(it.text)) }
                    .groupingBy { it }
                    .eachCount(),
            )
    }
}
