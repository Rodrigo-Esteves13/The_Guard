package com.theguard.ui.analysis

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.Signal
import com.theguard.family.CallProblem
import com.theguard.speech.SpeechState
import com.theguard.ui.common.Appear
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.HowToCard
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.MessageActions
import com.theguard.ui.common.MessageField
import com.theguard.ui.common.RemoteAppsWarning
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.SubmitButton
import com.theguard.ui.common.announced
import com.theguard.ui.common.isKeyboardOpen
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.common.readClipboardText
import com.theguard.ui.common.spokenPane
import com.theguard.ui.family.CallProblemText
import com.theguard.ui.theme.GuardTheme
import kotlinx.coroutines.launch

private const val ANALYZED_MAX_LINES = 20

private val CheckedLineGap = 4.dp

// "Colar mensagem" é o botão mais importante do ecrã vazio: um pouco mais alto do que os outros.
private val PasteMinHeight = 80.dp

/**
 * Ecrã "Isto é burla?". Só mostra o [state] e avisa quem o chama do que a pessoa fez.
 * A análise é feita fora daqui.
 *
 * @param speech estado da leitura em voz alta.
 * @param onListen pede para ler o texto dado (o do resultado, nunca a mensagem).
 * @param familyCall o botão de ligar a um familiar; vem de fora para as pré-visualizações
 * não precisarem de uma atividade. Sem alerta fica por baixo do resultado.
 * @param secondCall o botão de ligar à segunda pessoa, quando há duas guardadas. Só se mostra num
 * alerta, no conteúdo que desliza (o botão da primeira está preso no fundo); sem alerta, vem dentro
 * de [familyCall]. Sem segunda pessoa não desenha nada.
 * @param onFamilyCheck abre "É mesmo da família?", oferecido no alerta de falso familiar.
 * @param quickCall a versão baixa do botão de ligar, presa no fundo do ecrã quando há alerta:
 * vê-se sem deslocar. Nesse caso [familyCall] não aparece, para não haver dois. O erro da chamada
 * fica no estado que recebe e mostra-se no topo, porque a zona presa não desloca.
 * @param onAlreadyActed abre "Já caí numa burla", pelo botão "Já paguei ou carreguei no link".
 * @param onThinksReal "Acho que esta mensagem é verdadeira", no alerta: mostra como confirmar.
 * @param onConfirmedReal "Já confirmei: é verdadeira": a resposta segue para a recolha.
 * @param remoteApps as aplicações de controlo à distância instaladas. No alerta de uma mensagem
 * que fala nisso aparecem num aviso, que também é lido em voz alta.
 * @param autoRead "Sempre, em voz alta": lê cada resposta nova, com o mesmo texto do botão. Com o
 * TalkBack não lê, para não falarem duas vozes.
 * @param onReadHandled a resposta nova já foi vista.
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
    secondCall: @Composable () -> Unit = {},
    onFamilyCheck: () -> Unit = {},
    quickCall: @Composable (MutableState<CallProblem?>) -> Unit = {},
    onAlreadyActed: () -> Unit = {},
    onThinksReal: () -> Unit = {},
    onConfirmedReal: () -> Unit = {},
    remoteApps: List<String> = emptyList(),
    autoRead: Boolean = false,
    onReadHandled: () -> Unit = {},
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
    // O campo para escrever só aparece a quem o pede com "Prefiro escrever", ou quando já há
    // texto ou um aviso (partilha, voltar da resposta, nada para colar).
    var writing by rememberSaveable { mutableStateOf(false) }
    val showField = writing || state.writing || state.message.isNotEmpty() || state.problem != null ||
        state.result != null
    // Depois de "Prefiro escrever" o cursor vai para o campo e o teclado abre.
    val fieldFocus = remember { FocusRequester() }
    var focusField by remember { mutableStateOf(state.writing) }
    LaunchedEffect(focusField) {
        if (focusField) {
            withFrameNanos { }
            fieldFocus.requestFocus()
            focusField = false
        }
    }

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

    // O erro do botão preso no fundo mostra-se por cima do resultado, e o ecrã vai até lá.
    val callProblem = rememberSaveable(state.answerId) { mutableStateOf<CallProblem?>(null) }
    LaunchedEffect(callProblem.value) {
        if (callProblem.value != null) scrollState.animateScrollTo(0)
    }

    // Copiou outra mensagem depois desta análise: o resultado no ecrã não é o dela.
    val copiedAnother = rememberCopiedSince(state.analyzedAt)
    // O botão que então aparece está no topo.
    LaunchedEffect(copiedAnother) {
        if (copiedAnother) scrollState.animateScrollTo(0)
    }

    // Fecha o teclado, faz a ação e pede para mostrar o resultado.
    fun runAndShowResult(action: () -> Unit) {
        focusManager.clearFocus()
        action()
        showRequests++
    }

    // Com o teclado aberto, "Analisar" fica preso logo acima dele, e não também no meio do ecrã.
    val pinSubmit = !answered && showField && isKeyboardOpen()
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
            hasAlert -> {
                { quickCall(callProblem) }
            }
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
                HowToCard(R.string.howto_step_4, speech, onListen, onStopListening)
            }
        }
        if (!answered && !showField) {
            BigTonalButton(
                text = R.string.analysis_write,
                onClick = {
                    writing = true
                    focusField = true
                },
            )
        }
        if (!answered && showField) {
            MessageField(
                message = state.message,
                onMessageChange = {
                    // Apagar tudo não esconde o campo debaixo dos dedos.
                    writing = true
                    onMessageChange(it)
                },
                label = R.string.analysis_message_label,
                modifier = Modifier.focusRequester(fieldFocus),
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
        // Por cima de tudo, para o resultado antigo não passar pelo da mensagem nova.
        if (answered && copiedAnother) {
            Box(modifier = Modifier.spokenPane(stringResource(R.string.analysis_check_new))) {
                BigButton(
                    text = R.string.analysis_check_new,
                    onClick = { runAndShowResult { onPaste(readClipboardText(context)) } },
                    icon = R.drawable.ic_paste,
                )
            }
        }
        // Qual foi a mensagem verificada. Fora da zona anunciada e da leitura em voz alta.
        // Com a letra grande fica depois do cartão, para o veredito estar no topo.
        val checkedFirst = hasRoomForDecoration()
        if (checkedFirst && answered && state.message.isNotBlank()) {
            CheckedMessage(state.message)
        }
        // Numa só coluna, sem espaço entre os dois: o erro da chamada só ocupa lugar quando há.
        Column {
            // Só uma linha, colada ao cartão: cada ponto a mais empurrava as ordens para fora.
            if (!checkedFirst && answered && state.message.isNotBlank()) {
                CheckedLine(state.message)
                Spacer(Modifier.height(CheckedLineGap))
            }
            if (hasAlert) {
                CallProblemText(callProblem.value, PaddingValues(bottom = ItemSpacing))
            }
            Appear(
                key = state.answerId to state.problem,
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(feedbackRequester),
            ) {
                val spoken = state.result?.let { result ->
                    val lines = spokenLines(result, state.problem, remoteApps)
                    joinForSpeech(lines.map { line -> lineText(line) })
                }
                // Depois do efeito que cala a leitura anterior, declarado mais acima.
                if (state.readPending && answered && spoken != null) {
                    LaunchedEffect(state.answerId) {
                        if (autoRead && !isScreenReaderOn(context)) onListen(spoken)
                        onReadHandled()
                    }
                }
                // O veredito é dito pelo nome do painel; a zona anunciada fica para o aviso de que
                // não há texto, que aparece num ecrã já aberto.
                val pane = state.result?.let { result ->
                    paneTexts(result).map { stringResource(it) }.joinToString("\n")
                }
                val paneModifier = if (pane == null) Modifier else Modifier.spokenPane(pane)
                key(state.answerId) {
                    Box(modifier = paneModifier.fillMaxWidth()) {
                        AnalysisFeedback(
                            problem = state.problem,
                            result = state.result,
                            modifier = if (state.problem != null) {
                                Modifier.announced()
                            } else {
                                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
                            },
                            // Dentro do cartão, logo a seguir ao veredito: vê-se sem deslocar o ecrã.
                            listen = {
                                spoken?.let { ListenControls(it, speech, onListen, onStopListening) }
                            },
                            onFamilyCheck = onFamilyCheck,
                            onAlreadyActed = onAlreadyActed,
                            realStep = RealStep(
                                howShown = state.realHowShown,
                                thanked = state.realThanked,
                                onThinks = onThinksReal,
                                onConfirmed = onConfirmedReal,
                            ),
                            remoteWarning = {
                                // Sem bloco à parte: entra no que o TalkBack anuncia com o resultado.
                                if (mentionsRemoteAccess(state.result)) {
                                    RemoteAppsWarning(remoteApps, ownBlock = false)
                                }
                            },
                        )
                    }
                }
            }
        }
        if (!checkedFirst && answered && state.message.isNotBlank()) {
            CheckedMessage(state.message)
        }
        // Com alerta, o botão de ligar está preso no fundo do ecrã (quickCall).
        if (!hasAlert) {
            familyCall()
        } else {
            secondCall()
        }
        if (answered) {
            // Uma resposta sem mensagem só existe depois de o Android fechar a app: a mensagem não
            // se guarda, por isso não há o que enviar nem mostrar.
            val messageLost = state.message.isBlank()
            if (!messageLost) {
                state.result?.let { ShareResultButton(it, state.message) }
            }
            BigTonalButton(
                text = R.string.analysis_another,
                onClick = {
                    writing = false
                    onClear()
                    scope.launch { scrollState.animateScrollTo(0) }
                },
                icon = R.drawable.ic_search,
            )
            if (messageLost) {
                ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                    Text(
                        text = stringResource(R.string.analysis_message_lost),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else {
                AnalyzedMessage(state.message)
            }
        }
    }
}

/** O TalkBack (ou outro leitor com exploração por toque) está ligado. */
internal fun isScreenReaderOn(context: Context): Boolean {
    val manager = context.getSystemService(AccessibilityManager::class.java) ?: return false
    return manager.isEnabled && manager.isTouchExplorationEnabled
}

/**
 * A mensagem que foi analisada. É texto simples: nenhuma ligação fica clicável. Uma mensagem
 * comprida aparece cortada, com um botão para a ver toda.
 */
@Composable
private fun AnalyzedMessage(message: String) {
    var showAll by rememberSaveable(message) { mutableStateOf(false) }
    var cut by remember(message) { mutableStateOf(false) }
    ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(R.string.analysis_message_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (showAll) Int.MAX_VALUE else ANALYZED_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!showAll) cut = it.hasVisualOverflow },
        )
        if (cut && !showAll) {
            BigTonalButton(R.string.analysis_show_all, onClick = { showAll = true })
        }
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
