package com.theguard.ui.analysis

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import com.theguard.share.SharedInput
import com.theguard.ui.common.limitInput

/**
 * Guarda o estado do ecrã "Isto é burla?" e trata as ações da pessoa. Sobrevive à rotação do
 * ecrã. O texto da mensagem fica só em memória: não é gravado nem registado.
 */
class AnalysisViewModel(
    private val analyzer: MessageAnalyzer = MessageAnalyzer(RuleDetector()),
) : ViewModel() {

    var state: AnalysisUiState by mutableStateOf(AnalysisUiState())
        private set

    private var analyses = 0

    /** O texto mudou: o resultado e o problema anteriores deixam de valer. */
    fun onMessageChange(text: String) {
        state = AnalysisUiState(message = limitInput(text))
    }

    fun analyze() {
        state = state.copy(
            result = analyzer.analyze(state.message),
            problem = null,
            answerId = ++analyses,
        )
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
}
