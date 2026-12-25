package com.theguard.ui.screens

import android.app.Application
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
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
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

private const val OLD = "Levas o pao para o jantar?"
private const val NEW = "Ola, mudei de numero. Guarda este contacto."
private const val ANALYZED = 1_000L

/** O botão "Copiou outra mensagem?" por cima de um resultado antigo. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class NewCopyScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private var time = ANALYZED
    private val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()), now = { time })
    private lateinit var view: View

    /** Copia e acerta a hora da cópia: o telemóvel falso põe a do relógio dele. */
    private fun copyAt(at: Long, clip: ClipData) {
        val clipboard = ApplicationProvider.getApplicationContext<Application>()
            .getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(clip)
        ReflectionHelpers.callInstanceMethod<Unit>(
            ClipDescription::class.java,
            clipboard.primaryClipDescription,
            "setTimestamp",
            ClassParameter.from(Long::class.javaPrimitiveType, at),
        )
        assertEquals(at, clipboard.primaryClipDescription?.timestamp)
    }

    private fun textAt(at: Long, text: String) = copyAt(at, ClipData.newPlainText("teste", text))

    /** A pessoa volta à app: a janela ganha o foco. */
    private fun comeBack() {
        screen.compose.runOnUiThread {
            ReflectionHelpers.callInstanceMethod<Unit>(
                view.viewTreeObserver,
                "dispatchOnWindowFocusChange",
                ClassParameter.from(Boolean::class.javaPrimitiveType, true),
            )
        }
        screen.compose.waitForIdle()
    }

    private fun open() {
        viewModel.onMessageChange(OLD)
        viewModel.analyze()
        screen.compose.setContent {
            view = LocalView.current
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

    private fun buttons() = screen.compose
        .onAllNodesWithText(string(R.string.analysis_check_new))
        .fetchSemanticsNodes().size

    @Test
    fun `so aparece com texto copiado depois e verifica a mensagem nova`() {
        textAt(ANALYZED - 1, OLD)
        open()
        assertEquals(0, buttons())

        textAt(ANALYZED + 1, NEW)
        comeBack()
        screen.compose.onNodeWithText(string(R.string.analysis_check_new)).assertIsDisplayed()
        // O veredito continua no primeiro ecrã.
        screen.compose.onNodeWithText(string(R.string.result_no_alert_title)).assertIsDisplayed()

        time = ANALYZED + 2
        screen.compose.onNodeWithText(string(R.string.analysis_check_new)).performClick()
        screen.compose.waitForIdle()

        assertEquals(NEW, viewModel.state.message)
        assertTrue(viewModel.state.result is Analysis.Alert)
        assertEquals(0, buttons())
    }

    @Test
    fun `uma imagem copiada depois nao mostra o botao`() {
        open()

        copyAt(
            ANALYZED + 1,
            ClipData("imagem", arrayOf("image/png"), ClipData.Item("content://imagem")),
        )
        comeBack()

        assertEquals(0, buttons())
    }

    @Test
    fun `depois de o Android fechar a app a hora volta com o resultado`() {
        viewModel.onMessageChange(OLD)
        viewModel.analyze()
        val saved = viewModel.savedResult()
        val restored = AnalysisViewModel(MessageAnalyzer(appDetector()))

        restored.restoreResult(saved)

        assertEquals(ANALYZED, restored.state.analyzedAt)
        assertEquals("", restored.state.message)
    }
}
