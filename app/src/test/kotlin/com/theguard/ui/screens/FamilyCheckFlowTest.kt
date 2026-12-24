package com.theguard.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.theguard.R
import com.theguard.navigation.Screen
import com.theguard.ui.GuardApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config


/**
 * A app inteira (`GuardApp`) com armazéns em memória, para provar o percurso entre ecrãs:
 * quem vai de "É mesmo da família?" ao guia e volta encontra a pergunta onde a deixou.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class FamilyCheckFlowTest {
    @get:Rule
    val screen = ScreenRule()

    private fun ComposeContentTestRule.click(text: Int) {
        onNodeWithText(string(text)).performClick()
        waitForIdle()
    }

    @Test
    fun `a familia mantem a resposta depois de ir ao guia e voltar`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.FAMILY_CHECK)
        app.open()

        screen.compose.click(R.string.family_check_called)
        screen.compose.click(R.string.family_check_yes_answered)
        screen.compose.onNodeWithText(string(R.string.family_check_question_request)).assertIsDisplayed()

        // Vai ao guia "Já caí numa burla" e volta com o botão "Voltar".
        screen.compose.click(R.string.family_check_already_sent)
        screen.compose.onNodeWithText(string(R.string.family_check_question_request)).assertDoesNotExist()
        screen.compose.click(R.string.back_step)

        screen.compose.onNodeWithText(string(R.string.family_check_question_request)).assertIsDisplayed()
    }
}
