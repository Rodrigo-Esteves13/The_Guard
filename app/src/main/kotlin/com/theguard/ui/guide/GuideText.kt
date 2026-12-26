package com.theguard.ui.guide

import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.guide.Situation
import com.theguard.ui.analysis.Line

// Que textos tem cada passo do guia. O ecrã e a leitura em voz alta usam os mesmos.

internal data class StepText(@StringRes val title: Int, @StringRes val body: Int)

/** Textos de cada passo. O `when` obriga a dar texto a um passo novo. */
internal fun textOf(step: ScamStep): StepText = when (step) {
    ScamStep.STOP -> StepText(R.string.guide_stop_title, R.string.guide_stop_body)
    ScamStep.CALL_BANK -> StepText(R.string.guide_bank_title, R.string.guide_bank_body)
    ScamStep.ASK_FOR_HELP -> StepText(R.string.guide_help_title, R.string.guide_help_body)
    ScamStep.CHECK_DEVICE -> StepText(R.string.guide_device_title, R.string.guide_device_body)
    ScamStep.CHANGE_PASSWORDS ->
        StepText(R.string.guide_passwords_title, R.string.guide_passwords_body)
    ScamStep.KEEP_EVIDENCE ->
        StepText(R.string.guide_evidence_title, R.string.guide_evidence_body)
    ScamStep.REPORT -> StepText(R.string.guide_report_title, R.string.guide_report_body)
    ScamStep.SECOND_SCAM ->
        StepText(R.string.guide_second_scam_title, R.string.guide_second_scam_body)
}

/** O texto de cada resposta a "O que aconteceu?". O `when` obriga a dar texto a uma nova. */
@StringRes
internal fun answerOf(situation: Situation): Int = when (situation) {
    Situation.PAID -> R.string.guide_triage_paid
    Situation.GAVE_DATA -> R.string.guide_triage_data
    Situation.ONLY_REPLIED -> R.string.guide_triage_link
    Situation.OTHER -> R.string.guide_triage_other
}

/** Os parágrafos de um texto: no ficheiro de textos vêm separados por uma linha em branco. */
internal fun paragraphsOf(text: String): List<String> =
    text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }

/** O texto do aviso, com os nomes das aplicações de controlo remoto encontradas. */
internal fun remoteAppsLine(remoteApps: List<String>): Line = Line.Plural(
    R.plurals.guide_remote_body,
    count = remoteApps.size,
    args = listOf(remoteApps.joinToString()),
)

/**
 * O que se lê em voz alta na pergunta "O que aconteceu?": a introdução, o aviso, a pergunta e as
 * respostas, pela ordem do ecrã.
 */
internal fun triageSpeech(): List<Line> =
    listOf(
        Line.Resource(R.string.guide_intro),
        Line.Resource(R.string.guide_triage_first),
        Line.Resource(R.string.guide_triage_title),
    ) + Situation.entries.map { Line.Resource(answerOf(it)) }

/**
 * O que se lê em voz alta num passo, pela ordem do ecrã.
 *
 * @param number número do passo dentro dos passos da situação escolhida, a contar de 1.
 * @param total quantos passos tem essa situação.
 * @param remoteApps aplicações de controlo remoto encontradas; só contam no passo do aparelho.
 * @param resumed o guia abriu a meio: lê também o convite a recomeçar.
 */
internal fun guideSpeech(
    step: ScamStep,
    number: Int,
    total: Int,
    remoteApps: List<String> = emptyList(),
    resumed: Boolean = false,
): List<Line> = buildList {
    val text = textOf(step)
    if (resumed) add(Line.Resource(R.string.guide_resumed))
    add(Line.Resource(R.string.guide_progress, listOf(number, total)))
    add(Line.Resource(text.title))
    add(Line.Resource(text.body))
    // A frase por baixo do botão "Ligar ao banco".
    if (step == ScamStep.CALL_BANK) add(Line.Resource(R.string.guide_call_bank_hint))
    if (step == ScamStep.CHECK_DEVICE && remoteApps.isNotEmpty()) {
        add(Line.Resource(R.string.guide_remote_title))
        add(remoteAppsLine(remoteApps))
    }
    if (step == ScamStep.ASK_FOR_HELP) {
        add(Line.Resource(R.string.guide_help_no_family))
        add(Line.Resource(R.string.guide_call_helpline))
        add(Line.Resource(R.string.guide_helpline_hint))
    }
    // Os dois contactos, com o nome de cada botão: a frase sozinha não diz de que linha é.
    if (step == ScamStep.REPORT) {
        add(Line.Resource(R.string.guide_call_helpline))
        add(Line.Resource(R.string.guide_helpline_hint))
        add(Line.Resource(R.string.guide_report_online))
        add(Line.Resource(R.string.guide_report_online_hint))
    }
}
