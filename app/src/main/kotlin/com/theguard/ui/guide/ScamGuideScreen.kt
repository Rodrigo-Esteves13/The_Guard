package com.theguard.ui.guide

import android.os.SystemClock
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.guide.Situation
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.joinForSpeech
import com.theguard.ui.analysis.lineText
import com.theguard.ui.common.Appear
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ConfirmDialog
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.TapGuard
import com.theguard.ui.theme.GuardTheme

private val NoticePadding = 16.dp
private val ProgressHeight = 12.dp

// Espaço entre os parágrafos de um passo: maior do que entre linhas, para se ler aos bocados.
private val ParagraphSpacing = 20.dp

/**
 * Ecrã "Já caí numa burla": primeiro a pergunta "O que aconteceu?", depois um passo de cada vez,
 * só os dessa situação.
 *
 * @param step o passo a mostrar. Nulo: mostra a pergunta "O que aconteceu?" com as 4 respostas.
 * @param number número do passo dentro dos passos da situação escolhida, a contar de 1.
 * @param total quantos passos tem essa situação.
 * @param remoteApps nomes das aplicações de controlo remoto instaladas, mostrados no passo do
 * aparelho. Vazio: nada se mostra, porque não encontrar nenhuma não quer dizer que esteja tudo
 * bem.
 * @param onSituation a resposta escolhida na pergunta.
 * @param familyCall o botão de ligar a um familiar, mostrado no passo de pedir ajuda.
 * @param speech estado da leitura em voz alta.
 * @param onListen pede para ler o texto dado: o do passo que está no ecrã.
 */
@Composable
fun ScamGuideScreen(
    step: ScamStep?,
    number: Int,
    total: Int,
    remoteApps: List<String>,
    onSituation: (Situation) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    familyCall: @Composable () -> Unit = {},
) {
    // Mudar de passo cala a leitura do anterior.
    LaunchedEffect(step) { onStopListening() }

    // Um segundo toque logo a seguir, frequente em quem tem as mãos a tremer, saltava um passo.
    val tapGuard = remember { TapGuard(SystemClock::uptimeMillis) }
    LaunchedEffect(step) { tapGuard.changed() }

    val scrollState = rememberScrollState()
    // O passo novo começa a ver-se de cima. Rodar o telemóvel não mexe: o passo é o mesmo.
    var shownStep by rememberSaveable { mutableStateOf(step) }
    LaunchedEffect(step) {
        if (step != shownStep) {
            scrollState.scrollTo(0)
            shownStep = step
        }
    }

    // O passo em que o guia abriu. Se não for a pergunta, a pessoa está a retomar, e o que ficou
    // para trás pode ser de uma burla antiga: o "recomeçar" tem de se ver logo.
    val openedAt by rememberSaveable { mutableStateOf(step) }
    // Depois de mudar de passo, voltar ao do início não é retomar outra vez.
    var movedAway by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(step) {
        if (step != openedAt) movedAway = true
    }
    val resumed = step != null && !movedAway && step == openedAt

    if (step == null) {
        TriageQuestion(
            onSituation = onSituation,
            modifier = modifier,
            onBack = onBack,
            speech = speech,
            onListen = onListen,
            onStopListening = onStopListening,
        )
    } else {
        StepScreen(
            step = step,
            number = number,
            total = total,
            remoteApps = remoteApps,
            resumed = resumed,
            onNext = { if (tapGuard.accepts()) onNext() },
            onPrevious = onPrevious,
            onRestart = onRestart,
            onFinish = { if (tapGuard.accepts()) onFinish() },
            modifier = modifier,
            onBack = onBack,
            scrollState = scrollState,
            speech = speech,
            onListen = onListen,
            onStopListening = onStopListening,
            familyCall = familyCall,
        )
    }
}

/** Um passo do guia, com o "Passo seguinte" preso no fundo. No do banco, "Ligar" vem no topo. */
@Composable
private fun StepScreen(
    step: ScamStep,
    number: Int,
    total: Int,
    remoteApps: List<String>,
    resumed: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier,
    onBack: () -> Unit,
    scrollState: ScrollState,
    speech: SpeechState,
    onListen: (String) -> Unit,
    onStopListening: () -> Unit,
    familyCall: @Composable () -> Unit,
) {
    val isLast = number >= total
    // No passo do banco, o que se espera é que ligue: esse botão fica a cheio e o "Passo
    // seguinte" em tom claro.
    val callsBank = step == ScamStep.CALL_BANK
    // O aviso das aplicações de controlo remoto é só do passo do aparelho.
    val apps = remoteApps.takeIf { step == ScamStep.CHECK_DEVICE }.orEmpty()
    // "Recomeçar do início" pergunta primeiro: um toque sem querer perdia o passo guardado.
    var asksRestart by rememberSaveable { mutableStateOf(false) }
    if (asksRestart) {
        ConfirmDialog(
            question = R.string.guide_restart_question,
            confirm = R.string.guide_restart_yes,
            onConfirm = onRestart,
            onDismiss = { asksRestart = false },
        )
    }

    GuardScreen(
        modifier = modifier,
        onBack = onBack,
        scrollState = scrollState,
        // O "Passo seguinte" fica sempre à vista, por baixo do texto, sem ter de deslocar.
        pinned = {
            BigButton(
                text = if (isLast) R.string.guide_finish else R.string.guide_next,
                onClick = if (isLast) onFinish else onNext,
                primary = !callsBank,
            )
        },
    ) {
        ScreenHeader(title = R.string.guide_title, icon = R.drawable.ic_lifebuoy)
        if (resumed && !callsBank) {
            ResumedNotice(onRestart = { asksRestart = true })
        }
        GuideProgress(number, total)
        // Ligar ao banco é o mais urgente: o botão vem logo aqui, antes do texto, do "Ouvir" e do
        // convite a recomeçar. Por baixo deles ficava fora do ecrã, com o "Passo seguinte" à vista.
        if (callsBank) {
            CallBankButton()
            if (resumed) {
                ResumedNotice(onRestart = { asksRestart = true })
            }
        }
        // Antes do texto, para quem tem dificuldade em ler ver logo o botão.
        val lines = guideSpeech(step, number, total, apps, resumed)
        val spoken = joinForSpeech(lines.map { lineText(it) })
        ListenControls(spoken, speech, onListen, onStopListening)
        StepContent(step, number, total, apps)
        when (step) {
            ScamStep.ASK_FOR_HELP -> {
                familyCall()
                // Quem não quer contar à família tem a quem ligar neste mesmo passo.
                Text(
                    text = stringResource(R.string.guide_help_no_family),
                    style = MaterialTheme.typography.bodyLarge,
                )
                HelplineButton()
            }
            ScamStep.REPORT -> ReportButtons()
            else -> Unit
        }
        // No primeiro passo, volta à pergunta "O que aconteceu?".
        BigTonalButton(R.string.guide_previous, onClick = onPrevious)
        // Ao retomar, o "recomeçar" já está em cima.
        if (!resumed) {
            QuietButton(R.string.guide_restart, onClick = { asksRestart = true })
        }
    }
}

