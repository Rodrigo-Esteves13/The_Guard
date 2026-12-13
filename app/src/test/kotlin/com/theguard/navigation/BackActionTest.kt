package com.theguard.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class BackActionTest {
    private fun back(
        screen: Screen,
        hasAnswer: Boolean = false,
        guideAtFirstStep: Boolean = true,
        openedFromResult: Boolean = false,
    ) = backAction(screen, hasAnswer, guideAtFirstStep, openedFromResult)

    @Test
    fun `com uma resposta volta a mensagem, sem a apagar`() {
        assertEquals(BackAction.EDIT_MESSAGE, back(Screen.ANALYSIS, hasAnswer = true))
    }

    @Test
    fun `na analise sem resposta vai ao inicio`() {
        assertEquals(BackAction.HOME, back(Screen.ANALYSIS, hasAnswer = false))
    }

    @Test
    fun `no guia volta ao passo anterior, e no primeiro vai ao inicio`() {
        assertEquals(BackAction.PREVIOUS_STEP, back(Screen.SCAM_GUIDE, guideAtFirstStep = false))
        assertEquals(BackAction.HOME, back(Screen.SCAM_GUIDE, guideAtFirstStep = true))
    }

    @Test
    fun `a familia aberta a partir da resposta volta a resposta`() {
        assertEquals(BackAction.BACK_TO_RESULT, back(Screen.FAMILY_CHECK, openedFromResult = true))
        assertEquals(BackAction.HOME, back(Screen.FAMILY_CHECK, openedFromResult = false))
    }

    @Test
    fun `o guia aberto a partir da resposta volta a ela so a partir da pergunta inicial`() {
        assertEquals(
            BackAction.BACK_TO_RESULT,
            back(Screen.SCAM_GUIDE, guideAtFirstStep = true, openedFromResult = true),
        )
        // A meio do guia, o voltar continua a recuar um passo.
        assertEquals(
            BackAction.PREVIOUS_STEP,
            back(Screen.SCAM_GUIDE, guideAtFirstStep = false, openedFromResult = true),
        )
    }

    @Test
    fun `nos outros ecras vai ao inicio`() {
        for (screen in listOf(Screen.ARENA, Screen.SETTINGS)) {
            assertEquals(screen.name, BackAction.HOME, back(screen, hasAnswer = true, guideAtFirstStep = false))
        }
    }
}
