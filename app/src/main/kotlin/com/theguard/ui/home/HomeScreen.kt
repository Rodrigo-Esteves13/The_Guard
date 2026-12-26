package com.theguard.ui.home

import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.speech.SpeechState
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.HowToCard
import com.theguard.ui.common.announced
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.common.readClipboardText
import com.theguard.ui.common.rememberPressFeedback
import com.theguard.ui.theme.GuardTheme

// O botão principal é muito maior do que todos os outros: é o único que a pessoa tem de achar.
private val VerifyMinHeight = 112.dp
private val VerifyPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp)
private val RowMinHeight = 64.dp
private val RowPadding = 8.dp
private val StepNumberSize = 48.dp
private val StepNumberBorder = 3.dp
private val StepSpacing = 16.dp
private val ProgressSpacing = 8.dp
private val ProgressHeight = 12.dp
private val SectionSpacing = 8.dp

/** O progresso do guia que ficou a meio. */
private data class Resume(val step: Int, val total: Int)

/**
 * Ecrã de início: diz o que fazer em dois passos e tem um só botão grande. O resto fica numa
 * lista pequena, "Outras ajudas".
 *
 * A área de transferência só se lê quando a pessoa carrega no botão.
 *
 * @param resumeStep passo em que ficou o guia "Já caí numa burla"; nulo se não começou.
 * @param onVerify recebe o texto copiado, nunca vazio.
 * @param onType abre "Isto é burla?" para escrever. Só se oferece quando não há nada copiado: sem
 * isto não se chegava ao campo a partir do início.
 * @param privacy o que acontece às mensagens, conforme o que a pessoa escolheu.
 * @param question a pergunta sobre uma mensagem verificada antes, quando há uma.
 * @param remoteWarning o aviso de uma aplicação de controlo à distância instalada. Fica por cima
 * de tudo o que se carrega: quem está a ser controlado tem de o ver logo.
 * @param onListen pede para ler o texto dado: os passos de como copiar.
 * @param pendingIncidents avisos por resolver; nulo se ainda não houve nenhum aviso.
 */