/** Ao retomar o guia a meio: o que ficou para trás pode ser de uma burla antiga. */
@Composable
private fun ColumnScope.ResumedNotice(onRestart: () -> Unit) {
    Text(
        text = stringResource(R.string.guide_resumed),
        style = MaterialTheme.typography.titleMedium,
    )
    BigTonalButton(R.string.guide_restart, onClick = onRestart)
}

/**
 * A pergunta "O que aconteceu?": cada resposta leva só aos passos que fazem falta. Antes dela,
 * o mais urgente, que vale para todos.
 *
 * As quatro respostas têm de se ver sem deslocar o ecrã: uma escondida é uma resposta que a pessoa
 * não sabe que existe. Por isso "Ouvir" vem depois delas e só há uma saída, a de baixo.
 */
@Composable
private fun TriageQuestion(
    onSituation: (Situation) -> Unit,
    modifier: Modifier,
    onBack: () -> Unit,
    speech: SpeechState,
    onListen: (String) -> Unit,
    onStopListening: () -> Unit,
) {
    GuardScreen(modifier = modifier, onBack = onBack, compact = true, showsStepBack = false) {
        ScreenHeader(title = R.string.guide_title, icon = R.drawable.ic_lifebuoy)
        // Anunciada pelo TalkBack quando se volta do primeiro passo para a pergunta.
        ContentCard(
            modifier = Modifier.semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            },
        ) {
            Text(
                text = stringResource(R.string.guide_triage_first),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.guide_triage_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }
        // Todas com o mesmo peso: nenhuma resposta é a "certa".
        Situation.entries.forEach { situation ->
            BigButton(text = answerOf(situation), onClick = { onSituation(situation) })
        }
        val spoken = joinForSpeech(triageSpeech().map { lineText(it) })
        ListenControls(spoken, speech, onListen, onStopListening)
    }
}

/**
 * Barra com o quanto já se andou. É só desenho: o texto "Passo n de m" diz o mesmo, por isso o
 * TalkBack não a lê.
 */
@Composable
private fun GuideProgress(number: Int, total: Int) {
    val done by animateFloatAsState(
        targetValue = number.toFloat() / total.coerceAtLeast(1),
        label = "guide-progress",
    )
    LinearProgressIndicator(
        progress = { done },
        modifier = Modifier
            .fillMaxWidth()
            .height(ProgressHeight)
            .clearAndSetSemantics {},
        // Sem o ponto no fim da barra, que parece um botão.
        drawStopIndicator = {},
    )
}

/**
 * Número, título e explicação do passo, e o aviso das aplicações de controlo remoto quando
 * há. Cada parágrafo da explicação fica separado, para se ler de relance. O TalkBack anuncia o
 * passo novo quando muda.
 */
@Composable
private fun StepContent(step: ScamStep, number: Int, total: Int, remoteApps: List<String>) {
    val text = textOf(step)
    Appear(
        key = step,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        ContentCard {
            Text(
                text = stringResource(R.string.guide_progress, number, total),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(text.title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            Column(verticalArrangement = Arrangement.spacedBy(ParagraphSpacing)) {
                paragraphsOf(stringResource(text.body)).forEach { paragraph ->
                    Text(text = paragraph, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        if (remoteApps.isNotEmpty()) {
            RemoteAppsNotice(remoteApps)
        }
    }
}

/** Cartão de aviso: nomeia as aplicações encontradas e diz o que fazer. */
@Composable
private fun RemoteAppsNotice(remoteApps: List<String>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(NoticePadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.guide_remote_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = lineText(remoteAppsLine(remoteApps)),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScamGuidePreview() {
    GuardTheme {
        ScamGuideScreen(
            step = ScamStep.CALL_BANK,
            number = 2,
            total = 6,
            remoteApps = emptyList(),
            onSituation = {},
            onNext = {},
            onPrevious = {},
            onRestart = {},
            onFinish = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TriagePreview() {
    GuardTheme {
        ScamGuideScreen(
            step = null,
            number = 0,
            total = 8,
            remoteApps = emptyList(),
            onSituation = {},
            onNext = {},
            onPrevious = {},
            onRestart = {},
            onFinish = {},
            onBack = {},
        )
    }
}
