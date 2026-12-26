package com.theguard.ui.training

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.speech.SpeechState
import com.theguard.training.Training
import com.theguard.training.TrainingMessage
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.announced
import com.theguard.ui.common.spokenPane
import com.theguard.ui.theme.GuardTheme
import kotlinx.coroutines.launch

private const val SLIDE_OUT_MILLIS = 200
private const val SLIDE_IN_MILLIS = 350
private val BadgePadding = 12.dp

/**
 * Modo treino: seis mensagens, uma a uma. A pessoa diz se desconfia e a app explica o que era.
 *
 * O título da explicação depende do que a pessoa respondeu, sem dizer certo nem errado. A resposta
 * só fica no ecrã.
 *
 * Não há tempo contado nem pontuação, e nada é guardado nem enviado: estas mensagens não passam
 * pelo detetor nem pela recolha.
 *
 * @param onListen pede para ler o texto dado, sempre texto da app.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrainingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
) {
    // Em que mensagem se vai, se já se respondeu a ela e o quê. Mantêm-se ao rodar o telemóvel.
    var index by rememberSaveable { mutableIntStateOf(0) }
    var answered by rememberSaveable { mutableStateOf(false) }
    var suspected by rememberSaveable { mutableStateOf(false) }
    val current = Training.messages.getOrNull(index)
    val scrollState = rememberScrollState()
    val explanation = remember { BringIntoViewRequester() }

    LaunchedEffect(index, answered) {
        // Espera um fotograma para a explicação já ter posição no ecrã.
        withFrameNanos { }
        if (answered) explanation.bringIntoView() else scrollState.scrollTo(0)
    }

    // Onde está a mensagem, de lado: 0 no sítio, -1 saiu pela esquerda, 1 ainda por entrar.
    val slide = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun change(newIndex: Int, newAnswered: Boolean) {
        // Um texto novo cala a leitura do anterior.
        onStopListening()
        index = newIndex
        answered = newAnswered
    }

    /** A mensagem anterior sai e a nova entra de lado, já no cimo do ecrã. */
    fun advance() {
        if (slide.isRunning) return
        onStopListening()
        scope.launch {
            slide.animateTo(-1f, tween(SLIDE_OUT_MILLIS))
            change(index + 1, false)
            scrollState.scrollTo(0)
            slide.snapTo(1f)
            slide.animateTo(0f, tween(SLIDE_IN_MILLIS))
        }
    }

    fun answer(suspects: Boolean) {
        suspected = suspects
        change(index, true)
    }

    GuardScreen(
        modifier = modifier,
        onBack = onBack,
        scrollState = scrollState,
        // Os "Voltar" vão para o fim: a mensagem e as duas respostas veem-se primeiro, e no fim do
        // treino ficam por baixo de "Treinar outra vez".
        backAtBottom = true,
    ) {
        ScreenHeader(title = R.string.training_title)
        Column(
            modifier = Modifier.graphicsLayer { translationX = slide.value * size.width },
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            if (current == null) {
                Text(
                    text = stringResource(R.string.training_end),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.announced(),
                )
                BigButton(R.string.training_again, onClick = { change(0, false) })
            } else {
                key(index) { Position(index, current) }
                MessageCard(current)
                if (!answered) {
                    val message = stringResource(current.message)
                    ListenControls(message, speech, onListen, onStopListening)
                    Text(
                        text = stringResource(R.string.training_question),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    // Os dois iguais: a app não empurra para nenhuma das respostas.
                    BigButton(R.string.training_suspect, onClick = { answer(true) })
                    BigButton(R.string.training_looks_normal, onClick = { answer(false) })
                } else {
                    Column(modifier = Modifier.bringIntoViewRequester(explanation).announced()) {
                        Explanation(current, replyTo(current, suspected))
                    }
                    val spoken = listOf(
                        stringResource(replyTo(current, suspected)),
                        stringResource(R.string.training_sign),
                        stringResource(current.sign),
                        stringResource(R.string.training_action),
                        stringResource(current.action),
                    ).joinToString("\n")
                    ListenControls(spoken, speech, onListen, onStopListening)
                    val last = index == Training.messages.lastIndex
                    BigButton(
                        if (last) R.string.training_finish else R.string.training_next,
                        onClick = ::advance,
                    )
                }
            }
        }
    }
}

/**
 * Em que mensagem se vai, em grande. Da segunda em diante diz também "Nova mensagem", em destaque,
 * e o TalkBack lê as duas coisas e o texto.
 */
@Composable
private fun Position(index: Int, training: TrainingMessage) {
    val position = stringResource(R.string.training_position, index + 1, Training.messages.size)
    val new = stringResource(R.string.training_new)
    val spoken = "$new, $position\n" + stringResource(training.message)
    Column(
        modifier = if (index == 0) Modifier else Modifier.spokenPane(spoken),
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        if (index > 0) {
            Text(
                text = new,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.shapes.medium,
                    )
                    .padding(BadgePadding)
                    .semantics { heading() },
            )
        }
        Text(text = position, style = MaterialTheme.typography.headlineMedium)
    }
}

/** A mensagem de treino. É texto simples: nada se carrega. */
@Composable
private fun MessageCard(training: TrainingMessage) {
    ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(R.string.analysis_message_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = stringResource(training.message), style = MaterialTheme.typography.titleLarge)
    }
}

/** O que se diz a quem respondeu: o que a mensagem era, sem certo nem errado. */
@StringRes
private fun replyTo(training: TrainingMessage, suspected: Boolean): Int = when {
    training.isScam && suspected -> R.string.training_scam_suspected
    training.isScam -> R.string.training_scam_trusted
    suspected -> R.string.training_real_suspected
    else -> R.string.training_real_trusted
}

/** O que era, o sinal a reparar e o que fazer. Sem certo nem errado. */
@Composable
private fun Explanation(training: TrainingMessage, @StringRes reply: Int) {
    ContentCard {
        Text(
            text = stringResource(reply),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.training_sign),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = stringResource(training.sign), style = MaterialTheme.typography.bodyLarge)
        Text(
            text = stringResource(R.string.training_action),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = stringResource(training.action), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainingPreview() {
    GuardTheme {
        TrainingScreen(onBack = {})
    }
}
