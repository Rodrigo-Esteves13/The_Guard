package com.theguard.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.detect.appDetector
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.SavedRelative
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.analysis.ShareResultButton
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.family.CallParts
import com.theguard.ui.settings.RelativeSettings
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private val Rui = SavedRelative("Rui (filho)", "910000000")
private val Ana = SavedRelative("Ana (vizinha)", "910000001")
private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val ORDINARY = "Levas o pao para o jantar?"
private const val DOUBLE_FONT = 2f
private val MinTouchTarget = 48.dp

/**
 * Os ecrãs com zero, uma e duas pessoas guardadas. Com zero ou uma, são exatamente os de antes:
 * nenhum texto da segunda pessoa aparece.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class SecondPersonScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()

    private fun save(vararg people: SavedRelative) {
        val store = PreferencesRelativeStore(context)
        people.getOrNull(0)?.let(store::save)
        people.getOrNull(1)?.let(store::saveSecond)
    }

    private fun show(fontScale: Float = 1f, content: @Composable () -> Unit) {
        screen.compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
                GuardTheme { content() }
            }
        }
    }

    private fun callText(person: SavedRelative) = string(R.string.call_relative, person.name)

    private fun smsText(person: SavedRelative) = string(R.string.sms_send, person.name)

    private fun count(text: String) = screen.compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    @Test
    fun `sem ninguem guardado o botao de ligar e o de sempre`() {
        show { CallFamilyButton() }

        screen.compose.onNodeWithText(string(R.string.call_family)).assertIsDisplayed()
        assertEquals(0, count(callText(Ana)))
    }

    @Test
    fun `com uma pessoa so ha o botao dela e o ligar a outra pessoa`() {
        save(Rui)
        show { CallFamilyButton() }

        assertEquals(1, count(callText(Rui)))
        assertEquals(1, count(string(R.string.call_other)))
        assertEquals(0, count(callText(Ana)))
    }

    @Test
    fun `com duas pessoas ha ligar a cada uma`() {
        save(Rui, Ana)
        show { CallFamilyButton() }

        assertEquals(1, count(callText(Rui)))
        assertEquals(1, count(callText(Ana)))
        assertEquals(1, count(string(R.string.call_other)))
    }

    @Test
    fun `o botao preso ao fundo e so o da primeira`() {
        save(Rui, Ana)
        show { CallFamilyButton(parts = CallParts.MAIN) }

        assertEquals(1, count(callText(Rui)))
        assertEquals(0, count(callText(Ana)))
    }

    @Test
    fun `a parte da segunda pessoa nao desenha nada com zero ou uma pessoa`() {
        save(Rui)
        show { CallFamilyButton(parts = CallParts.SECOND) }

        assertEquals(0, screen.compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
    }

    @Test
    fun `num alerta com duas pessoas a segunda fica no conteudo e a primeira so no fundo`() {
        save(Rui, Ana)
        val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))
        viewModel.onMessageChange(SCAM)
        viewModel.analyze()
        show {
            AnalysisScreen(
                state = viewModel.state,
                onMessageChange = viewModel::onMessageChange,
                onAnalyze = viewModel::analyze,
                onPaste = viewModel::paste,
                onClear = viewModel::clear,
                familyCall = { CallFamilyButton() },
                secondCall = { CallFamilyButton(parts = CallParts.SECOND) },
                quickCall = { problem ->
                    CallFamilyButton(parts = CallParts.MAIN, problemState = problem)
                },
            )
        }

        assertEquals("a primeira so uma vez, presa no fundo", 1, count(callText(Rui)))
        assertEquals(1, count(callText(Ana)))
        screen.compose.onNodeWithText(callText(Rui)).assertIsDisplayed()
    }

    @Test
    fun `num alerta com uma pessoa nao aparece a segunda`() {
        save(Rui)
        val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))
        viewModel.onMessageChange(SCAM)
        viewModel.analyze()
        show {
            AnalysisScreen(
                state = viewModel.state,
                onMessageChange = viewModel::onMessageChange,
                onAnalyze = viewModel::analyze,
                onPaste = viewModel::paste,
                onClear = viewModel::clear,
                familyCall = { CallFamilyButton() },
                secondCall = { CallFamilyButton(parts = CallParts.SECOND) },
                quickCall = { problem ->
                    CallFamilyButton(parts = CallParts.MAIN, problemState = problem)
                },
            )
        }

        assertEquals(1, count(callText(Rui)))
        assertEquals(0, count(callText(Ana)))
    }

    @Test
    fun `sem alerta com duas pessoas ha as duas por baixo do resultado`() {
        save(Rui, Ana)
        val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))
        viewModel.onMessageChange(ORDINARY)
        viewModel.analyze()
        show {
            AnalysisScreen(
                state = viewModel.state,
                onMessageChange = viewModel::onMessageChange,
                onAnalyze = viewModel::analyze,
                onPaste = viewModel::paste,
                onClear = viewModel::clear,
                familyCall = { CallFamilyButton() },
                secondCall = { CallFamilyButton(parts = CallParts.SECOND) },
                quickCall = { problem ->
                    CallFamilyButton(parts = CallParts.MAIN, problemState = problem)
                },
            )
        }

        assertEquals(1, count(callText(Rui)))
        assertEquals(1, count(callText(Ana)))
    }

    private fun showShare(message: String) {
        val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))
        viewModel.onMessageChange(message)
        viewModel.analyze()
        show { ShareResultButton(viewModel.state.result!!, message) }
    }

    private fun startedSms(): String? =
        shadowOf(context).nextStartedActivity?.data?.toString()

    @Test
    fun `com duas pessoas ha um SMS para cada e cada um vai para o numero dela`() {
        save(Rui, Ana)
        showShare(SCAM)

        screen.compose.onNodeWithText(smsText(Rui)).performClick()
        assertEquals("smsto:910000000", startedSms())

        screen.compose.onNodeWithText(smsText(Ana)).performClick()
        assertEquals("smsto:910000001", startedSms())
    }

    @Test
    fun `o SMS ao familiar vai sem o link nem o codigo`() {
        save(Rui)
        showShare("Pague em https://exemplo-inventado.example/x. O seu código é 483920.")

        screen.compose.onNodeWithText(smsText(Rui)).performClick()

        val body = shadowOf(context).nextStartedActivity!!.getStringExtra("sms_body")!!
        assertTrue(body, string(R.string.share_link_removed) in body)
        assertFalse(body, "exemplo-inventado" in body)
        assertFalse(body, "483920" in body)
    }

    @Test
    fun `com uma pessoa ha um so SMS`() {
        save(Rui)
        showShare(SCAM)

        assertEquals(1, count(smsText(Rui)))
        assertEquals(0, count(smsText(Ana)))
    }

    @Test
    fun `sem ninguem nao ha SMS`() {
        showShare(SCAM)

        screen.compose.onAllNodesWithText("SMS", substring = true).assertCountEquals(0)
    }

    @Composable
    private fun SettingsColumn() {
        Column(Modifier.verticalScroll(rememberScrollState())) { RelativeSettings() }
    }

    @Test
    fun `nas definicoes a segunda pessoa so aparece com a primeira guardada`() {
        show { SettingsColumn() }

        assertEquals(0, count(string(R.string.second_title)))
    }

    @Test
    fun `nas definicoes com a primeira ha a segunda com a explicacao`() {
        save(Rui)
        show { SettingsColumn() }

        assertEquals(1, count(string(R.string.second_title)))
        assertEquals(1, count(string(R.string.second_help)))
        assertEquals(1, count(string(R.string.second_choose)))
    }

    @Test
    fun `apagar a primeira com uma segunda guardada pergunta e promove a segunda`() {
        save(Rui, Ana)
        show { SettingsColumn() }

        screen.compose.onNodeWithText(string(R.string.settings_relative_forget)).performScrollTo().performClick()
        // A pergunta avisa que a segunda passa a primeira.
        screen.compose.onNodeWithText(string(R.string.second_forget_first_question)).assertExists()
        screen.compose.onNodeWithText(string(R.string.settings_relative_forget_yes)).performClick()
        screen.compose.waitForIdle()

        val store = PreferencesRelativeStore(context)
        assertEquals(Ana, store.load())
        assertEquals(null, store.loadSecond())
        // O cartão da segunda volta a ser o de escolher.
        assertEquals(1, count(string(R.string.second_choose)))
    }

    @Test
    fun `trocar a segunda pergunta primeiro e o nao deixa tudo igual`() {
        save(Rui, Ana)
        show { SettingsColumn() }

        screen.compose.onNodeWithText(string(R.string.second_change)).performScrollTo().performClick()
        screen.compose.onNodeWithText(string(R.string.second_change_question)).assertExists()
        screen.compose.onNodeWithText(string(R.string.confirm_no)).performClick()
        screen.compose.waitForIdle()

        assertEquals(Ana, PreferencesRelativeStore(context).loadSecond())
    }

    @Test
    fun `apagar a segunda pergunta primeiro`() {
        save(Rui, Ana)
        show { SettingsColumn() }

        screen.compose.onNodeWithText(string(R.string.second_forget)).performScrollTo().performClick()
        screen.compose.onNodeWithText(string(R.string.second_forget_question)).assertExists()
        screen.compose.onNodeWithText(string(R.string.settings_relative_forget_yes)).performClick()
        screen.compose.waitForIdle()

        assertEquals(Rui, PreferencesRelativeStore(context).load())
        assertEquals(null, PreferencesRelativeStore(context).loadSecond())
    }

    @Test
    fun `dizer que nao ao apagar mantem as duas pessoas`() {
        save(Rui, Ana)
        show { SettingsColumn() }

        screen.compose.onNodeWithText(string(R.string.settings_relative_forget)).performScrollTo().performClick()
        screen.compose.onNodeWithText(string(R.string.confirm_no)).performClick()
        screen.compose.waitForIdle()

        assertEquals(Rui, PreferencesRelativeStore(context).load())
        assertEquals(Ana, PreferencesRelativeStore(context).loadSecond())
    }

    @Test
    fun `com duas pessoas e a letra no dobro os botoes tem 48 dp ou mais`() {
        save(Rui, Ana)
        show(fontScale = DOUBLE_FONT) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CallFamilyButton()
                RelativeSettings()
            }
        }

        val density = context.resources.displayMetrics.density
        val clickable = screen.compose.onAllNodes(hasClickAction())
        val total = clickable.fetchSemanticsNodes().size
        assertTrue(total >= 6)
        repeat(total) { index ->
            val height = clickable[index].fetchSemanticsNode().size.height / density
            assertTrue("alvo $index com $height dp", height >= MinTouchTarget.value)
        }
    }
}
