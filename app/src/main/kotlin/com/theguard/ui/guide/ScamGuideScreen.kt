package com.theguard.ui.guide

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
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
import com.theguard.ui.common.Appear
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

private val NoticePadding = 16.dp
private val ProgressHeight = 8.dp

private data class StepText(@StringRes val title: Int, @StringRes val body: Int)

/** Textos de cada passo. O `when` obriga a dar texto a um passo novo. */
private fun textOf(step: ScamStep): StepText = when (step) {
    ScamStep.STOP -> StepText(R.string.guide_stop_title, R.string.guide_stop_body)
    ScamStep.CALL_BANK -> StepText(R.string.guide_bank_title, R.string.guide_bank_body)
    ScamStep.ASK_FOR_HELP -> StepText(R.string.guide_help_title, R.string.guide_help_body)
    ScamStep.CHECK_DEVICE -> StepText(R.string.guide_device_title, R.string.guide_device_body)
    ScamStep.CHANGE_PASSWORDS ->
        StepText(R.string.guide_passwords_title, R.string.guide_passwords_body)
    ScamStep.KEEP_EVIDENCE ->
        StepText(R.string.guide_evidence_title, R.string.guide_evidence_body)
    ScamStep.REPORT -> StepText(R.string.guide_report_title, R.string.guide_report_body)
    ScamStep.SECOND_SCAM ->
        StepText(R.string.guide_second_scam_title, R.string.guide_second_scam_body)
}

/**
 * Ecrã "Já caí numa burla": um passo de cada vez.
 *
 * @param familyCall o botão de ligar a um familiar, mostrado no passo de pedir ajuda.
 * @param remoteApps nomes das aplicações de controlo remoto instaladas, mostrados no passo do
 * aparelho. Vazio: nada se mostra, porque não encontrar nenhuma não quer dizer que esteja tudo
 * bem.
 */
@Composable
fun ScamGuideScreen(
    step: ScamStep,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRestart: () -> Unit,
    onFinish: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    remoteApps: List<String> = emptyList(),
    familyCall: @Composable () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    // O passo novo começa a ver-se de cima. Rodar o telemóvel não mexe: o passo é o mesmo.
    var shownStep by rememberSaveable { mutableStateOf(step) }
    LaunchedEffect(step) {
        if (step != shownStep) {
            scrollState.scrollTo(0)
            shownStep = step
        }
    }

    val isFirst = step == ScamStep.entries.first()
    val isLast = step == ScamStep.entries.last()
    // O passo em que o guia abriu. Se não for o primeiro, a pessoa está a retomar, e o que
    // ficou para trás pode ser de uma burla antiga: o "recomeçar" tem de se ver logo.
    val openedAt = rememberSaveable { step }
    // Depois de mudar de passo, voltar ao do início não é retomar outra vez.
    var movedAway by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(step) {
        if (step != openedAt) movedAway = true
    }
    val resumed = !isFirst && !movedAway && step == openedAt

    GuardScreen(modifier = modifier, onBack = onBack, scrollState = scrollState) {
        ScreenHeader(
            title = R.string.guide_title,
            intro = R.string.guide_intro,
            icon = R.drawable.ic_lifebuoy,
        )
        if (resumed) {
            Text(
                text = stringResource(R.string.guide_resumed),
                style = MaterialTheme.typography.titleMedium,
            )
            BigTonalButton(R.string.guide_restart, onClick = onRestart)
        }
        GuideProgress(step)
        StepContent(step, remoteApps.takeIf { step == ScamStep.CHECK_DEVICE }.orEmpty())
        if (step == ScamStep.ASK_FOR_HELP) {
            familyCall()
        }
        Button(
            onClick = if (isLast) onFinish else onNext,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonMinHeight),
        ) {
            ButtonText(if (isLast) R.string.guide_finish else R.string.guide_next)
        }
        if (!isFirst) {
            BigTonalButton(R.string.guide_previous, onClick = onPrevious)
        }
        // Ao retomar, o "recomeçar" já está em cima.
        if (!isFirst && !resumed) {
            TextButton(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ButtonMinHeight),
            ) {
                ButtonText(R.string.guide_restart)
            }
        }
    }
}

/**
 * Barra com o quanto já se andou. É só desenho: o texto "Passo n de 8" diz o mesmo, por isso o
 * TalkBack não a lê.
 */
@Composable
private fun GuideProgress(step: ScamStep) {
    val done by animateFloatAsState(
        targetValue = (step.ordinal + 1f) / ScamStep.entries.size,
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
 * há. O TalkBack anuncia o passo novo quando muda.
 */
@Composable
private fun StepContent(step: ScamStep, remoteApps: List<String>) {
    val text = textOf(step)
    Appear(
        key = step,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = stringResource(R.string.guide_progress, step.ordinal + 1, ScamStep.entries.size),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(text.title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(text.body), style = MaterialTheme.typography.bodyLarge)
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
            )
            Text(
                text = pluralStringResource(
                    R.plurals.guide_remote_body,
                    remoteApps.size,
                    remoteApps.joinToString(),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun ButtonText(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.titleMedium)
}

@Preview(showBackground = true)
@Composable
private fun ScamGuidePreview() {
    GuardTheme {
        ScamGuideScreen(
            step = ScamStep.CALL_BANK,
            onNext = {},
            onPrevious = {},
            onRestart = {},
            onFinish = {},
            onBack = {},
        )
    }
}
