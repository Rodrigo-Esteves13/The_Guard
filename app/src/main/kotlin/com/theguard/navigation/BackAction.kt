package com.theguard.navigation

/** O que faz o voltar do telemóvel (botão ou gesto). */
enum class BackAction {
    /** Recuar um ecrã, pelo caminho por onde se veio; do primeiro ecrã, para o início. */
    PREVIOUS_SCREEN,

    /** Tirar a resposta e voltar ao campo, com a mensagem lá. */
    EDIT_MESSAGE,

    /** No guia "Já caí numa burla": o passo anterior. */
    PREVIOUS_STEP,
}

/**
 * Decide o que faz o voltar do telemóvel. Como nas outras apps, recua um passo e não deita fora
 * o trabalho: uma resposta, o passo do guia. O resto recua um ecrã (ver [NavigationViewModel]).
 *
 * @param hasAnswer há uma resposta no ecrã "Isto é burla?" (com alerta ou sem ele).
 * @param guideAtFirstStep o guia está na pergunta inicial ("O que aconteceu?").
 */
fun backAction(
    screen: Screen,
    hasAnswer: Boolean,
    guideAtFirstStep: Boolean,
): BackAction = when {
    screen == Screen.ANALYSIS && hasAnswer -> BackAction.EDIT_MESSAGE
    // No guia, primeiro recua-se passo a passo; só da pergunta inicial é que se sai dele.
    screen == Screen.SCAM_GUIDE && !guideAtFirstStep -> BackAction.PREVIOUS_STEP
    else -> BackAction.PREVIOUS_SCREEN
}
