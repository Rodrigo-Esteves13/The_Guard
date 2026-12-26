package com.theguard.ui.screens

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.family.INTERNET_SAFE_HELPLINE
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import com.theguard.ui.analysis.CHECKED_LINE_TAG
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val ORDINARY = "Ola mae, ja sai do trabalho e vou a caminho."

/** O que o resultado dá para quem tem a letra grande e para quem não viu alerta. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class ResultHelpTest {
    @get:Rule
    val screen = ScreenRule()

    private fun shared(text: String): AppUnderTest {
        val app = AppUnderTest(screen.compose)
        app.analysis.onShared(SharedInput.Text(text))
        app.navigation.onShared(SharedInput.Text(text))
        app.open()
        return app
    }

    private fun lines() =
        screen.compose.onAllNodesWithTag(CHECKED_LINE_TAG).fetchSemanticsNodes()

    @Test
    fun `no passo de pedir ajuda ha a linha para quem nao quer falar com a familia`() {
        val progress = MemoryProgress().apply { save(ScamStep.ASK_FOR_HELP.name) }
        val app = AppUnderTest(screen.compose, progress = progress)
        app.navigation.open(Screen.SCAM_GUIDE)
        app.open()

        screen.compose.onNodeWithText(string(R.string.guide_help_no_family)).assertExists()
        screen.compose.onNodeWithText(string(R.string.guide_report_online)).assertDoesNotExist()
        app.click(R.string.guide_call_helpline)

        val dialed = shadowOf(ApplicationProvider.getApplicationContext<Application>())
            .nextStartedActivity
        assertEquals(Intent.ACTION_DIAL, dialed.action)
        assertEquals("tel:$INTERNET_SAFE_HELPLINE", Uri.decode(dialed.dataString))
    }

    @Test
    fun `nas Definicoes a letra e a voz vem antes de quem ajuda, aspeto e lingua`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.SETTINGS)
        app.open()

        val order = listOf(
            R.string.settings_text_size,
            R.string.settings_voice,
            R.string.settings_relative,
            R.string.settings_appearance,
            R.string.settings_language,
        ).map { screen.compose.onNodeWithText(string(it)).fetchSemanticsNode().positionInRoot.y }

        assertEquals(order.sorted(), order)
    }

    @Test
    fun `com letra normal nao ha linha a mais`() {
        shared(SCAM)

        assertEquals(0, lines().size)
        screen.compose.onNodeWithText(string(R.string.result_checked, SCAM)).assertExists()
    }

    @Test
    @Config(qualifiers = NARROW_PORTUGUESE, fontScale = 2f)
    fun `com letra grande a linha fica por cima do veredito e o TalkBack nao a le`() {
        shared(SCAM)

        val line = screen.compose.onNodeWithTag(CHECKED_LINE_TAG)
        line.assertIsDisplayed()
        val node = line.fetchSemanticsNode()
        // So a etiqueta do teste: sem texto, nao ha nada para ler.
        assertEquals(1, node.config.count())
        val title = screen.compose.onNodeWithText(string(R.string.result_alert_title))
        title.assertIsDisplayed()
        assert(node.boundsInRoot.bottom <= title.fetchSemanticsNode().boundsInRoot.top)
        screen.compose.onNodeWithText(string(R.string.result_checked, SCAM)).assertExists()
    }

    @Test
    fun `sem sinais leva a E mesmo da familia e voltar encontra o resultado`() {
        val app = shared(ORDINARY)
        screen.compose.onNodeWithText(string(R.string.result_no_alert_title)).assertExists()

        app.click(R.string.family_check_title)
        assertEquals(Screen.FAMILY_CHECK, app.navigation.screen)
        app.pressBack()

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        screen.compose.onNodeWithText(string(R.string.result_no_alert_title)).assertExists()
    }
}
