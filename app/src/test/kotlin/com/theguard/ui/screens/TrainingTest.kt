package com.theguard.ui.screens

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.collect.NoDatabase
import com.theguard.navigation.Screen
import com.theguard.training.Training
import com.theguard.training.TrainingMessage
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.training.TrainingScreen
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** O modo treino do princípio ao fim. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class TrainingTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int, vararg args: Any) =
        screen.compose.onAllNodesWithText(string(text, *args)).fetchSemanticsNodes().size

    private fun reply(training: TrainingMessage, suspected: Boolean) = when {
        training.isScam && suspected -> R.string.training_scam_suspected
        training.isScam -> R.string.training_scam_trusted
        suspected -> R.string.training_real_suspected
        else -> R.string.training_real_trusted
    }

    private val replies = listOf(
        R.string.training_scam_suspected,
        R.string.training_scam_trusted,
        R.string.training_real_suspected,
        R.string.training_real_trusted,
    )

    @Test
    fun `do inicio ao treino, seis mensagens, sem guardar nem enviar nada`() {
        val store = MemoryCollection()
        val app = AppUnderTest(screen.compose, collector = Collector(store, NoDatabase))
        app.open()

        app.openOther(R.string.scams_title)
        assertEquals(1, count(R.string.scams_list_title))
        app.click(R.string.scams_train)
        assertEquals(Screen.TRAINING, app.navigation.screen)

        Training.messages.forEachIndexed { index, training ->
            assertEquals(1, count(R.string.training_position, index + 1, Training.messages.size))
            assertEquals(1, count(training.message))
            replies.forEach { assertEquals(0, count(it)) }

            // Ouvir antes de responder lê a mensagem, que é um texto da app.
            app.click(R.string.speech_listen)
            assertEquals(string(training.message), app.voice.spoken.last())

            val suspects = index % 2 == 0
            app.click(if (suspects) R.string.training_suspect else R.string.training_looks_normal)

            assertEquals(1, count(reply(training, suspects)))
            assertEquals(1, count(training.sign))
            assertEquals(1, count(training.action))
            // A leitura diz o mesmo que o ecrã.
            app.click(R.string.speech_listen)
            assertTrue(app.voice.spoken.last().startsWith(string(reply(training, suspects))))
            val last = index == Training.messages.lastIndex
            assertEquals(if (last) 0 else 1, count(R.string.training_next))
            assertEquals(if (last) 1 else 0, count(R.string.training_finish))
            app.click(if (last) R.string.training_finish else R.string.training_next)
        }

        assertEquals(1, count(R.string.training_end))
        app.click(R.string.training_again)
        assertEquals(1, count(R.string.training_position, 1, Training.messages.size))

        // Nada passou pela análise nem pela recolha.
        assertNull(app.analysis.state.result)
        assertTrue(!store.checkedMessage() && store.samples().isEmpty())
    }

    @Test
    fun `cada resposta tem o seu titulo, na burla e na verdadeira`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TRAINING)
        app.open()

        // A primeira é burla, a segunda é verdadeira.
        app.click(R.string.training_looks_normal)
        assertEquals(1, count(R.string.training_scam_trusted))
        app.click(R.string.training_next)
        app.click(R.string.training_suspect)
        assertEquals(1, count(R.string.training_real_suspected))
    }

    @Test
    fun `ao avancar aparecem nova mensagem e o numero, e a explicacao sai`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TRAINING)
        app.open()
        assertEquals(0, count(R.string.training_new))
        assertEquals(1, count(R.string.training_question))

        app.click(R.string.training_suspect)
        app.click(R.string.training_next)

        assertEquals(1, count(R.string.training_new))
        assertEquals(1, count(R.string.training_position, 2, Training.messages.size))
        assertEquals(1, count(R.string.training_question))
        replies.forEach { assertEquals(0, count(it)) }
    }

    @Test
    fun `a resposta mantem-se ao rodar o telemovel`() {
        val restoration = StateRestorationTester(screen.compose)
        restoration.setContent { GuardTheme { TrainingScreen(onBack = {}) } }
        screen.compose.onNodeWithText(string(R.string.training_suspect))
            .performScrollTo()
            .performClick()

        restoration.emulateSavedInstanceStateRestore()

        assertEquals(1, count(R.string.training_scam_suspected))
    }

    @Test
    fun `voltar do treino regressa a Aprender e treinar`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.KNOWN_SCAMS)
        app.navigation.open(Screen.TRAINING)
        app.open()

        app.click(R.string.back_step)

        assertEquals(Screen.KNOWN_SCAMS, app.navigation.screen)
    }

    @Test
    fun `quatro burlas e duas verdadeiras, copiadas dos dados de desenvolvimento`() {
        val labels = File("../data/desenvolvimento/A0.txt").readLines()
        assertEquals(6, Training.messages.size)
        assertEquals(4, Training.messages.count { it.isScam })
        Training.messages.forEach { training ->
            val at = labels.indexOfFirst { it.startsWith("### ${training.code} ") }
            val label = if (training.isScam) "burla" else "legitima"
            // Depois da etiqueta pode vir "dificil".
            assertTrue(training.code, labels[at].startsWith("### ${training.code} $label"))
            assertEquals(labels[at + 1], string(training.message))
        }
    }

    @Test
    fun `nenhum texto do treino chama segura a uma mensagem nem diz errado`() {
        Training.messages.forEach { training ->
            (listOf(training.sign, training.action) + replies).forEach { id ->
                val text = string(id).lowercase()
                assertTrue(text, "segur" !in text && "errad" !in text)
            }
        }
    }
}
