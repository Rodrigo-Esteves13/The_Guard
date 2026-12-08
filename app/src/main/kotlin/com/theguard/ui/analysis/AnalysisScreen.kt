package com.theguard.ui.analysis

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Signal
import com.theguard.speech.SpeechState
import com.theguard.ui.common.Appear
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.MessageActions
import com.theguard.ui.common.MessageField
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.announced
import com.theguard.ui.common.readClipboardText
import com.theguard.ui.theme.GuardTheme

/**
 * Ecrã "Isto é burla?". Só mostra o [state] e avisa quem o chama do que a pessoa fez.
 * A análise é feita fora daqui.
 *
 * @param speech estado da leitura em voz alta.
 * @param onListen pede para ler o texto dado (o do resultado, nunca a mensagem).
 * @param familyCall o botão de ligar a um familiar; vem de fora para as pré-visualizações
 * não precisarem de uma atividade.
 */
@Composable
fun AnalysisScreen(
    state: AnalysisUiState,
    onMessageChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onPaste: (String?) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    familyCall: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val feedbackRequester = remember { BringIntoViewRequester() }
    // Conta os pedidos para voltar a mostrar o resultado, mesmo quando ele não muda.
    var showRequests by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.result, state.problem, showRequests) {
        if (state.result != null || state.problem != null) {
            // Espera um fotograma para o resultado já ter posição no ecrã.
            withFrameNanos { }
            feedbackRequester.bringIntoView()
        }
    }

    // Um resultado novo (ou nenhum) cala a leitura do anterior.
    LaunchedEffect(state.result) { onStopListening() }

    // Fecha o teclado, faz a ação e pede para mostrar o resultado.
    fun runAndShowResult(action: () -> Unit) {
        focusManager.clearFocus()
        action()
        showRequests++
    }

    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(
            title = R.string.analysis_title,
            intro = R.string.analysis_intro,
            icon = R.drawable.ic_message,
        )
        MessageField(
            message = state.message,
            onMessageChange = onMessageChange,
            label = R.string.analysis_message_label,
        )
        MessageActions(
            showClear = state.message.isNotEmpty() || state.result != null,
            pasteLabel = R.string.analysis_paste,
            submitLabel = R.string.analysis_analyze,
            clearLabel = R.string.analysis_clear,
            onPaste = { runAndShowResult { onPaste(readClipboardText(context)) } },
            onSubmit = { runAndShowResult(onAnalyze) },
            onClear = onClear,
        )
        Appear(
            key = state.result to state.problem,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(feedbackRequester),
        ) {
            // Antes do cartão, para quem tem dificuldade em ler ver logo o botão.
            state.result?.let { result ->
                val lines = spokenLines(result, state.problem)
                val spoken = joinForSpeech(lines.map { line -> lineText(line) })
                ListenControls(spoken, speech, onListen, onStopListening)
            }
            AnalysisFeedback(
                problem = state.problem,
                result = state.result,
                modifier = Modifier.announced(),
            )
        }
        familyCall()
    }
}

@Preview(showBackground = true)
@Composable
private fun AlertPreview() {
    AnalysisPreview(
        AnalysisUiState(
            message = "Mensagem de exemplo.",
            result = Analysis.Alert(
                signals = listOf(
                    Signal(id = "exemplo-urgencia", reason = "Pede para agir com urgência."),
                    Signal(id = "exemplo-pagamento", reason = "Pede um pagamento."),
                ),
                notes = emptySet(),
            ),
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun NoAlertPreview() {
    AnalysisPreview(
        AnalysisUiState(
            message = "Mensagem de exemplo.",
            result = Analysis.NoAlert(
                weakSignals = listOf(
                    Signal(id = "exemplo-ligacao", reason = "Tem uma ligação."),
                ),
                notes = emptySet(),
            ),
        ),
    )
}

@Composable
private fun AnalysisPreview(state: AnalysisUiState) {
    GuardTheme {
        AnalysisScreen(
            state = state,
            onMessageChange = {},
            onAnalyze = {},
            onPaste = {},
            onClear = {},
        )
    }
}
