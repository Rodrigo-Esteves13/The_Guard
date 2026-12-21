package com.theguard.ui.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val ORDINARY = "Levas o pao para o jantar?"

/** Abre o ecrã "Isto é burla?" com o detetor de regras e olha para o que a pessoa vê. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class AnalysisScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private val viewModel = AnalysisViewModel(MessageAnalyzer(RuleDetector()))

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

    @Test
    fun `um alerta mostra o aviso e os motivos`() {
        open(SCAM)

        assertTrue(viewModel.state.result is Analysis.Alert)
        screen.compose.onNodeWithText(string(R.string.result_alert_title)).assertIsDisplayed()
        screen.compose.onNodeWithText(string(R.string.result_reasons_title)).assertExists()
        // O motivo de "mudei de número", em linguagem simples, e não o identificador.
        screen.compose.onNodeWithText(string(R.string.reason_new_number)).assertExists()
    }

    @Test
    fun `sem sinais pede para confirmar por outro canal e nunca diz seguro`() {
        open(ORDINARY)

        assertTrue(viewModel.state.result is Analysis.NoAlert)
        screen.compose.onNodeWithText(string(R.string.result_no_alert_title)).assertIsDisplayed()
        screen.compose
            .onNode(hasText(string(R.string.result_no_alert_explanation), substring = true))
            .assertExists()
        screen.compose
            .onAllNodesWithText("seguro", substring = true, ignoreCase = true)
            .assertCountEquals(0)
    }
}
