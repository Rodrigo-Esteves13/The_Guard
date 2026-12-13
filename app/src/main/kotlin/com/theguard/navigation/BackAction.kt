package com.theguard.navigation

/** O que faz o voltar do telemóvel (botão ou gesto). */
enum class BackAction {
    /** Ir para o início, como o botão "Voltar ao início". */
    HOME,

    /** Tirar a resposta e voltar ao campo, com a mensagem lá. */
    EDIT_MESSAGE,

    /** No guia "Já caí numa burla": o passo anterior. */
    PREVIOUS_STEP,

    /** Regressar à resposta de onde se veio. */
    BACK_TO_RESULT,
}

/**
 * Decide o que faz o voltar do telemóvel. Como nas outras apps, recua um passo e não deita fora
 * o trabalho: uma resposta, o passo do guia.
 *
 * @param hasAnswer há uma resposta no ecrã "Isto é burla?" (com alerta ou sem ele).
 * @param guideAtFirstStep o guia está na pergunta inicial ("O que aconteceu?").
 * @param openedFromResult o ecrã atual foi aberto a partir de uma resposta: "É mesmo da
 * família?" ou, pelo botão "Já paguei ou carreguei no link", o guia "Já caí numa burla".
 */
fun backAction(
    screen: Screen,
    hasAnswer: Boolean,
    guideAtFirstStep: Boolean,
    openedFromResult: Boolean,
): BackAction = when {
    screen == Screen.ANALYSIS && hasAnswer -> BackAction.EDIT_MESSAGE
    // No guia, primeiro recua-se passo a passo; só da pergunta inicial é que se sai dele.
    screen == Screen.SCAM_GUIDE && !guideAtFirstStep -> BackAction.PREVIOUS_STEP
    screen in screensOpenedFromResult && openedFromResult -> BackAction.BACK_TO_RESULT
    else -> BackAction.HOME
}

/** Os ecrãs que a resposta de "Isto é burla?" pode abrir. */
private val screensOpenedFromResult = setOf(Screen.FAMILY_CHECK, Screen.SCAM_GUIDE)
