package com.theguard.ui.analysis

import android.content.ClipboardManager
import android.content.Context
import android.text.Html
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Signal
import com.theguard.speech.SpeechState
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.theme.GuardTheme

private val ScreenPadding = 24.dp
private val ItemSpacing = 16.dp
private const val MESSAGE_MIN_LINES = 4
private const val MESSAGE_MAX_LINES = 10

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

    Scaffold(modifier = modifier.fillMaxSize()) { systemBarsPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(systemBarsPadding)
                // Evita que o espaço da barra de baixo conte outra vez no espaço do teclado.
                .consumeWindowInsets(systemBarsPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            ScreenHeader()
            MessageField(message = state.message, onMessageChange = onMessageChange)
            ActionButtons(
                showClear = state.message.isNotEmpty() || state.result != null,
                onPaste = { runAndShowResult { onPaste(readClipboardText(context)) } },
                onAnalyze = { runAndShowResult(onAnalyze) },
                onClear = onClear,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(feedbackRequester),
                verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            ) {
                // Antes do cartão, para quem tem dificuldade em ler ver logo o botão.
                state.result?.let { result ->
                    ListenControls(result, speech, onListen, onStopListening)
                }
                // Existe sempre, para o TalkBack anunciar o que aparece lá dentro.
                AnalysisFeedback(
                    problem = state.problem,
                    result = state.result,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics(mergeDescendants = true) {
                            liveRegion = LiveRegionMode.Polite
                        },
                )
            }
            familyCall()
        }
    }
}

/** "Ouvir" ou "Parar", com a explicação quando o telemóvel não consegue falar. */
@Composable
private fun ListenControls(
    result: Analysis,
    speech: SpeechState,
    onListen: (String) -> Unit,
    onStopListening: () -> Unit,
) {
    val text = joinForSpeech(
        spokenLines(result).map { line ->
            when (line) {
                is Line.Resource -> stringResource(line.id)
                is Line.Plain -> line.text
            }
        },
    )
    val speaking = speech == SpeechState.SPEAKING
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        // Um só botão que muda de nome: com dois, o TalkBack perdia o foco na troca.
        BigTonalButton(
            text = if (speaking) R.string.speech_stop else R.string.speech_listen,
            onClick = { if (speaking) onStopListening() else onListen(text) },
        )
        // O conselho do volume não é anunciado: o TalkBack falaria por cima da leitura.
        if (speaking) {
            Hint(R.string.speech_volume_hint)
        }
        if (speech == SpeechState.UNAVAILABLE) {
            Hint(
                text = R.string.speech_unavailable,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Composable
private fun Hint(@StringRes text: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier,
    )
}

@Composable
private fun ScreenHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        Text(
            text = stringResource(R.string.analysis_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.analysis_intro),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun MessageField(message: String, onMessageChange: (String) -> Unit) {
    OutlinedTextField(
        value = message,
        onValueChange = onMessageChange,
        label = { Text(stringResource(R.string.analysis_message_label)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        minLines = MESSAGE_MIN_LINES,
        maxLines = MESSAGE_MAX_LINES,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ActionButtons(
    showClear: Boolean,
    onPaste: () -> Unit,
    onAnalyze: () -> Unit,
    onClear: () -> Unit,
) {
    val buttonModifier = Modifier
        .fillMaxWidth()
        .heightIn(min = ButtonMinHeight)

    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        BigTonalButton(R.string.analysis_paste, onClick = onPaste)
        Button(onClick = onAnalyze, modifier = buttonModifier) {
            ButtonLabel(stringResource(R.string.analysis_analyze))
        }
        if (showClear) {
            TextButton(onClick = onClear, modifier = buttonModifier) {
                ButtonLabel(stringResource(R.string.analysis_clear))
            }
        }
    }
}

@Composable
private fun ButtonLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium)
}

/**
 * Texto copiado, ou nulo se não houver texto. Algumas apps copiam só HTML: nesse caso fica o
 * texto sem a formatação. Nunca abre ligações nem ficheiros da área de transferência.
 */
private fun readClipboardText(context: Context): String? {
    val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    val item = clip.getItemAt(0)
    val text = item.text ?: item.htmlText?.let { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY) }
    return text?.toString()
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
