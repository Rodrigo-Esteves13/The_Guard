package com.theguard.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class BackActionTest {
    private fun back(
        screen: Screen,
        hasAnswer: Boolean = false,
        guideAtFirstStep: Boolean = true,
    ) = backAction(screen, hasAnswer, guideAtFirstStep)

    @Test
    fun `com uma resposta volta a mensagem, sem a apagar`() {
        assertEquals(BackAction.EDIT_MESSAGE, back(Screen.ANALYSIS, hasAnswer = true))
    }

    @Test
    fun `na analise sem resposta recua um ecra`() {
        assertEquals(BackAction.PREVIOUS_SCREEN, back(Screen.ANALYSIS, hasAnswer = false))
    }

    @Test
    fun `no guia volta ao passo anterior, e na pergunta inicial recua um ecra`() {
        assertEquals(BackAction.PREVIOUS_STEP, back(Screen.SCAM_GUIDE, guideAtFirstStep = false))
        assertEquals(BackAction.PREVIOUS_SCREEN, back(Screen.SCAM_GUIDE, guideAtFirstStep = true))
    }

    @Test
    fun `a familia recua um ecra`() {
        assertEquals(BackAction.PREVIOUS_SCREEN, back(Screen.FAMILY_CHECK))
    }

    @Test
    fun `nos outros ecras recua um ecra`() {
        for (screen in listOf(Screen.ARENA, Screen.SETTINGS)) {
            assertEquals(
                screen.name,
                BackAction.PREVIOUS_SCREEN,
                back(screen, hasAnswer = true, guideAtFirstStep = false),
            )
        }
    }
}
