package com.theguard.ui.analysis

import com.theguard.collect.Feedback
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.detect.UnreadableReason
import com.theguard.core.rules.RuleDetector
import com.theguard.share.SharedInput
import com.theguard.ui.common.MAX_INPUT_CHARS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val ORDINARY = "Levas o pao para o jantar?"
private const val EMOJI = "😀"

class AnalysisViewModelTest {
    // Os testes deste ecrã usam as regras, seja qual for a abordagem escolhida.
    private val viewModel = AnalysisViewModel(MessageAnalyzer(RuleDetector()))
    private val limit = MAX_INPUT_CHARS

    @Test
    fun `comeca vazio`() {
        assertEquals(AnalysisUiState(), viewModel.state)
    }

    @Test
    fun `uma burla da alerta`() {
        viewModel.onMessageChange(SCAM)
        viewModel.analyze()

        assertTrue(viewModel.state.result is Analysis.Alert)
    }

    @Test
    fun `analisar sem texto da ilegivel`() {
        viewModel.analyze()

        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), viewModel.state.result)
    }

    @Test
    fun `mudar o texto apaga o resultado`() {
        viewModel.paste(SCAM)

        viewModel.onMessageChange(ORDINARY)

        assertEquals(AnalysisUiState(message = ORDINARY), viewModel.state)
    }

    @Test
    fun `mudar o texto apaga o problema`() {
        viewModel.paste(null)

        viewModel.onMessageChange(ORDINARY)

        assertNull(viewModel.state.problem)
    }

    @Test
    fun `a entrada e cortada no limite`() {
        viewModel.onMessageChange("a".repeat(limit + 100))

        assertEquals(limit, viewModel.state.message.length)
    }

    @Test
    fun `o corte nao deixa meio emoji`() {
        // O emoji ocupa dois caracteres e o limite calha entre os dois.
        viewModel.onMessageChange("a".repeat(limit - 1) + EMOJI)

        assertEquals("a".repeat(limit - 1), viewModel.state.message)
    }

    @Test
    fun `um emoji que cabe no limite fica inteiro`() {
        val text = "a".repeat(limit - 2) + EMOJI

        viewModel.onMessageChange(text + "b")

        assertEquals(text, viewModel.state.message)
    }

    @Test
    fun `uma mensagem enorme avisa que foi cortada`() {
        viewModel.paste("ola ".repeat(limit))

        val result = viewModel.state.result as Analysis.NoAlert
        assertTrue(InputNote.TRUNCATED in result.notes)
    }

    @Test
    fun `colar poe o texto e analisa`() {
        viewModel.paste(SCAM)

        assertEquals(SCAM, viewModel.state.message)
        assertTrue(viewModel.state.result is Analysis.Alert)
    }

    @Test
    fun `colar sem texto mantem o que estava`() {
        viewModel.paste(SCAM)
        val before = viewModel.state

        for (empty in listOf(null, "", "   ")) {
            viewModel.paste(empty)

            assertEquals(before.copy(problem = InputProblem.CLIPBOARD_EMPTY), viewModel.state)
        }
    }

    @Test
    fun `analisar depois de colar sem texto apaga o problema`() {
        viewModel.paste(null)

        viewModel.analyze()

        assertNull(viewModel.state.problem)
    }

    @Test
    fun `texto partilhado e analisado`() {
        viewModel.onShared(SharedInput.Text(SCAM))

        assertEquals(SCAM, viewModel.state.message)
        assertTrue(viewModel.state.result is Analysis.Alert)
    }

    @Test
    fun `uma segunda partilha substitui a primeira e o resultado`() {
        viewModel.onShared(SharedInput.Text(ORDINARY))

        viewModel.onShared(SharedInput.Text(SCAM))

        assertEquals(SCAM, viewModel.state.message)
        assertTrue(viewModel.state.result is Analysis.Alert)
    }

    @Test
    fun `uma partilha sem texto apaga o resultado anterior`() {
        viewModel.onShared(SharedInput.Text(SCAM))

        viewModel.onShared(SharedInput.Unsupported)

        assertNull(viewModel.state.result)
    }

    @Test
    fun `partilha sem texto mostra o problema`() {
        viewModel.onShared(SharedInput.Unsupported)

        assertEquals(
            AnalysisUiState(problem = InputProblem.SHARE_WITHOUT_TEXT),
            viewModel.state,
        )
    }

    @Test
    fun `abrir sem partilha nao muda nada`() {
        viewModel.onShared(SharedInput.None)

        assertEquals(AnalysisUiState(), viewModel.state)
    }

    @Test
    fun `partilhar a mesma mensagem outra vez conta como resposta nova`() {
        viewModel.onShared(SharedInput.Text(SCAM))
        val first = viewModel.state

        viewModel.onShared(SharedInput.Text(SCAM))

        assertEquals(first.result, viewModel.state.result)
        assertNotEquals(first.answerId, viewModel.state.answerId)
    }

    @Test
    fun `cada analise e entregue a recolha, com a mensagem e o resultado`() {
        val received = mutableListOf<Pair<String, Analysis>>()
        val viewModel = AnalysisViewModel(
            MessageAnalyzer(RuleDetector()),
            onAnalyzed = { message, result ->
                received += message to result
                null
            },
        )

        viewModel.onMessageChange(SCAM)
        assertTrue(received.isEmpty())

        viewModel.analyze()

        assertEquals(listOf(SCAM to viewModel.state.result), received)
    }

    @Test
    fun `colar sem texto tira o aviso de nao haver mensagem e fica um so erro`() {
        viewModel.analyze()
        assertEquals(Analysis.Unreadable(UnreadableReason.EMPTY), viewModel.state.result)

        viewModel.paste(null)

        assertNull(viewModel.state.result)
        assertEquals(InputProblem.CLIPBOARD_EMPTY, viewModel.state.problem)
    }

    @Test
    fun `colar sem texto mantem o que esta escrito no campo`() {
        viewModel.onMessageChange(EMOJI)
        viewModel.analyze()
        assertTrue(viewModel.state.result is Analysis.Unreadable)

        viewModel.paste(null)

        assertNull(viewModel.state.result)
        assertEquals(EMOJI, viewModel.state.message)
    }

    @Test
    fun `editar tira a resposta e deixa a mensagem no campo`() {
        viewModel.paste(SCAM)

        viewModel.edit()

        assertEquals(AnalysisUiState(message = SCAM), viewModel.state)
    }

    @Test
    fun `acho que e verdadeira mostra o passo de confirmar, so num alerta`() {
        viewModel.paste(ORDINARY)
        viewModel.thinksReal()
        assertFalse(viewModel.state.realHowShown)

        viewModel.paste(SCAM)
        assertFalse(viewModel.state.realHowShown)
        viewModel.thinksReal()

        assertTrue(viewModel.state.realHowShown)
        assertFalse(viewModel.state.realThanked)
    }

    @Test
    fun `o passo volta ao inicio com mensagem nova, nova analise, editar ou limpar`() {
        fun shown() = viewModel.apply {
            paste(SCAM)
            thinksReal()
        }.state.realHowShown

        assertTrue(shown())
        viewModel.onMessageChange(SCAM)
        assertFalse(viewModel.state.realHowShown)

        assertTrue(shown())
        viewModel.analyze()
        assertFalse(viewModel.state.realHowShown)

        assertTrue(shown())
        viewModel.edit()
        assertFalse(viewModel.state.realHowShown)

        assertTrue(shown())
        viewModel.clear()
        assertFalse(viewModel.state.realHowShown)

        assertTrue(shown())
        viewModel.onShared(SharedInput.Text(SCAM))
        assertFalse(viewModel.state.realHowShown)
    }

    @Test
    fun `a confirmacao e entregue como nao e burla, uma so vez e so depois do passo`() {
        val answers = mutableListOf<Feedback>()
        val viewModel = AnalysisViewModel(
            MessageAnalyzer(RuleDetector()),
            onAnswered = { _, feedback -> answers += feedback },
        )
        viewModel.paste(SCAM)

        viewModel.confirmedReal()
        assertTrue(answers.isEmpty())

        viewModel.thinksReal()
        viewModel.confirmedReal()
        viewModel.confirmedReal()

        assertEquals(listOf(Feedback.NOT_SCAM), answers)
        assertTrue(viewModel.state.realThanked)

        // Uma análise nova volta a deixar responder.
        viewModel.paste(SCAM)
        assertFalse(viewModel.state.realThanked)
        viewModel.thinksReal()
        viewModel.confirmedReal()
        assertEquals(listOf(Feedback.NOT_SCAM, Feedback.NOT_SCAM), answers)
    }

    @Test
    fun `limpar volta ao inicio`() {
        viewModel.paste(SCAM)

        viewModel.clear()

        assertEquals(AnalysisUiState(), viewModel.state)
    }

    @Test
    fun `o sistema fecha a app e o resultado volta sem a mensagem`() {
        viewModel.paste(SCAM)
        val saved = viewModel.savedResult()
        val before = viewModel.state.result

        // Outro ViewModel, como depois de o Android criar a app de novo.
        val afterKill = AnalysisViewModel(MessageAnalyzer(RuleDetector()))
        afterKill.restoreResult(saved)

        assertEquals(before, afterKill.state.result)
        assertEquals("", afterKill.state.message)
        assertTrue(afterKill.state.answerId > 0)
    }

    @Test
    fun `o que se guarda para o sistema nunca tem a mensagem`() {
        viewModel.paste(SCAM)

        val saved = viewModel.savedResult().orEmpty()

        assertTrue(saved.isNotEmpty())
        for (word in SCAM.split(" ", ".", ",").filter { it.length > 3 }) {
            assertFalse(word, saved.contains(word, ignoreCase = true))
        }
    }

    @Test
    fun `sem resposta nao ha nada para guardar`() {
        assertNull(viewModel.savedResult())

        viewModel.onMessageChange(SCAM)
        assertNull(viewModel.savedResult())

        viewModel.analyze()
        viewModel.clear()
        assertNull(viewModel.savedResult())
    }

    @Test
    fun `repor numa rotacao nao apaga a mensagem que esta em memoria`() {
        viewModel.paste(SCAM)
        val saved = viewModel.savedResult()

        viewModel.restoreResult(saved)

        assertEquals(SCAM, viewModel.state.message)
    }

    @Test
    fun `um valor guardado estragado deixa o ecra vazio`() {
        viewModel.restoreResult("lixo")
        assertEquals(AnalysisUiState(), viewModel.state)

        viewModel.restoreResult(null)
        assertEquals(AnalysisUiState(), viewModel.state)
    }

    @Test
    fun `a analise guarda o identificador que a recolha deu, e limpa-o com a mensagem`() {
        val viewModel = AnalysisViewModel(
            MessageAnalyzer(RuleDetector()),
            onAnalyzed = { message, _ -> "id-" + message.length },
        )

        viewModel.paste(SCAM)
        assertEquals("id-" + SCAM.length, viewModel.state.sampleId)

        viewModel.onMessageChange(ORDINARY)
        assertNull(viewModel.state.sampleId)
    }

    @Test
    fun `duas janelas respondem cada uma pela sua mensagem`() {
        // A recolha e a mesma para as duas janelas; cada uma tem o seu ViewModel.
        val answers = mutableListOf<Pair<String?, Feedback>>()
        val onAnalyzed: (String, Analysis) -> String? = { message, _ -> "id:" + message.take(5) }
        val onAnswered: (String?, Feedback) -> Unit = { id, feedback -> answers += id to feedback }
        val windowA = AnalysisViewModel(MessageAnalyzer(RuleDetector()), onAnalyzed, onAnswered)
        val windowB = AnalysisViewModel(MessageAnalyzer(RuleDetector()), onAnalyzed, onAnswered)

        windowA.paste(SCAM)
        windowB.paste("Parabens, ganhou um premio de 500 euros. Clique para receber.")
        windowA.thinksReal()
        windowA.confirmedReal()

        assertEquals(listOf("id:" + SCAM.take(5) to Feedback.NOT_SCAM), answers)
    }

    @Test
    fun `um resultado reposto nao tem identificador e a resposta nao chega a ninguem`() {
        val answers = mutableListOf<Pair<String?, Feedback>>()
        val viewModel = AnalysisViewModel(
            MessageAnalyzer(RuleDetector()),
            onAnswered = { id, feedback -> answers += id to feedback },
        )
        viewModel.paste(SCAM)
        val saved = viewModel.savedResult()

        val afterKill = AnalysisViewModel(
            MessageAnalyzer(RuleDetector()),
            onAnswered = { id, feedback -> answers += id to feedback },
        )
        afterKill.restoreResult(saved)
        afterKill.thinksReal()
        afterKill.confirmedReal()

        assertEquals(listOf<Pair<String?, Feedback>>(null to Feedback.NOT_SCAM), answers)
    }
}
