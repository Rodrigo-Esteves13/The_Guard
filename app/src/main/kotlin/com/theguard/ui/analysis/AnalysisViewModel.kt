package com.theguard.ui.analysis

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import com.theguard.core.text.TextPreparer
import com.theguard.share.SharedInput

/**
 * Guarda o estado do ecrã "Isto é burla?" e trata as ações da pessoa. Sobrevive à rotação do
 * ecrã. O texto da mensagem fica só em memória: não é gravado nem registado.
 */
class AnalysisViewModel(
    private val analyzer: MessageAnalyzer = MessageAnalyzer(RuleDetector()),
) : ViewModel() {

    var state: AnalysisUiState by mutableStateOf(AnalysisUiState())
        private set

    /** O texto mudou: o resultado e o problema anteriores deixam de valer. */
    fun onMessageChange(text: String) {
        state = AnalysisUiState(message = limit(text))
    }

    fun analyze() {
        state = state.copy(result = analyzer.analyze(state.message), problem = null)
    }

    /** Cola o texto copiado e analisa logo. Sem texto, mantém o que estava no ecrã. */
    fun paste(text: String?) {
        if (text.isNullOrBlank()) {
            state = state.copy(problem = InputProblem.CLIPBOARD_EMPTY)
        } else {
            showAndAnalyze(text)
        }
    }

    fun clear() {
        state = AnalysisUiState()
    }

    /**
     * Trata o que veio de "Partilhar": cada partilha nova substitui o que estava no ecrã.
     * Quem chama garante que não entrega duas vezes a mesma.
     */
    fun onShared(input: SharedInput) {
        when (input) {
            SharedInput.None -> Unit
            is SharedInput.Text -> showAndAnalyze(input.value)
            SharedInput.Unsupported ->
                state = AnalysisUiState(problem = InputProblem.SHARE_WITHOUT_TEXT)
        }
    }

    private fun showAndAnalyze(text: String) {
        onMessageChange(text)
        analyze()
    }

    /** Corta em [MAX_INPUT_CHARS] sem deixar metade de um emoji (que ocupa dois caracteres). */
    private fun limit(text: String): String {
        if (text.length <= MAX_INPUT_CHARS) return text
        val cut = text.take(MAX_INPUT_CHARS)
        return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
    }

    companion object {
        /**
         * Um pouco acima do que o `core` aceita em bruto, para o corte feito aqui também dar o
         * aviso de mensagem cortada. São 2 a mais porque o corte pode tirar meio emoji.
         */
        const val MAX_INPUT_CHARS = TextPreparer.MAX_RAW_CHARS + 2
    }
}
