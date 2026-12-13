package com.theguard.ui.analysis

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Signal
import com.theguard.speech.SpeechState
import com.theguard.ui.common.Appear
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.MessageActions
import com.theguard.ui.common.MessageField
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.SubmitButton
import com.theguard.ui.common.announced
import com.theguard.ui.common.isKeyboardOpen
import com.theguard.ui.common.readClipboardText
import com.theguard.ui.theme.GuardTheme
import kotlinx.coroutines.launch

private const val ANALYZED_MAX_LINES = 20

// "Colar mensagem" é o botão mais importante do ecrã vazio: um pouco mais alto do que os outros.
private val PasteMinHeight = 80.dp

private val HowToSteps = listOf(
    R.string.howto_step_1,
    R.string.howto_step_2,
    R.string.howto_step_3,
    R.string.howto_step_4,
)

/**
 * Ecrã "Isto é burla?". Só mostra o [state] e avisa quem o chama do que a pessoa fez.
 * A análise é feita fora daqui.
 *
 * @param speech estado da leitura em voz alta.
 * @param onListen pede para ler o texto dado (o do resultado, nunca a mensagem).
 * @param familyCall o botão de ligar a um familiar; vem de fora para as pré-visualizações
 * não precisarem de uma atividade. Sem alerta fica por baixo do resultado.
 * @param onFamilyCheck abre "É mesmo da família?", oferecido no alerta de falso familiar.
 * @param quickCall a versão baixa do botão de ligar, presa no fundo do ecrã quando há alerta:
 * vê-se sem deslocar. Nesse caso [familyCall] não aparece, para não haver dois.
 * @param onAlreadyActed abre "Já caí numa burla", pelo botão "Já paguei ou carreguei no link".
 * @param remoteWarning o aviso das aplicações de controlo à distância, mostrado no alerta só
 * quando a mensagem fala nelas.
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
    onFamilyCheck: () -> Unit = {},
    quickCall: @Composable () -> Unit = {},
    onAlreadyActed: () -> Unit = {},
    remoteWarning: @Composable () -> Unit = {},
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val feedbackRequester = remember { BringIntoViewRequester() }
    // Conta os pedidos para voltar a mostrar o resultado, mesmo quando ele não muda.
    var showRequests by remember { mutableIntStateOf(0) }
    val answered = state.result is Analysis.Alert || state.result is Analysis.NoAlert
    val hasAlert = state.result is Analysis.Alert
    // A ajuda "Como é que copio a mensagem?" está aberta.
    var showHowTo by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.answerId, state.problem, showRequests) {
        if (state.result != null || state.problem != null) {
            // Espera um fotograma para o resultado já ter posição no ecrã.
            withFrameNanos { }
            // Uma resposta está no topo do ecrã; um aviso está por baixo dos botões.
            if (answered) scrollState.animateScrollTo(0) else feedbackRequester.bringIntoView()
        }
    }

    // Um resultado novo (ou nenhum) cala a leitura do anterior.
    LaunchedEffect(state.answerId) { onStopListening() }

    // Fecha o teclado, faz a ação e pede para mostrar o resultado.
    fun runAndShowResult(action: () -> Unit) {
        focusManager.clearFocus()
        action()
        showRequests++
    }

    // Com o teclado aberto, "Analisar" fica preso logo acima dele, e não também no meio do ecrã.
    val pinSubmit = !answered && isKeyboardOpen()
    val submit = { runAndShowResult(onAnalyze) }

    GuardScreen(
        modifier = modifier,
        onBack = onBack,
        scrollState = scrollState,
        // Com uma resposta, o veredito é a primeira coisa no ecrã: o "Voltar ao início" vai para o fim.
        backAtBottom = answered,
        pinned = when {
            pinSubmit -> {
                { SubmitButton(R.string.analysis_analyze, state.message.isNotBlank(), submit) }
            }
            // Num alerta, ligar a um familiar fica sempre à vista, mesmo com a letra grande.
            hasAlert -> quickCall
            else -> null
        },
    ) {
        // Com uma resposta no ecrã mostra-se uma coisa de cada vez: a resposta fica no topo (o
        // título dela é o do ecrã) e a mensagem analisada passa para o fim, só para ler.
        if (!answered) {
            ScreenHeader(
                title = R.string.analysis_title,
                intro = R.string.analysis_intro,
                icon = R.drawable.ic_message,
            )
            // Colar é o caminho que funciona sempre: é a primeira coisa e a maior, por cima do
            // campo. Fica a cheio enquanto o campo está vazio; depois passa a cheio "Analisar".
            BigButton(
                text = R.string.analysis_paste,
                onClick = { runAndShowResult { onPaste(readClipboardText(context)) } },
                icon = R.drawable.ic_paste,
                primary = state.message.isBlank(),
                modifier = Modifier.heightIn(min = PasteMinHeight),
            )
            BigTonalButton(
                text = if (showHowTo) R.string.howto_close else R.string.howto_open,
                onClick = { showHowTo = !showHowTo },
                icon = R.drawable.ic_question,
            )
            if (showHowTo) {
                HowToCard()
            }
            MessageField(
                message = state.message,
                onMessageChange = onMessageChange,
                label = R.string.analysis_message_label,
            )
            MessageActions(
                hasText = state.message.isNotBlank(),
                showClear = state.message.isNotEmpty(),
                pasteLabel = R.string.analysis_paste,
                submitLabel = R.string.analysis_analyze,
                clearLabel = R.string.analysis_clear,
                onPaste = { runAndShowResult { onPaste(readClipboardText(context)) } },
                onSubmit = submit,
                onClear = onClear,
                showSubmit = !pinSubmit,
                // Já está por cima do campo.
                showPaste = false,
            )
        }
        Appear(
            key = state.answerId to state.problem,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(feedbackRequester),
        ) {
            val spoken = state.result?.let { result ->
                joinForSpeech(spokenLines(result, state.problem).map { line -> lineText(line) })
            }
            AnalysisFeedback(
                problem = state.problem,
                result = state.result,
                modifier = Modifier.announced(),
                // Dentro do cartão, logo a seguir ao veredito: vê-se sem deslocar o ecrã.
                listen = {
                    spoken?.let { ListenControls(it, speech, onListen, onStopListening) }
                },
                onFamilyCheck = onFamilyCheck,
                onAlreadyActed = onAlreadyActed,
                remoteWarning = {
                    if (mentionsRemoteAccess(state.result)) remoteWarning()
                },
            )
        }
        // Com alerta, o botão de ligar está preso no fundo do ecrã (quickCall).
        if (!hasAlert) {
            familyCall()
        }
        if (answered) {
            state.result?.let { ShareResultButton(it, state.message) }
            BigTonalButton(
                text = R.string.analysis_another,
                onClick = {
                    onClear()
                    scope.launch { scrollState.animateScrollTo(0) }
                },
                icon = R.drawable.ic_search,
            )
            AnalyzedMessage(state.message)
        }
    }
}

/**
 * Como trazer a mensagem para a app. Copiar existe sempre; partilhar diz-se com "se", porque nem
 * todas as apps de mensagens oferecem "Partilhar" para texto.
 */
@Composable
private fun HowToCard() {
    ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(R.string.howto_title),
            style = MaterialTheme.typography.titleLarge,
        )
        HowToSteps.forEach { step ->
            Text(text = stringResource(step), style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            text = stringResource(R.string.howto_share),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** A mensagem que foi analisada. É texto simples: nenhuma ligação fica clicável. */
@Composable
private fun AnalyzedMessage(message: String) {
    ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(R.string.analysis_message_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = ANALYZED_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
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
                    Signal(id = "exemplo-link", reason = "Tem um link."),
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
