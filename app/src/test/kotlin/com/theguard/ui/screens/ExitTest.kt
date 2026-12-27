package com.theguard.ui.screens

import android.app.Application
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.family.HelperPromptStore
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** A distância entre o fundo da saída e o fundo do ecrã: a margem da barra. */
private const val BOTTOM_MARGIN_DP = 8f

private fun ScreenRule.exitFromBottom(text: Int): Float {
    val exit = compose.onNodeWithText(string(text))
    // À vista sem deslocar: está fora do que desliza.
    exit.assertIsDisplayed()
    val node = exit.fetchSemanticsNode()
    val root = generateSequence(node) { it.parent }.last()
    return (root.boundsInRoot.bottom - node.boundsInRoot.bottom) / node.layoutInfo.density.density
}

/** Em todos os ecrãs menos o início, "Voltar ao início" está à vista, no mesmo sítio de baixo. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExitTest(private val opened: Screen) {
    @get:Rule
    val screen = ScreenRule()

    private fun leaves(app: AppUnderTest = AppUnderTest(screen.compose)) {
        app.navigation.open(opened)
        app.open()

        assertEquals(BOTTOM_MARGIN_DP, screen.exitFromBottom(R.string.back_home), 0.5f)
        app.click(R.string.back_home)

        assertEquals(Screen.HOME, app.navigation.screen)
    }

    @Test
    @Config(qualifiers = NARROW_PORTUGUESE)
    fun `a saida esta a vista e leva ao inicio`() = leaves()

    @Test
    @Config(qualifiers = NARROW_PORTUGUESE, fontScale = 2f)
    fun `com a letra no dobro tambem`() = leaves()

    @Test
    @Config(qualifiers = "pt-rPT-w640dp-h320dp-land-xhdpi")
    fun `com o telemovel deitado tambem`() = leaves()

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun screens(): List<Screen> = Screen.entries - Screen.HOME
    }
}

/** A saída nos ecrãs que mudam por dentro e nas perguntas que substituem o início. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE, fontScale = 2f)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExitFromQuestionsTest {
    @get:Rule
    val screen = ScreenRule()

    private object NewPrompt : HelperPromptStore {
        override fun isAnswered(): Boolean = false

        override fun markAnswered() = Unit
    }

    private fun assertExit(text: Int) =
        assertEquals(BOTTOM_MARGIN_DP, screen.exitFromBottom(text), 0.5f)

    private fun AppUnderTest.share(text: String) {
        analysis.onShared(SharedInput.Text(text))
        navigation.onShared(SharedInput.Text(text))
    }

    @Test
    fun `num resultado e num passo do guia a saida continua la`() {
        val progress = MemoryProgress().apply { save(ScamStep.entries[2].name) }
        val app = AppUnderTest(screen.compose, progress = progress)
        app.share(SCAM)
        app.open()
        assertExit(R.string.back_home)
        app.click(R.string.result_more)
        assertExit(R.string.back_home)

        app.click(R.string.result_already_acted)
        assertEquals(Screen.SCAM_GUIDE, app.navigation.screen)
        assertExit(R.string.back_home)
    }

    @Test
    fun `com o TalkBack ligado a saida vai no fim do ecra, depois de todos os botoes`() {
        val manager = ApplicationProvider.getApplicationContext<Application>()
            .getSystemService(AccessibilityManager::class.java)
        shadowOf(manager).setTouchExplorationEnabled(true)
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.FAMILY_CHECK)
        app.open()

        // Dentro do que desliza, e a última coisa que lá está.
        val last = screen.compose.onNode(hasScrollAction()).onChildren().onLast()
        last.assertTextEquals(string(R.string.back_home))
        app.click(R.string.back_home)
        assertEquals(Screen.HOME, app.navigation.screen)
    }

    @Test
    fun `na oferta do exemplo a saida e Agora nao`() {
        AppUnderTest(screen.compose, offer = MemoryTutorial()).open()

        assertExit(R.string.tutorial_skip)
    }

    @Test
    fun `em Quem o ajuda a saida e Mais tarde`() {
        val app = AppUnderTest(screen.compose, answers = NewPrompt)
        app.share(SCAM)
        app.open()
        app.click(R.string.back_home)

        assertExit(R.string.helper_later)
    }

    @Test
    fun `sair da pergunta de guardar mensagens nao conta como resposta`() {
        val app = AppUnderTest(
            screen.compose,
            collector = Collector(MemoryCollection(), AvailableSink),
        )
        app.share(SCAM)
        app.open()
        app.click(R.string.back_home)
        screen.compose.onNodeWithText(string(R.string.consent_question)).assertExists()

        assertExit(R.string.back_home)
        app.click(R.string.back_home)

        screen.compose.onNodeWithText(string(R.string.consent_question)).assertDoesNotExist()
        assertNull(app.collector.consent)
    }
}
