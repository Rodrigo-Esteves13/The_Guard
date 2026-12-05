package com.theguard.core.eval

/**
 * Matriz de confusão de uma abordagem. "Positivo" quer dizer burla.
 *
 * Quando o denominador de uma medida é zero, a medida não existe (nulo): "0 de 0" não é nem
 * 0% nem 100%.
 *
 * @property truePositives burlas com alerta.
 * @property falseNegatives burlas sem alerta (escaparam).
 * @property falsePositives mensagens legítimas com alerta (falsos alarmes).
 * @property trueNegatives mensagens legítimas sem alerta.
 */
data class ConfusionMatrix(
    val truePositives: Int,
    val falseNegatives: Int,
    val falsePositives: Int,
    val trueNegatives: Int,
) {
    val scams: Int get() = truePositives + falseNegatives
    val legitimate: Int get() = falsePositives + trueNegatives
    val alerts: Int get() = truePositives + falsePositives
    val total: Int get() = scams + legitimate

    /** Critério principal: parte das burlas que dão alerta (em inglês, "recall"). */
    val detectionRate: Double? get() = ratio(truePositives, scams)

    /** Parte das mensagens legítimas que dão alerta. */
    val falseAlarmRate: Double? get() = ratio(falsePositives, legitimate)

    /** Parte dos alertas que eram mesmo burla. */
    val precision: Double? get() = ratio(truePositives, alerts)

    /** Parte das mensagens em que a resposta está certa. */
    val accuracy: Double? get() = ratio(truePositives + trueNegatives, total)

    /**
     * Média harmónica da precisão e da deteção: só é alta se as duas forem altas. Escrita
     * com as contagens, dá 2VP / (2VP + falsos positivos + falsos negativos).
     */
    val f1: Double?
        get() = ratio(2 * truePositives, 2 * truePositives + falsePositives + falseNegatives)

    private fun ratio(part: Int, whole: Int): Double? =
        if (whole == 0) null else part.toDouble() / whole
}
