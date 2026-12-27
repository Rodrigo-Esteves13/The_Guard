package com.theguard.ui.analysis

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.theguard.collect.Feedback
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Detector
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.share.SharedInput
import com.theguard.ui.common.limitInput

/**
 * Guarda o estado do ecrã "Isto é burla?" e trata as ações da pessoa. Sobrevive à rotação do
 * ecrã. Aqui o texto da mensagem fica só em memória e não é registado.
 *
 * @param analyzer faz a análise com o detetor escolhido em `detect/ChosenApproach.kt`.
 * @param onAnalyzed recebe cada análise feita e devolve o identificador da mensagem enviada, ou nulo.
 * Na app é a recolha, que só guarda alguma coisa se a pessoa tiver dito que sim.
 * @param onAnswered recebe a resposta da pessoa sobre a análise atual (hoje só "não é burla", depois
 * de ela confirmar por outro canal). Na app é a recolha, que só regista com autorização.
 * @param onAutoAnalyzed recebe as análises que a app fez sozinha ([onCopied]). A pessoa não pediu para
 * verificar aquele texto, por isso não segue para a recolha.
 * @param now a hora atual em milissegundos, a mesma que o Android usa para a hora de uma cópia.
 */
class AnalysisViewModel(
    private val analyzer: MessageAnalyzer,
    private val onAnalyzed: (String, Analysis) -> String? = { _, _ -> null },
    private val onAnswered: (String?, Feedback) -> Unit = { _, _ -> },
    private val onAutoAnalyzed: (String, Analysis) -> Unit = { _, _ -> },
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    var state: AnalysisUiState by mutableStateOf(AnalysisUiState())
        private set

    private var analyses = 0

    /** Há texto no campo ainda sem resposta: a pessoa está a escrever ou a corrigir. */
    val isTyping: Boolean get() = state.message.isNotBlank() && state.result == null

    /** O texto mudou: o resultado e o problema anteriores deixam de valer. */
    fun onMessageChange(text: String) {
        state = AnalysisUiState(message = limitInput(text))
    }

    /** "Prefiro escrever" no início: o ecrã abre limpo e já com o campo. */
    fun write() {
        state = AnalysisUiState(writing = true)
    }

    fun analyze() = analyze(onAnalyzed)

    /** A mensagem que a pessoa acabou de copiar noutra app, verificada ao voltar. */
    fun onCopied(text: String) {
        onMessageChange(text)
        analyze { message, result ->
            onAutoAnalyzed(message, result)
            null
        }
    }

    private fun analyze(report: (String, Analysis) -> String?) {
        val result = analyzer.analyze(state.message)
        state = state.copy(
            result = result,
            problem = null,
            answerId = ++analyses,
            analyzedAt = now(),
            readPending = true,
            realHowShown = false,
            realThanked = false,
            sampleId = report(state.message, result),
        )
    }

    /** O ecrã já viu a resposta nova: não se volta a ler sozinha, ao rodar ou ao voltar. */
    fun readHandled() {
        state = state.copy(readPending = false)
    }

    /** "Acho que esta mensagem é verdadeira": mostra como confirmar. Só num alerta. */
    fun thinksReal() {
        if (state.result is Analysis.Alert) state = state.copy(realHowShown = true)
    }

    /**
     * "Já confirmei: é verdadeira". Só depois de a pessoa ver como confirmar, e só uma vez por
     * análise. Se ela não autorizou guardar mensagens, a recolha não faz nada.
     */
    fun confirmedReal() {
        if (!state.realHowShown || state.realThanked) return
        state = state.copy(realThanked = true)
        onAnswered(state.sampleId, Feedback.NOT_SCAM)
    }

    /**
     * Cola o texto copiado e analisa logo. Sem texto, mantém o que estava no campo e mostra um só
     * aviso: o de "não há mensagem para analisar", se lá estava, sai.
     */
    fun paste(text: String?) {
        if (text.isNullOrBlank()) {
            state = state.copy(
                result = state.result.takeUnless { it is Analysis.Unreadable },
                problem = InputProblem.CLIPBOARD_EMPTY,
            )
        } else {
            showAndAnalyze(text)
        }
    }

    fun clear() {
        state = AnalysisUiState()
    }

    /** Volta ao campo com a mensagem lá, sem a resposta: o voltar do telemóvel não a apaga. */
    fun edit() {
        state = AnalysisUiState(message = state.message)
    }

    /** O resultado em texto curto para o Android guardar, sem a mensagem. Ver [saveResult]. */
    fun savedResult(): String? = saveResult(state.result, state.analyzedAt)

    /**
     * Repõe o resultado depois de o Android ter fechado a app. A mensagem não volta (nunca foi
     * guardada): o ecrã fica com o resultado e sem texto. Só repõe num ecrã ainda vazio, para a
     * rotação não apagar a mensagem que está em memória.
     */
    fun restoreResult(saved: String?) {
        if (state != AnalysisUiState()) return
        val result = loadResult(saved) ?: return
        state = AnalysisUiState(
            result = result,
            answerId = ++analyses,
            analyzedAt = savedAnalyzedAt(saved),
        )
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

    companion object {
        /**
         * [loadDetector] dá o detetor escolhido. Nem ele nem [onAnalyzed] podem segurar uma
         * atividade: o ViewModel vive mais do que ela.
         */
        fun factory(
            loadDetector: () -> Detector,
            onAnalyzed: (String, Analysis) -> String?,
            onAnswered: (String?, Feedback) -> Unit,
            onAutoAnalyzed: (String, Analysis) -> Unit,
        ): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    AnalysisViewModel(
                        MessageAnalyzer(loadDetector()),
                        onAnalyzed,
                        onAnswered,
                        onAutoAnalyzed,
                    )
                }
            }
    }
}
