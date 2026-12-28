package com.theguard.ui.home

import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.clipboard.AUTO_CHECK_COPIES
import com.theguard.clipboard.WaitingCopy
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.speech.SpeechState
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.HowToCard
import com.theguard.ui.common.HowToDrawing
import com.theguard.ui.common.HowToStep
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
private val StepsPadding = 10.dp
private val ChevronSize = 32.dp
private val StepSpacing = 16.dp
private val ProgressSpacing = 8.dp
private val ProgressHeight = 12.dp
private val SectionSpacing = 8.dp
private const val HALF_TURN = 180f

/** O progresso do guia que ficou a meio. */
private data class Resume(val step: Int, val total: Int)

/** Porque é que "Verificar agora" não verificou nada. */
private enum class CopyProblem(@StringRes val text: Int) {
    /** Não há texto copiado. */
    NOTHING(R.string.home_nothing_copied),

    /** Há texto, mas não tem forma de mensagem: pode ser uma senha, e não se mostra. */
    NOT_A_MESSAGE(R.string.home_not_a_message),
}

/**
 * Ecrã de início, com uma coisa a fazer de cada vez. Sem nada copiado mostra os passos de copiar e
 * não tem botão de verificar, que antes se carregava cedo demais. Com um texto copiado que ainda não
 * foi verificado, é o botão grande que aparece. "Já caí numa burla" está sempre à vista; o resto abre
 * em "Outras ajudas".
 *
 * Aqui o texto copiado só se lê quando a pessoa carrega em "Verificar agora". A mensagem acabada de
 * copiar já foi verificada antes de este ecrã aparecer (ver `MainActivity`).
 *
 * @param resumeStep passo em que ficou o guia "Já caí numa burla"; nulo se não começou.
 * @param copy se há um texto copiado por verificar.
 * @param onVerify recebe o texto copiado, nunca vazio e com forma de mensagem.
 * @param canCheck se o texto copiado tem forma de mensagem.
 * @param onNothingToCheck o que estava copiado afinal não tem texto, ou não é uma mensagem.
 * @param onType abre "Isto é burla?" para escrever, a partir da ajuda.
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
    copy: WaitingCopy = WaitingCopy.NONE,
    canCheck: (String) -> Boolean = { true },
    onNothingToCheck: () -> Unit = {},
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
    var problem by rememberSaveable { mutableStateOf<CopyProblem?>(null) }
    var showHowTo by rememberSaveable { mutableStateOf(false) }
    var showOther by rememberSaveable { mutableStateOf(false) }
    val shown = if (problem != null) WaitingCopy.NONE else copy

    // As outras ajudas abrem por baixo do que se vê: o ecrã vai até elas.
    val scrollState = rememberScrollState()
    var otherRequests by remember { mutableIntStateOf(0) }
    LaunchedEffect(otherRequests) {
        if (otherRequests == 0 || !showOther) return@LaunchedEffect
        withFrameNanos { }
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    // Quem volta com uma mensagem copiada tem de ver logo o botão de a verificar, que está em cima. A
    // frase que diz porque não se verificou nada também.
    LaunchedEffect(shown, problem) {
        if (shown != WaitingCopy.NONE || problem != null) scrollState.scrollTo(0)
    }

    // Quem sai para copiar não pode voltar e ver ainda a frase da cópia anterior, como se a nova
    // tivesse falhado. Rodar o telemóvel também para o ecrã, mas não é sair dele.
    val activity = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) problem = null
    }

    fun verify() {
        val text = readClipboardText(context)
        when {
            text.isNullOrBlank() -> {
                // Sem nada copiado: diz o que fazer e mostra como se copia.
                problem = CopyProblem.NOTHING
                showHowTo = true
                onNothingToCheck()
            }
            !canCheck(text) -> {
                // Não se analisa nem se mostra. Os passos de copiar ficam logo por baixo da frase.
                problem = CopyProblem.NOT_A_MESSAGE
                showHowTo = false
                onNothingToCheck()
            }
            else -> onVerify(text)
        }
    }

    GuardScreen(modifier = modifier, scrollState = scrollState, compact = true) {
        // Com a letra muito grande o nome sai, para o que há a fazer caber no primeiro ecrã.
        if (hasRoomForDecoration()) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(headline(shown)),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        remoteWarning()
        Column(modifier = Modifier.announced()) {
            problem?.let {
                Text(text = stringResource(it.text), style = MaterialTheme.typography.titleMedium)
            }
        }
        if (shown != WaitingCopy.NONE) {
            VerifyButton(R.string.home_verify, onClick = ::verify)
        } else if (!showHowTo) {
            CopySteps()
            // Quem não tem a mensagem para copiar vê logo a outra maneira, sem abrir a ajuda.
            if (problem == CopyProblem.NOT_A_MESSAGE) {
                BigTonalButton(R.string.analysis_write, onClick = onType)
            }
        }
        // Quem acabou de copiar já sabe como se faz.
        if (shown != WaitingCopy.JUST_COPIED) {
            BigTonalButton(
                text = when {
                    showHowTo -> R.string.howto_close
                    shown == WaitingCopy.DOUBTFUL -> R.string.home_not_copied
                    else -> R.string.home_howto_open
                },
                onClick = { showHowTo = !showHowTo },
                icon = R.drawable.ic_question.takeIf { hasRoomForDecoration() },
            )
            if (showHowTo) {
                HowToCard(R.string.home_step_back, speech, onListen, onStopListening)
                BigTonalButton(R.string.tutorial_open, onClick = { onOpen(Screen.TUTORIAL) })
                BigTonalButton(
                    text = R.string.analysis_write,
                    onClick = onType,
                )
            }
        }
        question()
        Column {
            HorizontalDivider()
            HelpRow(
                title = R.string.guide_title,
                onClick = { onOpen(Screen.SCAM_GUIDE) },
                resume = resumeStep?.let { Resume(it, totalSteps) },
            )
            OtherHelpRow(
                expanded = showOther,
                onClick = {
                    showOther = !showOther
                    otherRequests++
                },
            )
            if (showOther) OtherHelp(pendingIncidents, privacy, onOpen)
        }
        // A comparação das duas abordagens é para a demonstração do projeto, não para quem usa a
        // app: abre-se nas Definições.
    }
}

@StringRes
private fun headline(copy: WaitingCopy): Int = when (copy) {
    WaitingCopy.NONE -> R.string.home_headline
    WaitingCopy.JUST_COPIED -> R.string.home_copied
    // Pode ser um texto antigo, de outro assunto: pergunta-se, em vez de afirmar.
    WaitingCopy.DOUBTFUL -> R.string.home_copied_question
}

/** Como se copia, em três passos com desenho. */
@Composable
private fun CopySteps() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(StepsPadding),
            verticalArrangement = Arrangement.spacedBy(StepsPadding),
        ) {
            HowToStep(1, HowToDrawing.HOLD, R.string.home_step_hold)
            HowToStep(2, HowToDrawing.COPY, R.string.howto_copy, note = R.string.home_step_whatsapp)
            HowToStep(3, HowToDrawing.BACK, R.string.home_step_back)
        }
    }
}

