package com.theguard.ui.family

import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.family.FamilyCheck
import com.theguard.ui.analysis.Line

/**
 * Textos de cada ponto da verificação "É mesmo da família?". O ecrã e a leitura em voz alta
 * usam os mesmos.
 *
 * @property title a pergunta ou o resultado; nulo no início, que é só uma instrução.
 * @property body o que se lê por baixo do título, pela ordem do ecrã.
 * @property yes a resposta "sim" (no início, "Já liguei"); nula nos resultados.
 * @property no a resposta "não"; nula no início e nos resultados.
 */
internal data class FamilyCheckText(
    @StringRes val title: Int?,
    val body: List<Int>,
    @StringRes val yes: Int?,
    @StringRes val no: Int?,
) {
    /**
     * Uma pergunta com duas respostas. As duas têm de se ver sem deslocar, mesmo com a letra
     * grande, por isso o texto por cima delas é curto (há um teste).
     */
    val isQuestion: Boolean get() = no != null
}

/** Textos de cada ponto. O `when` obriga a dar texto a um ponto novo. */
internal fun familyTextOf(check: FamilyCheck): FamilyCheckText = when (check) {
    FamilyCheck.CALL_OLD_NUMBER -> FamilyCheckText(
        title = null,
        // O aviso de não enviar já, antes de tudo; depois o que fazer.
        body = listOf(R.string.family_check_wait, R.string.family_check_known_number),
        yes = R.string.family_check_called,
        no = null,
    )
    FamilyCheck.DID_ANSWER -> FamilyCheckText(
        title = R.string.family_check_question_answered,
        body = emptyList(),
        yes = R.string.family_check_yes_answered,
        no = R.string.family_check_no_answered,
    )
    // A voz pode ser copiada: o aviso vem com a pergunta sobre quem fez o pedido.
    FamilyCheck.WAS_THEM -> FamilyCheckText(
        title = R.string.family_check_question_request,
        body = listOf(R.string.family_check_voice),
        yes = R.string.family_check_yes_request,
        no = R.string.family_check_no_request,
    )
    FamilyCheck.NO_ANSWER -> FamilyCheckText(
        title = R.string.family_check_result_no_answer_title,
        body = listOf(R.string.family_check_no_answer, R.string.family_check_wait),
        yes = null,
        no = null,
    )
    FamilyCheck.SCAM -> FamilyCheckText(
        title = R.string.family_check_result_scam_title,
        body = listOf(R.string.family_check_result_scam),
        yes = null,
        no = null,
    )
    FamilyCheck.CONFIRMED -> FamilyCheckText(
        title = R.string.family_check_result_confirmed_title,
        body = listOf(R.string.family_check_result_confirmed),
        yes = null,
        no = null,
    )
}

/**
 * O que se lê em voz alta num ponto, pela ordem do ecrã: no início a explicação do ecrã, depois
 * o título, o texto e as respostas que se podem escolher.
 */
internal fun familySpeech(check: FamilyCheck): List<Line> {
    val text = familyTextOf(check)
    val intro = if (check.isFirst) listOf(R.string.family_check_intro) else emptyList()
    return (intro + listOfNotNull(text.title) + text.body + listOfNotNull(text.yes, text.no))
        .map { Line.Resource(it) }
}
