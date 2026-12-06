package com.theguard.ui.arena

import com.theguard.core.detect.Agreement
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Arena
import com.theguard.core.detect.Detection
import com.theguard.core.detect.Detector
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.common.MAX_INPUT_CHARS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

private const val MESSAGE = "Ola, mudei de numero. Guarda este contacto."
private const val EMOJI = "😀"

/** Detetores de mentira: o que se testa aqui é o estado do ecrã, não a deteção. */
class ArenaViewModelTest {
    private val alert = Detector { Detection(true, listOf(Signal("a", "motivo"))) }
    private val noAlert = Detector { Detection(false, emptyList()) }

    private var loads = 0

    private fun viewModel(rules: Detector = alert, bayes: Detector = noAlert) =
        ArenaViewModel {
            loads++
            Arena(rules, bayes)
        }

    @Test
    fun `comeca vazio`() {
        assertEquals(ArenaUiState(), viewModel().state)
    }

    @Test
    fun `comparar mostra a resposta das duas`() {
        val viewModel = viewModel(rules = alert, bayes = noAlert)
        viewModel.onMessageChange(MESSAGE)

        viewModel.compare()

        val result = viewModel.state.result
        assertTrue(result?.rules is Analysis.Alert)
        assertTrue(result?.bayes is Analysis.NoAlert)
        assertEquals(Agreement.ONLY_RULES, result?.agreement)
    }

    @Test
    fun `comparar sem texto da ilegivel nas duas`() {
        val viewModel = viewModel()

        viewModel.compare()

        val expected = Analysis.Unreadable(UnreadableReason.EMPTY)
        assertEquals(expected, viewModel.state.result?.rules)
        assertEquals(expected, viewModel.state.result?.bayes)
    }

    @Test
    fun `mudar o texto apaga o resultado e o problema`() {
        val viewModel = viewModel()
        viewModel.paste(MESSAGE)

        viewModel.onMessageChange("outra")

        assertEquals(ArenaUiState(message = "outra"), viewModel.state)
    }

    @Test
    fun `colar poe o texto e compara`() {
        val viewModel = viewModel()

        viewModel.paste(MESSAGE)

        assertEquals(MESSAGE, viewModel.state.message)
        assertEquals(Agreement.ONLY_RULES, viewModel.state.result?.agreement)
    }

    @Test
    fun `colar sem texto mantem o que estava e avisa`() {
        val viewModel = viewModel()
        viewModel.paste(MESSAGE)
        val before = viewModel.state

        for (empty in listOf(null, "", "   ")) {
            viewModel.paste(empty)

            assertEquals(before.copy(problem = ArenaProblem.CLIPBOARD_EMPTY), viewModel.state)
        }
    }

    @Test
    fun `limpar volta ao inicio`() {
        val viewModel = viewModel()
        viewModel.paste(MESSAGE)

        viewModel.clear()

        assertEquals(ArenaUiState(), viewModel.state)
    }

    @Test
    fun `a entrada e cortada no limite e nao deixa meio emoji`() {
        val viewModel = viewModel()

        viewModel.onMessageChange("a".repeat(MAX_INPUT_CHARS + 100))
        assertEquals(MAX_INPUT_CHARS, viewModel.state.message.length)

        viewModel.onMessageChange("a".repeat(MAX_INPUT_CHARS - 1) + EMOJI)
        assertEquals("a".repeat(MAX_INPUT_CHARS - 1), viewModel.state.message)
    }

    @Test
    fun `uma mensagem enorme avisa que foi cortada nas duas`() {
        val viewModel = viewModel(rules = noAlert, bayes = noAlert)

        viewModel.paste("ola ".repeat(MAX_INPUT_CHARS))

        val result = viewModel.state.result!!
        assertTrue(InputNote.TRUNCATED in (result.rules as Analysis.NoAlert).notes)
        assertTrue(InputNote.TRUNCATED in (result.bayes as Analysis.NoAlert).notes)
    }

    @Test
    fun `o modelo so e lido uma vez`() {
        val viewModel = viewModel()
        viewModel.paste(MESSAGE)

        viewModel.compare()
        viewModel.compare()

        assertEquals(1, loads)
    }

    @Test
    fun `sem modelo avisa e o ecra continua a funcionar`() {
        val viewModel = ArenaViewModel { throw IOException("sem ficheiro") }
        viewModel.onMessageChange(MESSAGE)

        viewModel.compare()

        assertEquals(
            ArenaUiState(message = MESSAGE, problem = ArenaProblem.MODEL_UNAVAILABLE),
            viewModel.state,
        )
    }

    @Test
    fun `um modelo mal formado tambem avisa`() {
        val viewModel = ArenaViewModel { throw IllegalArgumentException("linha 3") }

        viewModel.paste(MESSAGE)

        assertEquals(ArenaProblem.MODEL_UNAVAILABLE, viewModel.state.problem)
        assertNull(viewModel.state.result)
    }

    @Test
    fun `depois de falhar volta a tentar ler o modelo`() {
        var attempts = 0
        val viewModel = ArenaViewModel {
            attempts++
            if (attempts == 1) throw IOException("ainda não") else Arena(alert, alert)
        }
        viewModel.onMessageChange(MESSAGE)
        viewModel.compare()

        viewModel.compare()

        assertNull(viewModel.state.problem)
        assertEquals(Agreement.BOTH_ALERT, viewModel.state.result?.agreement)
    }
}
