package com.theguard.ui.screens

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.detect.appDetector
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.family.FamilyCheckScreen
import com.theguard.ui.scams.KnownScamsScreen
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val MinTouchTarget = 48.dp
private const val DOUBLE_FONT = 2f
private const val SCREEN_WIDTH_DP = 320f

/**
 * Num ecrã estreito (320 dp) e com a letra no dobro, os botões principais aparecem e têm pelo
 * menos 48 dp de altura, o mínimo do Android para um alvo de toque.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class ReadableButtonsTest {
    @get:Rule
    val screen = ScreenRule()

    private fun show(content: @Composable () -> Unit) {
        screen.compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, DOUBLE_FONT)) {
                GuardTheme { content() }
            }
        }
    }

    /**
     * Tudo o que se carrega no ecrã tem a altura mínima, e nada passa da largura do ecrã. Mede-se
     * o tamanho do próprio botão, e não o que se vê: um botão mais abaixo, fora do ecrã, também conta.
     */
    private fun assertTouchTargetsBigEnough() {
        val density = ApplicationProvider.getApplicationContext<Application>().resources.displayMetrics.density
        val clickable = screen.compose.onAllNodes(hasClickAction())
        val count = clickable.fetchSemanticsNodes().size
        assertTrue("o ecrã devia ter botões", count > 0)
        repeat(count) { index ->
            val node = clickable[index].fetchSemanticsNode()
            val height = node.size.height / density
            val right = (node.positionInRoot.x + node.size.width) / density
            assertTrue("alvo $index com $height dp", height >= MinTouchTarget.value)
            assertTrue("alvo $index sai do ecrã: $right dp", right <= SCREEN_WIDTH_DP)
        }
    }

    @Test
    fun `isto e burla tem o botao de colar visivel e grande`() {
        val viewModel = AnalysisViewModel(MessageAnalyzer(appDetector()))
        show {
            AnalysisScreen(
                state = viewModel.state,
                onMessageChange = viewModel::onMessageChange,
                onAnalyze = viewModel::analyze,
                onPaste = viewModel::paste,
                onClear = viewModel::clear,
            )
        }

        screen.compose.onNodeWithText(string(R.string.analysis_paste)).assertIsDisplayed()
        assertTouchTargetsBigEnough()
    }

    @Test
    fun `e mesmo da familia tem a resposta visivel e grande`() {
        show { FamilyCheckScreen(onBack = {}, onOpenGuide = {}) }

        screen.compose.onNodeWithText(string(R.string.family_check_called)).performScrollTo().assertIsDisplayed()
        assertTouchTargetsBigEnough()
    }

    @Test
    fun `burlas que andam por ai tem os cartoes grandes`() {
        show { KnownScamsScreen(onBack = {}, onOpenGuide = {}) }

        assertTouchTargetsBigEnough()
    }
}
