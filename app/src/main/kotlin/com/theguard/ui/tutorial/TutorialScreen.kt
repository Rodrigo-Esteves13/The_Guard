package com.theguard.ui.tutorial

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.appearance.MAX_FONT_SCALE
import com.theguard.appearance.TextSize
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.CardTitle
import com.theguard.ui.analysis.isScreenReaderOn
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.announced
import com.theguard.ui.common.spokenPane
import com.theguard.ui.home.VerifyButton
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.theme.alertColors
import kotlinx.coroutines.delay

private val BubblePadding = 20.dp
private val BandPadding = 12.dp
private val MenuBorder = 2.dp

// Toques curtos na mensagem até se dizer como premir, e até se oferecer avançar sem o fazer.
private const val TAPS_FOR_HINT = 1
private const val TAPS_FOR_HELP = 2
private const val HELP_AFTER_MS = 10_000L

/** Os passos do exemplo, um por ecrã. */
internal enum class TutorialStep { LETTERS, PRESS, CHOOSE, VERIFY, RESULT }

/** O que se diz em cada passo, no ecrã e em voz alta. */
private fun textsOf(step: TutorialStep): List<Int> = when (step) {
    TutorialStep.LETTERS -> listOf(R.string.tutorial_letters, R.string.tutorial_letters_sample)
    TutorialStep.PRESS -> listOf(R.string.tutorial_press)
    TutorialStep.CHOOSE -> listOf(R.string.tutorial_choose)
    TutorialStep.VERIFY -> listOf(R.string.tutorial_verify)
    TutorialStep.RESULT -> listOf(
        R.string.tutorial_warned,
        R.string.result_alert_title,
        R.string.result_alert_now,
        R.string.tutorial_done,
    )
}

/**
 * "Experimentar com um exemplo": copiar e verificar uma mensagem a fingir. Não toca na área de
 * transferência (a pessoa pode lá ter uma mensagem verdadeira), não passa pelo detetor nem pela
 * recolha e não guarda nada.
 *
 * @param textSize o tamanho da letra escolhido; o primeiro passo deixa aumentá-lo.
 * @param onExit "Sair do exemplo".
 * @param onStart "Começar", no fim.
 */
