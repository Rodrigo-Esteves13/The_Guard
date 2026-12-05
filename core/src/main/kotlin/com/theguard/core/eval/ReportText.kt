package com.theguard.core.eval

import java.util.Locale

/**
 * O resultado de uma abordagem, com o nome a mostrar.
 *
 * @property microsPerMessage tempo por mensagem, ou nulo se não foi medido.
 */
data class ApproachResult(
    val name: String,
    val predictions: List<Prediction>,
    val microsPerMessage: Double? = null,
)

/**
 * Constrói o texto do relatório de comparação. Só mostra contagens e identificadores, nunca
 * o texto das mensagens.
 */
object ReportText {
    private const val PERCENT = 100
    private const val NOT_AVAILABLE = "n/a"

    fun build(results: List<ApproachResult>): String = buildString {
        results.forEach { appendApproach(it) }
        if (results.size == 2) appendDifferences(results[0], results[1])
    }

    private fun StringBuilder.appendApproach(result: ApproachResult) {
        val all = result.predictions.confusionMatrix()
        val hard = result.predictions.filter { it.message.hard }.confusionMatrix()

        appendLine("== ${result.name} ==")
        appendLine(counts("Todas", all))
        appendLine(counts("Difíceis", hard))
        appendLine(
            "Precisão ${percent(all.precision)} | F1 ${percent(all.f1)} | " +
                "exatidão ${percent(all.accuracy)}",
        )
        appendLine("Matriz de confusão:       com alerta  sem alerta")
        appendLine(row("  burla", all.truePositives, all.falseNegatives))
        appendLine(row("  legítima", all.falsePositives, all.trueNegatives))
        val unknown = result.predictions.count { it.unknownWords }
        appendLine("Sem nenhuma palavra conhecida: $unknown")
        result.microsPerMessage?.let {
            appendLine("Tempo por mensagem: ${"%.0f".format(Locale.ROOT, it)} microssegundos")
        }
        appendLine("Burlas que escapam: ${ids(result.predictions) { it.isScam && !it.alert }}")
        appendLine("Falsos alarmes: ${ids(result.predictions) { !it.isScam && it.alert }}")
        appendLine()
    }

    /** Onde as duas abordagens discordam: quem acerta quando a outra falha. */
    private fun StringBuilder.appendDifferences(first: ApproachResult, second: ApproachResult) {
        val secondById = second.predictions.associateBy { it.message.id }
        val pairs = first.predictions.map { it to secondById.getValue(it.message.id) }
        val onlyFirst = pairs.filter { (a, b) -> a.correct && !b.correct }.map { it.first }
        val onlySecond = pairs.filter { (a, b) -> !a.correct && b.correct }.map { it.second }
        val neither = pairs.filter { (a, b) -> !a.correct && !b.correct }.map { it.first }

        appendLine("== Onde diferem (* = caso difícil) ==")
        appendLine("Só ${first.name} acerta (${onlyFirst.size}): ${ids(onlyFirst) { true }}")
        appendLine("Só ${second.name} acerta (${onlySecond.size}): ${ids(onlySecond) { true }}")
        appendLine("Erram as duas (${neither.size}): ${ids(neither) { true }}")
    }

    private fun counts(title: String, matrix: ConfusionMatrix): String =
        "$title: burlas detetadas ${matrix.truePositives} de ${matrix.scams} " +
            "(${percent(matrix.detectionRate)}) | falsos alarmes ${matrix.falsePositives} " +
            "de ${matrix.legitimate} (${percent(matrix.falseAlarmRate)})"

    private fun row(title: String, alert: Int, noAlert: Int): String =
        title.padEnd(24) + alert.toString().padStart(12) + noAlert.toString().padStart(12)

    private fun percent(value: Double?): String =
        if (value == null) NOT_AVAILABLE else "%.1f%%".format(Locale.ROOT, value * PERCENT)

    private fun ids(predictions: List<Prediction>, wanted: (Prediction) -> Boolean): String =
        predictions.filter(wanted)
            .joinToString { if (it.message.hard) "${it.message.id}*" else it.message.id }
            .ifEmpty { "nenhuma" }
}
