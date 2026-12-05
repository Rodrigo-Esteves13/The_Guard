package com.theguard.core.eval

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.bayes.NaiveBayesModel
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Detector
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.model.Label
import com.theguard.core.model.Message
import kotlin.system.measureNanoTime

/**
 * O que uma abordagem respondeu a uma mensagem.
 *
 * @property alert deu alerta.
 * @property unknownWords o Naive Bayes não conhecia nenhuma palavra (caso à parte).
 */
data class Prediction(val message: Message, val alert: Boolean, val unknownWords: Boolean) {
    val isScam: Boolean get() = message.label == Label.SCAM
    val correct: Boolean get() = alert == isScam
}

fun List<Prediction>.confusionMatrix(): ConfusionMatrix =
    ConfusionMatrix(
        truePositives = count { it.isScam && it.alert },
        falseNegatives = count { it.isScam && !it.alert },
        falsePositives = count { !it.isScam && it.alert },
        trueNegatives = count { !it.isScam && !it.alert },
    )

/**
 * Pergunta a um detetor o que acha de uma mensagem, pelo mesmo caminho que a app usa
 * ([MessageAnalyzer]). Uma mensagem que não se consegue ler conta como "sem alerta".
 */
fun predict(message: Message, detector: Detector): Prediction {
    val analysis = MessageAnalyzer(detector).analyze(message.text)
    val unknownWords = analysis is Analysis.NoAlert &&
        analysis.weakSignals.any { it.id == NaiveBayesDetector.noKnownWords.id }
    return Prediction(message, analysis is Analysis.Alert, unknownWords)
}

/** Para um detetor que não aprende com as mensagens (as regras), ou já treinado. */
fun evaluate(messages: List<Message>, detector: Detector): List<Prediction> =
    messages.map { predict(it, detector) }

const val DEFAULT_FOLDS = 10

/**
 * Validação cruzada do Naive Bayes: divide as mensagens em [folds] grupos e, para cada
 * grupo, treina com os outros e testa nele. O modelo nunca é avaliado numa mensagem que viu.
 *
 * As burlas e as legítimas são repartidas à vez (a primeira vai para o grupo 1, a segunda
 * para o 2, e assim por diante). Com 100 de cada, cada grupo tem 10 e 10 e o treino fica
 * sempre equilibrado. Não há sorteio: o resultado é sempre o mesmo.
 */
fun crossValidate(messages: List<Message>, folds: Int = DEFAULT_FOLDS): List<Prediction> {
    val foldOf: Map<String, Int> = messages.groupBy { it.label }
        .values
        .flatMap { sameLabel -> sameLabel.mapIndexed { index, it -> it.id to index % folds } }
        .toMap()

    val models = foldOf.values.distinct().associateWith { fold ->
        NaiveBayesModel.train(messages.filter { foldOf.getValue(it.id) != fold })
    }
    return messages.map { message ->
        predict(message, NaiveBayesDetector(models.getValue(foldOf.getValue(message.id))))
    }
}

private const val WARMUP_PASSES = 20
private const val TIMED_PASSES = 20
private const val TIMED_ROUNDS = 5
private const val NANOS_PER_MICRO = 1_000.0

/**
 * Tempo de análise de uma mensagem, em microssegundos, para cada detetor. Faz um
 * aquecimento, mede os detetores à vez e fica com a mediana de cada um.
 *
 * Serve só como ordem de grandeza: é medido no computador, não no telemóvel.
 */
fun medianMicros(messages: List<Message>, detectors: List<Detector>): List<Double> {
    require(messages.isNotEmpty()) { "sem mensagens não há tempo para medir" }
    val analyzers = detectors.map(::MessageAnalyzer)
    var alerts = 0
    fun pass(analyzer: MessageAnalyzer) = messages.forEach {
        // Contar os alertas obriga o programa a fazer mesmo a análise.
        if (analyzer.analyze(it.text) is Analysis.Alert) alerts++
    }

    repeat(WARMUP_PASSES) { analyzers.forEach(::pass) }
    val rounds = List(TIMED_ROUNDS) {
        analyzers.map { analyzer ->
            measureNanoTime { repeat(TIMED_PASSES) { pass(analyzer) } }
        }
    }
    check(alerts >= 0)

    return analyzers.indices.map { index ->
        val median = rounds.map { it[index] }.sorted()[TIMED_ROUNDS / 2]
        median / NANOS_PER_MICRO / (TIMED_PASSES * messages.size)
    }
}