@Composable
fun TutorialScreen(
    onExit: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    textSize: TextSize = TextSize.NORMAL,
    onTextSize: (TextSize) -> Unit = {},
) {
    var step by rememberSaveable { mutableStateOf(TutorialStep.LETTERS) }
    var taps by rememberSaveable { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    LaunchedEffect(step) { scrollState.animateScrollTo(0) }

    fun go(next: TutorialStep) {
        // Um texto novo cala a leitura do anterior.
        onStopListening()
        step = next
        taps = 0
    }

    // O voltar do telemóvel recua um passo; no primeiro, sai do exemplo como o resto da app.
    BackHandler(enabled = step != TutorialStep.LETTERS) {
        go(TutorialStep.entries[step.ordinal - 1])
    }

    GuardScreen(modifier = modifier, scrollState = scrollState, header = { ExampleBand() }) {
        if (step != TutorialStep.RESULT) {
            val spoken = textsOf(step).map { stringResource(it) }.joinToString("\n")
            key(step) { Instruction(textsOf(step).first(), spoken) }
            ListenControls(spoken, speech, onListen, onStopListening)
        }
        when (step) {
            TutorialStep.LETTERS -> {
                // No tamanho do texto normal, que é o que mais muda com a escolha.
                Text(
                    text = stringResource(R.string.tutorial_letters_sample),
                    style = MaterialTheme.typography.bodyLarge,
                )
                BigButton(R.string.tutorial_letters_yes, onClick = { go(TutorialStep.PRESS) })
                // No máximo já não há para onde aumentar.
                val next = TextSize.entries.getOrNull(textSize.ordinal + 1)
                if (next != null && LocalDensity.current.fontScale < MAX_FONT_SCALE) {
                    BigTonalButton(
                        R.string.tutorial_letters_bigger,
                        onClick = {
                            onStopListening()
                            onTextSize(next)
                        },
                    )
                }
                // Quem aumentou a mais tem como voltar atrás aqui mesmo.
                if (textSize != TextSize.NORMAL) {
                    BigTonalButton(
                        R.string.tutorial_letters_smaller,
                        onClick = {
                            onStopListening()
                            onTextSize(TextSize.entries[textSize.ordinal - 1])
                        },
                    )
                }
            }

            TutorialStep.PRESS -> {
                // Quem treme arrasta o dedo, e isso não conta como toque: ao fim de um tempo no
                // passo a ajuda aparece na mesma.
                var waited by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    delay(HELP_AFTER_MS)
                    waited = true
                }
                val hold = if (isScreenReaderOn(LocalContext.current)) {
                    R.string.tutorial_hold_talkback
                } else {
                    R.string.tutorial_hold
                }
                // Por cima da mensagem: com a letra grande, por baixo ficava fora do ecrã.
                Column(modifier = Modifier.announced()) {
                    if (taps >= TAPS_FOR_HINT || waited) {
                        Text(
                            text = stringResource(hold),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                if (taps >= TAPS_FOR_HELP || waited) {
                    BigTonalButton(R.string.tutorial_show_me, onClick = { go(TutorialStep.CHOOSE) })
                }
                Bubble(onTap = { taps++ }, onLongPress = { go(TutorialStep.CHOOSE) })
            }

            TutorialStep.CHOOSE -> {
                // Por cima da mensagem: com a letra grande, por baixo ficava fora do ecrã.
                CopyMenu(onCopy = { go(TutorialStep.VERIFY) })
                Bubble()
            }

            TutorialStep.VERIFY -> VerifyButton(onClick = { go(TutorialStep.RESULT) })

            TutorialStep.RESULT -> {
                val spoken = textsOf(step).map { stringResource(it) }.joinToString("\n")
                Instruction(R.string.tutorial_warned, spoken)
                ListenControls(spoken, speech, onListen, onStopListening)
                ExampleAlert()
                Text(
                    text = stringResource(R.string.tutorial_done),
                    style = MaterialTheme.typography.titleLarge,
                )
                BigButton(R.string.tutorial_start, onClick = onStart)
                BigTonalButton(R.string.tutorial_again, onClick = { go(TutorialStep.LETTERS) })
            }
        }
        // No fim, "Começar" já sai do exemplo.
        if (step != TutorialStep.RESULT) {
            BigTonalButton(R.string.tutorial_exit, onClick = onExit, icon = R.drawable.ic_back)
        }
    }
}

/** "Exemplo", preso no topo: ninguém pode pensar que recebeu mesmo aquela mensagem. */
@Composable
private fun ExampleBand() {
    Text(
        text = stringResource(R.string.tutorial_example),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(BandPadding)
            .semantics { heading() },
    )
}

@Composable
private fun Instruction(@StringRes text: Int, pane: String) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.spokenPane(pane),
    )
}

/**
 * A mensagem de exemplo, um dos exemplos de "Burlas que andam por aí". Premir longamente abre o
 * menu; com o TalkBack é o gesto de premir, que ele anuncia.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Bubble(onTap: (() -> Unit)? = null, onLongPress: () -> Unit = {}) {
    val press = if (onTap == null) {
        Modifier
    } else {
        Modifier.combinedClickable(
            onClick = onTap,
            onLongClickLabel = stringResource(R.string.tutorial_copy),
            onLongClick = onLongPress,
        )
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .then(press),
    ) {
        Text(
            text = stringResource(R.string.scam_family_example),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(BubblePadding),
        )
    }
}

/** O menu que aparece ao premir, só com o que interessa. */
@Composable
private fun CopyMenu(onCopy: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(MenuBorder, MaterialTheme.colorScheme.outline),
        shadowElevation = BandPadding,
    ) {
        Column(modifier = Modifier.padding(BandPadding)) {
            BigButton(R.string.tutorial_copy, onClick = onCopy, icon = R.drawable.ic_paste)
        }
    }
}

/** O cimo do alerta, como no resultado verdadeiro. */
@Composable
private fun ExampleAlert() {
    val colors = alertColors()
    Card(
        colors = CardDefaults.cardColors(containerColor = colors.body, contentColor = colors.onBody),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.band)
                .padding(BubblePadding),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.onBand) {
                CardTitle(R.string.result_alert_title, icon = R.drawable.ic_warning)
            }
        }
        Text(
            text = stringResource(R.string.result_alert_now),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(BubblePadding),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TutorialPreview() {
    GuardTheme {
        TutorialScreen(onExit = {}, onStart = {})
    }
}
