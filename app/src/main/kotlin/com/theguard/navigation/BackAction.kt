package com.theguard.navigation

import com.theguard.clipboard.AUTO_CHECK_COPIES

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
 * Neste ecrã, uma mensagem acabada de copiar verifica-se sozinha? Só no início e em "Isto é burla?".
 * Quem está no guia "Já caí" ou noutro ecrã não perde o sítio, e quem está a escrever não perde o
 * que escreveu.
 */
internal fun checksCopies(screen: Screen, typing: Boolean): Boolean =
    AUTO_CHECK_COPIES && (screen == Screen.HOME || (screen == Screen.ANALYSIS && !typing))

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
