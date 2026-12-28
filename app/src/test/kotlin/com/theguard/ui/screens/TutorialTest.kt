package com.theguard.ui.screens

import android.app.Application
import android.content.ClipboardManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.appearance.TextSize
import com.theguard.clipboard.FRESH_COPY_MILLIS
import com.theguard.collect.Collector
import com.theguard.collect.NoDatabase
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.detect.appDetector
import com.theguard.navigation.Screen
import com.theguard.readStrings
import com.theguard.share.SharedInput
import com.theguard.training.Training
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.tutorial.TutorialScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val REAL = "uma mensagem verdadeira que a pessoa tinha copiado"

/** O exemplo para aprender a copiar, e a oferta na primeira abertura. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class TutorialTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int) =
        screen.compose.onAllNodesWithText(string(text)).fetchSemanticsNodes().size

    private fun hold() {
        screen.compose.onNodeWithText(string(R.string.scam_family_example))
            .performScrollTo()
            .performTouchInput { longClick(durationMillis = 1_500) }
        screen.compose.waitForIdle()
    }

    private fun clipboard() = ApplicationProvider.getApplicationContext<Application>()
        .getSystemService(ClipboardManager::class.java)
        .primaryClip?.getItemAt(0)?.text?.toString()

    @Test
    fun `do principio ao fim sem tocar na area de transferencia nem guardar nada`() {
        val collected = MemoryCollection()
        val store = MemoryTutorial()
        val app = AppUnderTest(
            screen.compose,
            collector = Collector(collected, NoDatabase),
            offer = store,
        )
        app.open()

        app.click(R.string.tutorial_try)
        // Copiada noutra app, sem voltar a esta: não estava lá quando se perguntou.
        copy(REAL)
        assertTrue(store.isAnswered())
        assertEquals(1, count(R.string.tutorial_example))
        app.click(R.string.tutorial_letters_yes)
        hold()
        assertEquals(1, count(R.string.tutorial_choose))
        app.click(R.string.tutorial_copy)
        app.click(R.string.tutorial_open_app)

        assertEquals(1, count(R.string.tutorial_warned))
        assertEquals(1, count(R.string.result_alert_title))
        assertEquals(REAL, clipboard())
        assertNull(app.analysis.state.result)
        assertFalse(collected.checkedMessage())
        app.click(R.string.tutorial_start)
        assertEquals(Screen.HOME, app.navigation.screen)
        // A mensagem verdadeira continua à espera, e é ela que o início oferece.
        assertEquals(1, count(R.string.home_verify))
        assertEquals(0, count(R.string.tutorial_offer_title))
    }

    @Test
    fun `quero maior aumenta logo ate ao maximo`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TUTORIAL)
        app.open()

        app.click(R.string.tutorial_letters_bigger)
        assertEquals(TextSize.LARGER, app.textSize)
        app.click(R.string.tutorial_letters_bigger)

        assertEquals(TextSize.LARGEST, app.textSize)
        assertEquals(1, count(R.string.tutorial_letters))
        assertEquals(0, count(R.string.tutorial_letters_bigger))
    }

    @Test
    fun `mais pequena desfaz o tamanho e nao aparece no normal`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TUTORIAL)
        app.open()
        assertEquals(0, count(R.string.tutorial_letters_smaller))

        app.click(R.string.tutorial_letters_bigger)
        app.click(R.string.tutorial_letters_smaller)

        assertEquals(TextSize.NORMAL, app.textSize)
        assertEquals(0, count(R.string.tutorial_letters_smaller))
    }

    @Test
    fun `voltar do telemovel recua um passo e no primeiro sai`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        app.click(R.string.tutorial_open)
        app.click(R.string.tutorial_letters_yes)
        hold()

        app.pressBack()
        assertEquals(1, count(R.string.tutorial_press))
        app.pressBack()
        assertEquals(1, count(R.string.tutorial_letters))
        app.pressBack()

        assertEquals(Screen.HOME, app.navigation.screen)
    }

    private fun openPress(): AppUnderTest {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TUTORIAL)
        app.open()
        app.click(R.string.tutorial_letters_yes)
        return app
    }

    private fun bubble() = screen.compose.onNodeWithText(
        string(R.string.scam_family_example),
        substring = true,
    )

    @Test
    fun `largar cedo diz logo o que faltou, e nao consigo esta la desde o inicio`() {
        val app = openPress()
        assertEquals(1, count(R.string.tutorial_show_me))
        assertEquals(0, count(R.string.tutorial_released))

        bubble().performScrollTo().performTouchInput { longClick(durationMillis = 600) }
        screen.compose.waitForIdle()

        assertEquals(1, count(R.string.tutorial_released))
        assertEquals(0, count(R.string.tutorial_press))
        app.click(R.string.tutorial_show_me)
        assertEquals(1, count(R.string.tutorial_choose))
        app.click(R.string.back_home)
        assertEquals(Screen.HOME, app.navigation.screen)
    }

    @Test
    fun `com o dedo em cima diz para nao largar e um tremor nao conta como falha`() {
        openPress()
        screen.compose.mainClock.autoAdvance = false
        bubble().performTouchInput {
            down(center)
            moveBy(Offset(30f, 30f))
        }
        screen.compose.mainClock.advanceTimeBy(300)
        assertEquals(1, count(R.string.tutorial_holding))

        screen.compose.mainClock.advanceTimeBy(1_000)
        screen.compose.mainClock.autoAdvance = true
        screen.compose.waitForIdle()

        assertEquals(1, count(R.string.tutorial_choose))
        assertEquals(0, count(R.string.tutorial_released))
    }

    @Test
    fun `ao pousar o dedo a frase sai, e a mensagem nunca muda de sitio`() {
        openPress()
        bubble().performScrollTo()
        fun top() = screen.compose.onNodeWithText(
            string(R.string.scam_family_example),
            substring = true,
            useUnmergedTree = true,
        ).getUnclippedBoundsInRoot().top
        val atStart = top()

        bubble().performTouchInput { longClick(durationMillis = 600) }
        screen.compose.waitForIdle()
        assertEquals(1, count(R.string.tutorial_released))
        assertEquals(atStart, top())

        screen.compose.mainClock.autoAdvance = false
        bubble().performTouchInput { down(center) }
        screen.compose.mainClock.advanceTimeBy(300)
        assertEquals(1, count(R.string.tutorial_holding))
        assertEquals(0, count(R.string.tutorial_released))
        assertEquals(atStart, top())
    }

    @Test
    fun `rodar o telemovel nao perde o passo`() {
        val restoration = StateRestorationTester(screen.compose)
        restoration.setContent { GuardTheme { TutorialScreen(onHome = {}, onStart = {}) } }
        screen.compose.onNodeWithText(string(R.string.tutorial_letters_yes))
            .performScrollTo()
            .performClick()

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(1, count(R.string.tutorial_press))
    }

    @Test
    fun `agora nao e respondido uma vez`() {
        val store = MemoryTutorial()
        val app = AppUnderTest(screen.compose, offer = store).apply { open() }

        app.click(R.string.tutorial_skip)

        assertTrue(store.isAnswered())
        assertEquals(1, count(R.string.home_headline))
    }

    @Test
    fun `quem abre com um texto copiado nao ve a oferta, e ela fica para outra vez`() {
        val store = MemoryTutorial()
        copy(REAL)
        val app = AppUnderTest(screen.compose, offer = store).apply { open() }

        assertEquals(0, count(R.string.tutorial_offer_title))
        assertEquals(1, count(R.string.home_verify))
        assertFalse(store.isAnswered())

        app.click(R.string.home_verify)
        app.click(R.string.back_home)
        assertEquals(1, count(R.string.tutorial_offer_title))
    }

    @Test
    fun `quem tem so uma copia antiga ve a oferta, e o inicio pergunta por ela depois`() {
        val store = MemoryTutorial()
        copy(REAL, ago = FRESH_COPY_MILLIS + 1_000)
        val app = AppUnderTest(screen.compose, offer = store).apply { open() }
        assertEquals(1, count(R.string.tutorial_offer_title))
        assertEquals(0, count(R.string.home_copied_question))

        app.click(R.string.tutorial_skip)

        assertTrue(store.isAnswered())
        assertEquals(1, count(R.string.home_copied_question))
        assertEquals(1, count(R.string.home_verify))
    }

    @Test
    fun `os textos do exemplo nao mandam carregar num botao que pode nao estar la`() {
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            val texts = readStrings(path)
            val verify = texts.getValue("home_verify").texts.getValue("")
            texts.filterKeys { it.startsWith("tutorial_") }.forEach { (name, entry) ->
                entry.texts.values.forEach { text ->
                    assertFalse("$name: $text", verify in text || "verificar»" in text || "check”" in text)
                }
            }
        }
    }

    @Test
    fun `voltar na oferta tambem conta como resposta`() {
        val store = MemoryTutorial()
        val app = AppUnderTest(screen.compose, offer = store).apply { open() }

        app.pressBack()

        assertTrue(store.isAnswered())
        assertEquals(0, count(R.string.tutorial_offer_title))
    }

    @Test
    fun `quem chega por uma partilha nao ve a oferta, nem depois no inicio`() {
        val store = MemoryTutorial()
        val app = AppUnderTest(screen.compose, offer = store)
        app.tutorial.onShare()
        app.navigation.onShared(SharedInput.Text("ola"))
        app.open()
        assertEquals(0, count(R.string.tutorial_offer_title))

        screen.compose.runOnUiThread { app.navigation.open(Screen.HOME) }
        screen.compose.waitForIdle()

        assertEquals(0, count(R.string.tutorial_offer_title))
        assertFalse(store.isAnswered())
    }

    @Test
    fun `com o guia a meio nao ha oferta`() {
        // Uma cópia antiga também não a traz.
        copy(REAL, ago = FRESH_COPY_MILLIS + 1_000)
        val progress = MemoryProgress().apply { save(com.theguard.guide.ScamStep.entries[2].name) }
        AppUnderTest(screen.compose, progress = progress, offer = MemoryTutorial()).open()

        assertEquals(0, count(R.string.tutorial_offer_title))
    }

    @Test
    fun `encontra-se em Aprender e treinar e na ajuda do inicio`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        app.click(R.string.tutorial_open)
        assertEquals(Screen.TUTORIAL, app.navigation.screen)
        app.click(R.string.back_home)

        app.openOther(R.string.scams_title)
        app.click(R.string.tutorial_open)
        app.click(R.string.back_step)

        assertEquals(Screen.KNOWN_SCAMS, app.navigation.screen)
    }

    @Test
    fun `a mensagem do exemplo da alerta e nao e das do treino`() {
        val message = string(R.string.scam_family_example)

        assertTrue(MessageAnalyzer(appDetector()).analyze(message) is Analysis.Alert)
        Training.messages.forEach { assertNotEquals(message, string(it.message)) }
    }
}
