package com.theguard.ui.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.detect.appDetector
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val ORDINARY = "Levas o pao para o jantar?"

/** Do desenvolvimento (A0-067): o Naive Bayes não dá alerta, mas há regras que disparam. */
private const val ESCAPES =
    "FNAC Clube: O seu saldo promocional de 120,00 EUR vence hoje as 23:59. Use ja na loja " +
        "online em https://saldo.fnac-clube-pt.example"

/** A burla calma do guião da demonstração: nenhuma regra dispara, o Naive Bayes dá alerta. */
private const val CALM_SCAM =
    "Boa tarde, fala do apoio ao cliente. Quando puder, ligue-nos de volta para tratarmos de um " +
        "assunto seu."

/** Abre o ecrã "Isto é burla?" com o detetor da app e olha para o que a pessoa vê. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class AnalysisScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))

    private fun open(message: String) {
        viewModel.onMessageChange(message)
        viewModel.analyze()
        screen.compose.setContent {
            GuardTheme {
                AnalysisScreen(
                    state = viewModel.state,
                    onMessageChange = viewModel::onMessageChange,
                    onAnalyze = viewModel::analyze,
                    onPaste = viewModel::paste,
                    onClear = viewModel::clear,
                )
            }
        }
    }

    private fun more() = screen.compose.tap(string(R.string.result_more))

    @Test
    fun `um alerta mostra o aviso e, em Saber mais, os motivos`() {
        open(SCAM)

        assertTrue(viewModel.state.result is Analysis.Alert)
        screen.compose.onNodeWithText(string(R.string.result_alert_title)).assertIsDisplayed()
        screen.compose.onNodeWithText(string(R.string.result_reasons_title)).assertDoesNotExist()
        more()
        screen.compose.onNodeWithText(string(R.string.result_reasons_title)).assertExists()
        // O motivo de "mudei de número", em linguagem simples, e não o identificador.
        screen.compose.onNodeWithText(string(R.string.reason_new_number)).assertExists()
    }

    @Test
    fun `sem sinais pede para confirmar por outro canal e nunca diz seguro`() {
        open(ORDINARY)

        assertTrue(viewModel.state.result is Analysis.NoAlert)
        screen.compose.onNodeWithText(string(R.string.result_no_alert_title)).assertIsDisplayed()
        screen.compose.onNodeWithText(string(R.string.result_no_alert_now)).assertIsDisplayed()
        more()
        screen.compose
            .onNode(hasText(string(R.string.result_no_alert_explanation), substring = true))
            .assertExists()
        screen.compose
            .onAllNodesWithText("seguro", substring = true, ignoreCase = true)
            .assertCountEquals(0)
    }

    @Test
    fun `Ver menos volta a fechar, e uma mensagem nova comeca fechada`() {
        open(SCAM)
        more()
        screen.compose.tap(string(R.string.result_less))
        screen.compose.onNodeWithText(string(R.string.result_reasons_title)).assertDoesNotExist()

        more()
        screen.compose.runOnUiThread { viewModel.paste("Ola, mudei de numero. Liga para este.") }
        screen.compose.waitForIdle()

        screen.compose.onNodeWithText(string(R.string.result_more)).assertExists()
        screen.compose.onNodeWithText(string(R.string.result_reasons_title)).assertDoesNotExist()
    }

    @Test
    fun `Saber mais tem a mensagem inteira, a queixa e Acho que e verdadeira`() {
        open(SCAM)
        more()

        listOf(
            R.string.result_checked,
            R.string.result_report_title,
            R.string.result_real_think,
            R.string.result_share,
            R.string.family_check_title,
        ).forEach { screen.compose.onNodeWithText(string(it)).assertExists() }
        screen.compose.onNodeWithText(SCAM).assertExists()
    }

    @Test
    fun `sem alerta do Naive Bayes mas com regras mostra os pontos de atencao`() {
        open(ESCAPES)

        assertTrue(viewModel.state.result is Analysis.NoAlert)
        screen.compose.onNodeWithText(string(R.string.result_unsure_title)).assertIsDisplayed()
        screen.compose.onAllNodesWithText(string(R.string.result_no_alert_title)).assertCountEquals(0)
        screen.compose.onNodeWithText(string(R.string.result_no_alert_now)).assertExists()
        screen.compose.onNodeWithText(string(R.string.result_link_warning)).assertExists()
        // O aviso do link está à vista; os pontos de atenção abrem com "Saber mais".
        more()
        screen.compose.onNodeWithText(string(R.string.result_weak_signals_title)).assertExists()
        screen.compose.onNodeWithText(string(R.string.reason_urgency)).assertExists()
        screen.compose
            .onAllNodesWithText("seguro", substring = true, ignoreCase = true)
            .assertCountEquals(0)
    }

    @Test
    fun `alerta sem nenhuma regra mostra o motivo geral e nunca palavras da mensagem`() {
        open(CALM_SCAM)

        val result = viewModel.state.result
        assertTrue(result is Analysis.Alert)
        assertEquals(listOf(NaiveBayesDetector.generalReason), (result as Analysis.Alert).signals)
        screen.compose.onNodeWithText(string(R.string.result_alert_title)).assertIsDisplayed()
        more()
        screen.compose.onNodeWithText(string(R.string.reason_bayes_general)).assertExists()
        screen.compose.onAllNodesWithText("«", substring = true).assertCountEquals(0)
    }
}