@Composable
fun HomeScreen(
    resumeStep: Int?,
    totalSteps: Int,
    onOpen: (Screen) -> Unit,
    onVerify: (String) -> Unit,
    modifier: Modifier = Modifier,
    onType: () -> Unit = {},
    @StringRes privacy: Int = R.string.home_privacy,
    question: @Composable () -> Unit = {},
    remoteWarning: @Composable () -> Unit = {},
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    pendingIncidents: Int? = null,
) {
    val context = LocalContext.current
    var nothingCopied by rememberSaveable { mutableStateOf(false) }
    var showHowTo by rememberSaveable { mutableStateOf(false) }

    // Quem sai para copiar não pode voltar e ver ainda "nada copiado", como se a cópia tivesse
    // falhado. Rodar o telemóvel também para o ecrã, mas não é sair dele.
    val activity = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) nothingCopied = false
    }

    fun verify() {
        val text = readClipboardText(context)
        if (text.isNullOrBlank()) {
            // Sem nada copiado: diz o que fazer e mostra como se copia.
            nothingCopied = true
            showHowTo = true
        } else {
            nothingCopied = false
            showHowTo = false
            onVerify(text)
        }
    }

    // Sair do início para outro ecrã também esquece o "nada copiado".
    fun open(screen: Screen) {
        nothingCopied = false
        onOpen(screen)
    }

    GuardScreen(modifier = modifier) {
        // Com a letra muito grande o nome sai, para o botão azul caber no primeiro ecrã.
        if (hasRoomForDecoration()) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(R.string.home_headline),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        remoteWarning()
        Step(1, R.string.home_step_1)
        Step(2, R.string.home_step_2)
        VerifyButton(onClick = ::verify)
        Column(modifier = Modifier.announced()) {
            if (nothingCopied) {
                Text(
                    text = stringResource(R.string.home_nothing_copied),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        BigTonalButton(
            text = if (showHowTo) R.string.howto_close else R.string.home_howto_open,
            onClick = { showHowTo = !showHowTo },
            icon = R.drawable.ic_question,
        )
        if (showHowTo) {
            HowToCard(R.string.home_howto_step_4, speech, onListen, onStopListening)
            BigTonalButton(R.string.tutorial_open, onClick = { open(Screen.TUTORIAL) })
        }
        if (nothingCopied) {
            BigTonalButton(
                text = R.string.analysis_write,
                onClick = {
                    // Ao voltar, o início está limpo.
                    nothingCopied = false
                    showHowTo = false
                    onType()
                },
            )
        }
        question()
        OtherHelp(resumeStep?.let { Resume(it, totalSteps) }, pendingIncidents, ::open)
        Text(
            text = stringResource(privacy),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SectionSpacing),
        )
        // A comparação das duas abordagens é para a demonstração do projeto, não para quem usa a
        // app: abre-se nas Definições.
    }
}

/** Um passo numerado. O TalkBack lê o número e a frase de uma vez. */
@Composable
private fun Step(number: Int, @StringRes text: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StepSpacing),
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        // Com a letra muito grande o número não cabe no círculo: fica só o número.
        if (hasRoomForDecoration()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .sizeIn(minWidth = StepNumberSize, minHeight = StepNumberSize)
                    .border(StepNumberBorder, MaterialTheme.colorScheme.primary, CircleShape),
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Text(text = "$number.", style = MaterialTheme.typography.titleLarge)
        }
        Text(text = stringResource(text), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
internal fun VerifyButton(onClick: () -> Unit) {
    val press = rememberPressFeedback()
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        contentPadding = VerifyPadding,
        interactionSource = press.source,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = VerifyMinHeight)
            .then(press.modifier),
    ) {
        Text(
            text = stringResource(R.string.home_verify),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
    }
}

/** As outras ajudas, em linhas altas separadas por traços. */
@Composable
private fun OtherHelp(resume: Resume?, pendingIncidents: Int?, onOpen: (Screen) -> Unit) {
    Column(modifier = Modifier.padding(top = SectionSpacing)) {
        Text(
            text = stringResource(R.string.home_other),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(bottom = SectionSpacing)
                .semantics { heading() },
        )
        HorizontalDivider()
        if (pendingIncidents != null) {
            val note = if (pendingIncidents == 0) {
                stringResource(R.string.home_incidents_done)
            } else {
                stringResource(R.string.home_incidents_pending, pendingIncidents)
            }
            HelpRow(R.string.incidents_title, { onOpen(Screen.INCIDENTS) }, note = note)
        }
        HelpRow(R.string.family_check_title, { onOpen(Screen.FAMILY_CHECK) })
        HelpRow(R.string.guide_title, { onOpen(Screen.SCAM_GUIDE) }, resume)
        HelpRow(R.string.scams_title, { onOpen(Screen.KNOWN_SCAMS) })
        HelpRow(R.string.settings_open, { onOpen(Screen.SETTINGS) })
    }
}

@Composable
private fun HelpRow(
    @StringRes title: Int,
    onClick: () -> Unit,
    resume: Resume? = null,
    note: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StepSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = RowMinHeight)
            .padding(RowPadding),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(title), style = MaterialTheme.typography.titleLarge)
            resume?.let { ResumeProgress(it) }
            note?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
        }
        // Só desenho: diz que a linha abre outro ecrã.
        Text(
            text = "\u203A",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
    HorizontalDivider()
}

/** "Parou no passo 3 de 8" e uma barra. A barra é só desenho: o texto diz o mesmo. */
@Composable
private fun ResumeProgress(resume: Resume) {
    Text(
        text = stringResource(R.string.home_guide_resume, resume.step, resume.total),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = ProgressSpacing),
    )
    LinearProgressIndicator(
        progress = { resume.step.toFloat() / resume.total },
        drawStopIndicator = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = ProgressSpacing)
            .height(ProgressHeight)
            .clearAndSetSemantics {},
    )
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    GuardTheme {
        HomeScreen(resumeStep = 3, totalSteps = ScamStep.entries.size, onOpen = {}, onVerify = {})
    }
}