/** O botão enorme do início, também usado no exemplo. */
@Composable
internal fun VerifyButton(@StringRes text: Int, onClick: () -> Unit) {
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
            text = stringResource(text),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
    }
}

/** "Outras ajudas": abre e fecha a lista por baixo. O TalkBack diz se está aberta. */
@Composable
private fun OtherHelpRow(expanded: Boolean, onClick: () -> Unit) {
    val state = stringResource(
        if (expanded) R.string.scams_state_open else R.string.scams_state_closed,
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(StepSpacing),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = state }
            .heightIn(min = RowMinHeight)
            .padding(RowPadding),
    ) {
        Text(
            text = stringResource(R.string.home_other),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = painterResource(R.drawable.ic_expand),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(ChevronSize).rotate(if (expanded) HALF_TURN else 0f),
        )
    }
    HorizontalDivider()
}

/** As outras ajudas, em linhas altas separadas por traços, e o que acontece às mensagens. */
@Composable
private fun OtherHelp(pendingIncidents: Int?, @StringRes privacy: Int, onOpen: (Screen) -> Unit) {
    HelpRow(R.string.family_check_title, { onOpen(Screen.FAMILY_CHECK) })
    if (pendingIncidents != null) {
        val note = if (pendingIncidents == 0) {
            stringResource(R.string.home_incidents_done)
        } else {
            stringResource(R.string.home_incidents_pending, pendingIncidents)
        }
        HelpRow(R.string.incidents_title, { onOpen(Screen.INCIDENTS) }, note = note)
    }
    HelpRow(R.string.scams_title, { onOpen(Screen.KNOWN_SCAMS) })
    HelpRow(R.string.settings_open, { onOpen(Screen.SETTINGS) })
    val notes = listOf(privacy) + if (AUTO_CHECK_COPIES) listOf(R.string.home_privacy_copy) else emptyList()
    Text(
        text = notes.map { stringResource(it) }.joinToString(" "),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = SectionSpacing),
    )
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
