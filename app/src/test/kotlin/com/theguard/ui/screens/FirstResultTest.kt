package com.theguard.ui.screens

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.collect.Feedback
import com.theguard.collect.Sample
import com.theguard.collect.SampleSink
import com.theguard.family.HelperPromptStore
import com.theguard.family.PickedContact
import com.theguard.family.SavedRelative
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** Uma instalação nova: ninguém respondeu ainda a "Quem o ajuda?". */
private class FreshPrompt : HelperPromptStore {
    private var answered = false

    override fun isAnswered(): Boolean = answered

    override fun markAnswered() {
        answered = true
    }
}

/** Uma base de dados que existe e não envia nada, para a pergunta de guardar mensagens aparecer. */
internal object AvailableSink : SampleSink {
    override val available = true

    override fun send(sample: Sample, onRejected: (String) -> Unit): String = "id"

    override fun answer(id: String, feedback: Feedback) = Unit

    override fun delete(id: String) = Unit

    override fun resume() = Unit
}

/** "Quem o ajuda?" nunca aparece ao abrir a app: só ao voltar de um resultado ou após o exemplo. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class FirstResultTest {
    @get:Rule
    val screen = ScreenRule()

    private fun assertHelper(shown: Boolean) {
        val nodes = screen.compose.onAllNodesWithText(string(R.string.helper_title))
            .fetchSemanticsNodes()
        assertEquals(shown, nodes.isNotEmpty())
    }

    private fun AppUnderTest.share(text: String) {
        analysis.onShared(SharedInput.Text(text))
        navigation.onShared(SharedInput.Text(text))
    }

    @Test
    fun `aparece ao voltar ao inicio do primeiro resultado, uma so vez`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }
        assertHelper(false)

        app.verify(SCAM)
        assertHelper(false)

        app.click(R.string.back_home)
        assertHelper(true)

        app.click(R.string.helper_later)
        assertHelper(false)
        app.verify(SCAM)
        app.click(R.string.back_home)
        assertHelper(false)
    }

    @Test
    fun `quem traz outra mensagem copiada ve o botao de a verificar, e nao a pergunta`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }
        app.verify(SCAM)
        copy("Levas o pao para o jantar?")

        app.click(R.string.back_home)

        assertHelper(false)
        screen.compose.onNodeWithText(string(R.string.home_verify)).assertExists()
    }

    @Test
    fun `com a primeira abertura por Partilhar o resultado vem primeiro`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt())
        app.share(SCAM)
        app.open()

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        assertHelper(false)
        app.click(R.string.back_home)
        assertHelper(true)
    }

    @Test
    fun `primeiro o familiar e depois a pergunta de guardar mensagens`() {
        val app = AppUnderTest(
            screen.compose,
            answers = FreshPrompt(),
            collector = Collector(MemoryCollection(), AvailableSink),
        )
        app.share(SCAM)
        app.open()
        app.click(R.string.back_home)

        assertHelper(true)
        screen.compose.onNodeWithText(string(R.string.consent_question)).assertDoesNotExist()
        app.click(R.string.helper_later)

        screen.compose.onNodeWithText(string(R.string.consent_question)).assertExists()
    }

    @Test
    fun `quem ja escolheu um familiar nas Definicoes nao ve a pergunta`() {
        val relatives = MemoryRelatives()
        val app = AppUnderTest(screen.compose, relatives = relatives, answers = FreshPrompt())
        app.open()
        relatives.save(SavedRelative("Rui", "910000000"))

        app.verify(SCAM)
        app.click(R.string.back_home)

        assertHelper(false)
    }

    /** Volta ao início com "Quem o ajuda?" no ecrã. */
    private fun AppUnderTest.verifyAndReturn() {
        verify(SCAM)
        click(R.string.back_home)
    }

    private fun withCheckedMessage() = Collector(
        MemoryCollection().apply { markMessageChecked() },
        AvailableSink,
    )

    @Test
    fun `abrir a app com uma mensagem ja verificada mostra o inicio`() {
        AppUnderTest(screen.compose, answers = FreshPrompt(), collector = withCheckedMessage()).open()

        assertHelper(false)
        screen.compose.onNodeWithText(string(R.string.consent_question)).assertDoesNotExist()
        screen.compose.onNodeWithText(string(R.string.home_headline)).assertExists()
    }

    @Test
    fun `ir para o fundo com a pergunta por responder mostra o inicio e pergunta depois`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }
        app.verifyAndReturn()
        assertHelper(true)

        app.leave()
        app.comeBack()
        assertHelper(false)

        app.verifyAndReturn()
        assertHelper(true)
    }

    @Test
    fun `um resultado deixado no ecra quando a app saiu nao conta`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }
        app.verify(SCAM)

        app.leave()
        app.comeBack()
        app.click(R.string.back_home)

        assertHelper(false)
    }

    @Test
    fun `rodar o ecra nao tira a pergunta`() {
        val restoration = StateRestorationTester(screen.compose)
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open(restoration) }
        app.verifyAndReturn()

        restoration.emulateSavedInstanceStateRestore()

        assertHelper(true)
    }

    @Test
    fun `cancelar os contactos volta a pergunta`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }
        app.verifyAndReturn()

        app.click(R.string.helper_choose)
        app.leave()
        app.comeBack()
        app.cancelContacts()

        assertHelper(true)
        // A lista já fechou: sair da app volta a contar.
        app.leave()
        app.comeBack()
        assertHelper(false)
    }

    @Test
    fun `depois de escolher diz quem ficou e Continuar segue para a outra pergunta`() {
        val app = AppUnderTest(
            screen.compose,
            answers = FreshPrompt(),
            collector = Collector(MemoryCollection(), AvailableSink),
        ).apply { open() }
        app.verifyAndReturn()

        screen.compose.runOnUiThread { app.helper.chosen(PickedContact("Rui", "910000000")) }
        screen.compose.waitForIdle()

        screen.compose.onNodeWithText(string(R.string.helper_saved, "Rui")).assertExists()
        screen.compose.onNodeWithText(string(R.string.consent_question)).assertDoesNotExist()
        app.click(R.string.helper_continue)
        assertHelper(false)
        screen.compose.onNodeWithText(string(R.string.consent_question)).assertExists()
    }

    @Test
    fun `no fim do exemplo pergunta quem ajuda e nunca pergunta por guardar`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt(), collector = withCheckedMessage())
        app.navigation.open(Screen.TUTORIAL)
        app.open()

        app.finishExample()
        assertHelper(true)
        app.click(R.string.helper_later)

        screen.compose.onNodeWithText(string(R.string.consent_question)).assertDoesNotExist()
        screen.compose.onNodeWithText(string(R.string.home_headline)).assertExists()
    }

    @Test
    fun `no fim do exemplo nao pergunta a quem ja tem familiar`() {
        val relatives = MemoryRelatives().apply { save(SavedRelative("Rui", "910000000")) }
        val app = AppUnderTest(screen.compose, relatives = relatives, answers = FreshPrompt())
        app.navigation.open(Screen.TUTORIAL)
        app.open()

        app.finishExample()

        assertHelper(false)
    }

    private fun AppUnderTest.finishExample() {
        click(R.string.tutorial_letters_yes)
        screen.compose.onNodeWithText(string(R.string.scam_family_example))
            .performScrollTo()
            .performTouchInput { longClick(durationMillis = 1_500) }
        screen.compose.waitForIdle()
        click(R.string.tutorial_copy)
        click(R.string.tutorial_open_app)
        click(R.string.tutorial_start)
    }

    @Test
    fun `uma mensagem so com emoji nao conta como primeiro resultado`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }

        // Por partilha: "Verificar agora" já não aceita uma cópia sem palavras.
        val emoji = SharedInput.Text("\uD83D\uDE00\uD83D\uDE00")
        screen.compose.runOnUiThread {
            app.analysis.onShared(emoji)
            app.navigation.onShared(emoji)
        }
        app.click(R.string.back_home)

        assertHelper(false)
    }
}
