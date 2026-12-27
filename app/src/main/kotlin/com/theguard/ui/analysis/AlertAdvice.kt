package com.theguard.ui.analysis

import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal

/**
 * O que fazer a seguir, num alerta.
 *
 * @property textRes o conselho.
 * @property offersFamilyCheck mostra também o botão "É mesmo da família?".
 */
internal data class AlertAdvice(
    @StringRes val textRes: Int,
    val offersFamilyCheck: Boolean = false,
)

/** Um conselho e os motivos (identificadores das regras) que o pedem. */
private class AdviceFor(val signalIds: Set<String>, val advice: AlertAdvice)

/**
 * Os conselhos por ordem de prioridade: ganha o primeiro que tiver um dos motivos do alerta. Para
 * acrescentar um, junta-se uma linha aqui e o texto em strings.xml.
 */
private val adviceByPriority = listOf(
    // "Mãe, mudei de número": o percurso "É mesmo da família?" foi feito para isto.
    AdviceFor(
        setOf("new-number", "phone-excuse"),
        AlertAdvice(R.string.result_advice_family, offersFamilyCheck = true),
    ),
    AdviceFor(setOf("blackmail"), AlertAdvice(R.string.result_advice_blackmail)),
    AdviceFor(setOf("remote-access"), AlertAdvice(R.string.result_advice_remote)),
    AdviceFor(setOf("asks-for-code", "mentions-code"), AlertAdvice(R.string.result_advice_code)),
    // No fim: só substituem o conselho geral, e os alertas de cima ficam iguais.
    // Quem vende (um sofá, por exemplo) não tem número "do cartão ou da fatura" para onde ligar.
    AdviceFor(setOf("mbway-receive"), AlertAdvice(R.string.result_advice_mbway)),
    // O motivo geral só aparece quando nenhuma regra disparou: a app pode estar enganada.
    AdviceFor(
        setOf(NaiveBayesDetector.generalReason.id),
        AlertAdvice(R.string.result_advice_general_words),
    ),
)

/** Quando nenhum dos outros se aplica, por exemplo com só sinais fracos. */
private val generalAdvice = AlertAdvice(R.string.result_alert_advice)

/** O conselho de um alerta, escolhido pelos motivos que o detetor deu. */
internal fun alertAdvice(signals: List<Signal>): AlertAdvice {
    val ids = signals.map { it.id }.toSet()
    return adviceByPriority.firstOrNull { rule -> rule.signalIds.any { it in ids } }?.advice
        ?: generalAdvice
}

/** A primeira ordem do alerta e os motivos que a pedem. */
private class OrdersFor(val signalIds: Set<String>, @StringRes val textRes: Int)

private val ordersByPriority = listOf(
    OrdersFor(setOf("remote-access"), R.string.result_alert_now_install),
    OrdersFor(setOf("mbway-receive"), R.string.result_alert_now_accept),
)

/**
 * As três ordens do alerta. A primeira muda com a mensagem, para o conselho mais importante ficar à
 * vista e não atrás de "Saber mais". O link ganha: é o que está mesmo ali para se carregar.
 */
@StringRes
internal fun alertOrders(result: Analysis.Alert): Int {
    if (InputNote.HAS_LINK in result.notes) return R.string.result_alert_now_link
    val ids = result.signals.map { it.id }.toSet()
    return ordersByPriority.firstOrNull { rule -> rule.signalIds.any { it in ids } }?.textRes
        ?: R.string.result_alert_now
}
