package com.theguard.core.detect

import com.theguard.core.text.PreparedText

/**
 * O que um detetor responde.
 *
 * @property isScam se a mensagem deve ser tratada como burla (é isto que a comparação mede).
 * @property signals os motivos encontrados, do mais forte para o mais fraco. Podem existir
 * mesmo quando [isScam] é falso.
 */
data class Detection(val isScam: Boolean, val signals: List<Signal>)

/**
 * A única coisa que muda entre as duas abordagens. As regras e o Naive Bayes implementam
 * esta interface; o resto (casos limite, app, comparação) é igual para as duas.
 *
 * Só recebe texto com letras: os casos limite já foram tratados pelo [MessageAnalyzer].
 */
fun interface Detector {
    fun detect(text: PreparedText): Detection
}
