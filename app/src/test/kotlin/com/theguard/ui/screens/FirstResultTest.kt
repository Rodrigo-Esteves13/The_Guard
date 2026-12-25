package com.theguard.ui.screens

import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.collect.Feedback
import com.theguard.collect.Sample
import com.theguard.collect.SampleSink
import com.theguard.family.HelperPromptStore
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
private object AvailableSink : SampleSink {
    override val available = true

    override fun send(sample: Sample, onRejected: (String) -> Unit): String = "id"

    override fun answer(id: String, feedback: Feedback) = Unit

    override fun delete(id: String) = Unit

    override fun resume() = Unit
}

/** "Quem o ajuda?" só aparece no início, depois do primeiro resultado. */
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

        copy(SCAM)
        app.click(R.string.home_verify)
        assertHelper(false)

        app.click(R.string.back_home)
        assertHelper(true)

        app.click(R.string.helper_later)
        assertHelper(false)
        app.click(R.string.home_verify)
        app.click(R.string.back_home)
        assertHelper(false)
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

        copy(SCAM)
        app.click(R.string.home_verify)
        app.click(R.string.back_home)

        assertHelper(false)
    }

    @Test
    fun `uma mensagem so com emoji nao conta como primeiro resultado`() {
        val app = AppUnderTest(screen.compose, answers = FreshPrompt()).apply { open() }

        copy("\uD83D\uDE00\uD83D\uDE00")
        app.click(R.string.home_verify)
        app.click(R.string.back_home)

        assertHelper(false)
    }
}
