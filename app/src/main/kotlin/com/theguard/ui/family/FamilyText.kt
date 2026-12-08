package com.theguard.ui.family

import com.theguard.R
import com.theguard.ui.analysis.Line

// Pela ordem em que se fazem. Não há caixas para marcar: marcar tudo daria a ideia de que o
// pedido ficou confirmado, e só a pessoa ao telefone o pode confirmar.
internal val FamilyChecks = listOf(
    R.string.family_check_wait,
    R.string.family_check_known_number,
    R.string.family_check_ask,
    R.string.family_check_no_answer,
    R.string.family_check_voice,
)

/** O que se lê em voz alta neste ecrã: para quando serve e o que fazer, pela mesma ordem. */
internal fun familySpeech(): List<Line> =
    listOf(Line.Resource(R.string.family_check_intro)) + FamilyChecks.map { Line.Resource(it) }
