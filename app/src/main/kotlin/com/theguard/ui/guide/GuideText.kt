package com.theguard.ui.guide

import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.guide.ScamStep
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

/** O texto do aviso, com os nomes das aplicações de controlo remoto encontradas. */
internal fun remoteAppsLine(remoteApps: List<String>): Line = Line.Plural(
    R.plurals.guide_remote_body,
    count = remoteApps.size,
    args = listOf(remoteApps.joinToString()),
)

/**
 * O que se lê em voz alta num passo, pela ordem do ecrã.
 *
 * @param remoteApps aplicações de controlo remoto encontradas; só contam no passo do aparelho.
 * @param resumed o guia abriu a meio: lê também o convite a recomeçar.
 */
internal fun guideSpeech(
    step: ScamStep,
    remoteApps: List<String> = emptyList(),
    resumed: Boolean = false,
): List<Line> = buildList {
    val text = textOf(step)
    if (resumed) add(Line.Resource(R.string.guide_resumed))
    add(Line.Resource(R.string.guide_progress, listOf(step.ordinal + 1, ScamStep.entries.size)))
    add(Line.Resource(text.title))
    add(Line.Resource(text.body))
    if (step == ScamStep.CHECK_DEVICE && remoteApps.isNotEmpty()) {
        add(Line.Resource(R.string.guide_remote_title))
        add(remoteAppsLine(remoteApps))
    }
}
