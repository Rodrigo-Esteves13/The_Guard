package com.theguard.ui.screens

import androidx.compose.ui.test.onAllNodesWithText
import com.theguard.R
import com.theguard.collect.Collector
import com.theguard.collect.NoDatabase
import com.theguard.navigation.Screen
import com.theguard.training.Training
import com.theguard.training.TrainingMessage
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

    private fun verdict(training: TrainingMessage) =
        if (training.isScam) R.string.training_was_scam else R.string.training_was_real

    @Test
    fun `do inicio ao treino, seis mensagens, sem guardar nem enviar nada`() {
        val store = MemoryCollection()
        val app = AppUnderTest(screen.compose, collector = Collector(store, NoDatabase))
        app.open()

        app.click(R.string.scams_title)
        assertEquals(1, count(R.string.scams_list_title))
        app.click(R.string.scams_train)
        assertEquals(Screen.TRAINING, app.navigation.screen)

        Training.messages.forEachIndexed { index, training ->
            assertEquals(1, count(R.string.training_position, index + 1, Training.messages.size))
            assertEquals(1, count(training.message))
            assertEquals(0, count(verdict(training)))

            // Ouvir antes de responder lê a mensagem, que é um texto da app.
            app.click(R.string.speech_listen)
            assertEquals(string(training.message), app.voice.spoken.last())

            app.click(if (index % 2 == 0) R.string.training_suspect else R.string.training_looks_normal)

            assertEquals(1, count(verdict(training)))
            assertEquals(1, count(training.sign))
            assertEquals(1, count(training.action))
            app.click(R.string.training_next)
        }

        assertEquals(1, count(R.string.training_end))
        app.click(R.string.training_again)
        assertEquals(1, count(R.string.training_position, 1, Training.messages.size))

        // Nada passou pela análise nem pela recolha.
        assertNull(app.analysis.state.result)
        assertTrue(!store.checkedMessage() && store.samples().isEmpty())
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
            listOf(training.sign, training.action).forEach { id ->
                val text = string(id).lowercase()
                assertTrue(text, "segur" !in text && "errad" !in text)
            }
        }
    }
}
