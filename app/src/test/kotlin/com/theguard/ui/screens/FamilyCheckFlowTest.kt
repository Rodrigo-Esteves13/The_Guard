package com.theguard.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.collect.NoDatabase
import com.theguard.guide.ScamGuide
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.Screen
import com.theguard.speech.Speaker
import com.theguard.speech.SpeechEngine
import com.theguard.ui.GuardApp
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.helper.HelperViewModel
import com.theguard.ui.theme.GuardTheme
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Uma voz que não fala: estes testes não ouvem nada. */
private object SilentEngine : SpeechEngine {
    override fun prepare(onReady: (Boolean) -> Unit) = onReady(false)

    override fun speak(text: String, onFinished: (Boolean) -> Unit): Boolean = false

    override fun setSlow(slow: Boolean) = Unit

    override fun stop() = Unit

    override fun shutdown() = Unit
}

/**
 * A app inteira (`GuardApp`) com armazéns em memória, para provar o percurso entre ecrãs:
 * quem vai de "É mesmo da família?" ao guia e volta encontra a pergunta onde a deixou.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class FamilyCheckFlowTest {
    @get:Rule
    val screen = ScreenRule()

    private val navigation = NavigationViewModel()

    private fun openApp() {
        val analysis = AnalysisViewModel(MessageAnalyzer(RuleDetector()))
        val arena = ArenaViewModel { error("a arena nao se abre neste teste") }
        val guide = ScamGuide(MemoryProgress())
        val speaker = Speaker(SilentEngine)
        val collector = Collector(MemoryCollection(), NoDatabase)
        val helper = HelperViewModel(MemoryRelatives(), AnsweredPrompt())
        screen.compose.setContent {
            GuardTheme {
                GuardApp(
                    navigation = navigation,
                    analysis = analysis,
                    arena = arena,
                    guide = guide,
                    speaker = speaker,
                    collector = collector,
                    helper = helper,
                    onLanguage = {},
                )
            }
        }
    }

    private fun ComposeContentTestRule.click(text: Int) {
        onNodeWithText(string(text)).performClick()
        waitForIdle()
    }

    @Test
    fun `a familia mantem a resposta depois de ir ao guia e voltar`() {
        navigation.open(Screen.FAMILY_CHECK)
        openApp()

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
