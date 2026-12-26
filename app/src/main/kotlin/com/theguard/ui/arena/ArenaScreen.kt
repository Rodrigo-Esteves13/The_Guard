package com.theguard.ui.arena

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.ui.analysis.originalForms
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Signal
import com.theguard.core.detect.SideBySide
import com.theguard.detect.Approach
import com.theguard.detect.CHOSEN_APPROACH
import com.theguard.ui.common.Appear
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.MessageActions
import com.theguard.ui.common.MessageField
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.readClipboardText
import com.theguard.ui.theme.GuardTheme
import kotlinx.coroutines.launch

/**
 * Ecrã "Duas abordagens": a mesma mensagem analisada pelas regras e pelo Naive Bayes, lado a
 * lado, para ver onde concordam e onde não. Só mostra o [state]; a comparação é feita fora.
 */
@Composable
fun ArenaScreen(
    state: ArenaUiState,
    onMessageChange: (String) -> Unit,
    onCompare: () -> Unit,
    onPaste: (String?) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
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

    // Fecha o teclado, faz a ação e pede para mostrar o resultado.
    fun runAndShowResult(action: () -> Unit) {
        focusManager.clearFocus()
        action()
        showRequests++
    }

    GuardScreen(modifier = modifier, onBack = onBack, scrollState = scrollState) {
        ScreenHeader(title = R.string.arena_title, intro = R.string.arena_intro)
        Text(
            text = stringResource(appUsesText(CHOSEN_APPROACH)),
            style = MaterialTheme.typography.bodyLarge,
        )
        MessageField(
            message = state.message,
            onMessageChange = onMessageChange,
            label = R.string.arena_message_label,
        )
        MessageActions(
            hasText = state.message.isNotBlank(),
            // Com um resultado, o "Limpar" passa para o fim, como no ecrã "Isto é burla?".
            showClear = state.message.isNotEmpty() && state.result == null,
            pasteLabel = R.string.analysis_paste,
            submitLabel = R.string.arena_compare,
            clearLabel = R.string.analysis_clear,
            onPaste = { runAndShowResult { onPaste(readClipboardText(context)) } },
            onSubmit = { runAndShowResult(onCompare) },
            onClear = onClear,
        )
        Appear(
            key = state.result to state.problem,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(feedbackRequester),
        ) {
            ArenaFeedback(
                problem = state.problem,
                result = state.result,
                modifier = Modifier.fillMaxWidth(),
                // Para os motivos mostrarem as palavras com os acentos que a mensagem tem.
                forms = remember(state.message) { originalForms(state.message) },
            )
        }
        if (state.result != null) {
            QuietButton(R.string.analysis_clear) {
                onClear()
                scope.launch { scrollState.animateScrollTo(0) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ArenaPreview() {
    GuardTheme {
        ArenaScreen(
            state = ArenaUiState(
                message = "Mensagem de exemplo.",
                result = SideBySide(
                    rules = Analysis.Alert(
                        signals = listOf(Signal("exemplo-pagamento", "Pede um pagamento.")),
                        notes = emptySet(),
                    ),
                    bayes = Analysis.NoAlert(weakSignals = emptyList(), notes = emptySet()),
                ),
            ),
            onMessageChange = {},
            onCompare = {},
            onPaste = {},
            onClear = {},
            onBack = {},
        )
    }
}

/** O texto que diz que abordagem o ecrã "Isto é burla?" usa. */
@StringRes
internal fun appUsesText(approach: Approach): Int = when (approach) {
    Approach.RULES -> R.string.arena_app_uses
    Approach.NAIVE_BAYES -> R.string.arena_app_uses_bayes
}
