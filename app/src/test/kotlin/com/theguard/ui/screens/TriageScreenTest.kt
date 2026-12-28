package com.theguard.ui.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.theguard.R
import com.theguard.guide.Situation
import com.theguard.navigation.Screen
import com.theguard.ui.guide.answerOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** A pergunta "O que aconteceu?", aberta a partir de um alerta: é o caminho de quem já caiu. */
@RunWith(RobolectricTestRunner::class)
// Com letras a sério: só assim se mede quantas linhas ocupa cada resposta.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TriageScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private fun openFromAlert() = AppUnderTest(screen.compose).apply {
        open()
        verify(SCAM)
        click(R.string.result_already_acted)
        assertEquals(Screen.SCAM_GUIDE, navigation.screen)
    }

    private fun assertAnswersFit() {
        openFromAlert()

        val exitTop = screen.compose.onNodeWithText(string(R.string.back_home))
            .getUnclippedBoundsInRoot().top
        for (situation in Situation.entries) {
            val answer = screen.compose.onNodeWithText(string(answerOf(situation)))
                .getUnclippedBoundsInRoot()
            assertTrue("$situation acaba em ${answer.bottom}, a saida comeca em $exitTop", answer.bottom < exitTop)
        }
    }

    @Test
    @Config(qualifiers = PHONE_PORTUGUESE)
    fun `as quatro respostas veem-se sem deslocar o ecra`() = assertAnswersFit()

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h728dp-xhdpi")
    fun `em ingles tambem`() = assertAnswersFit()

    @Test
    @Config(qualifiers = PHONE_PORTUGUESE)
    fun `ha uma so saida, e o voltar do telemovel vai ao resultado`() {
        val app = openFromAlert()
        screen.compose.onAllNodesWithText(string(R.string.back_step)).assertCountEquals(0)
        screen.compose.onAllNodesWithText(string(R.string.back_home)).assertCountEquals(1)

        app.pressBack()

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
    }
}
