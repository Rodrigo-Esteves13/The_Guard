package com.theguard.ui.tutorial

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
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
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.announced
import com.theguard.ui.common.spokenPane
import com.theguard.ui.home.VerifyButton
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.theme.alertColors
import kotlinx.coroutines.delay

private val BubblePadding = 20.dp
private val BandPadding = 12.dp
private val MenuBorder = 2.dp
private val PressBorder = 3.dp
private val FingerSize = 88.dp
private val FingerTravel = 24.dp
private const val FINGER_TILT = -25f

// Onde está a ponta do indicador no desenho (ver ic_finger) e onde ela toca na mensagem.
private const val TIP_X = 21f / 48f
private const val TIP_Y = 3f / 48f
private const val TIP_ACROSS = 0.6f
private val TipDown = 44.dp
private val RingRadius = 22.dp
private const val GESTURE_MILLIS = 2_600

// A parte do ciclo em que o dedo sobe até tocar; no resto fica lá e o anel enche.
private const val GESTURE_DOWN = 0.3f

// Quanto tempo o dedo tem de ficar na mensagem, e em quantos saltos a barra enche. Contado em
// tempo, e não numa animação, para ser igual com as animações do telemóvel desligadas.
private const val HOLD_MILLIS = 1_000L
private const val HOLD_STEPS = 20

// Quem treme ou arrasta um pouco o dedo continua a premir. Passando disto, está a deslocar a página.
private val DragAllowed = 48.dp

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
    // Largou antes de tempo pelo menos uma vez: diz-se logo o que faltou.
    var releasedEarly by rememberSaveable { mutableStateOf(false) }
    // O dedo está em cima da mensagem do exemplo.
    var holding by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    LaunchedEffect(step) { scrollState.animateScrollTo(0) }

    fun go(next: TutorialStep) {
        // Um texto novo cala a leitura do anterior.
        onStopListening()
        step = next
        releasedEarly = false
        holding = false
    }

    // O voltar do telemóvel recua um passo; no primeiro, sai do exemplo como o resto da app.
    BackHandler(enabled = step != TutorialStep.LETTERS) {
        go(TutorialStep.entries[step.ordinal - 1])
    }

    GuardScreen(modifier = modifier, scrollState = scrollState, header = { ExampleBand() }) {
        val spoken = textsOf(step).map { stringResource(it) }.joinToString("\n")
        if (step == TutorialStep.PRESS) {
            key(step) { PressInstruction(holding, releasedEarly, spoken) }
        } else if (step != TutorialStep.RESULT) {
            key(step) { Instruction(textsOf(step).first(), spoken) }
        }
        when (step) {
            TutorialStep.LETTERS -> {
                ListenControls(spoken, speech, onListen, onStopListening)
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
                if (isScreenReaderOn(LocalContext.current)) {
                    Text(
                        text = stringResource(R.string.tutorial_hold_talkback),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                PressBubble(
                    holding = holding,
                    onHolding = { holding = it },
                    onReleasedEarly = { releasedEarly = true },
                    onHeld = { go(TutorialStep.CHOOSE) },
                )
                // Está lá desde o início, discreto, e antes de "Ouvir" para se ver sem deslocar.
                QuietButton(R.string.tutorial_show_me) { go(TutorialStep.CHOOSE) }
                ListenControls(spoken, speech, onListen, onStopListening)
            }

            TutorialStep.CHOOSE -> {
                // Por cima da mensagem: com a letra grande, por baixo ficava fora do ecrã.
                CopyMenu(onCopy = { go(TutorialStep.VERIFY) })
                Bubble()
                ListenControls(spoken, speech, onListen, onStopListening)
            }

            TutorialStep.VERIFY -> {
                VerifyButton(onClick = { go(TutorialStep.RESULT) })
                ListenControls(spoken, speech, onListen, onStopListening)
            }

            TutorialStep.RESULT -> {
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
 * O que se diz no passo de premir: o que fazer, "não largue" com a barra enquanto o dedo lá está,
 * ou "largou cedo". As três ocupam sempre o mesmo espaço, o da maior, para a mensagem não sair do
 * sítio debaixo do dedo, e só uma se vê.
 */
@Composable
private fun PressInstruction(holding: Boolean, releasedEarly: Boolean, pane: String) {
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(holding) {
        progress = 0f
        if (!holding) return@LaunchedEffect
        // Só o desenho da barra. Quem conta o tempo é o gesto.
        repeat(HOLD_STEPS) {
            delay(HOLD_MILLIS / HOLD_STEPS)
            progress = (it + 1f) / HOLD_STEPS
        }
    }

    fun shownIf(visible: Boolean) =
        if (visible) Modifier.announced() else Modifier.alpha(0f).clearAndSetSemantics {}

    Box(modifier = Modifier.fillMaxWidth().spokenPane(pane)) {
        Text(
            text = stringResource(R.string.tutorial_press),
            style = MaterialTheme.typography.headlineSmall,
            modifier = shownIf(!holding && !releasedEarly),
        )
        // Na cor normal: não é o aviso de burla nem um erro.
        Text(
            text = stringResource(R.string.tutorial_released),
            style = MaterialTheme.typography.headlineSmall,
            modifier = shownIf(!holding && releasedEarly),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(BandPadding),
            modifier = shownIf(holding),
        ) {
            Text(
                text = stringResource(R.string.tutorial_holding),
                style = MaterialTheme.typography.headlineSmall,
            )
            LinearProgressIndicator(
                progress = { progress },
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(BandPadding)
                    .clearAndSetSemantics {},
            )
        }
    }
}

/**
 * A mensagem de exemplo, um dos exemplos de "Burlas que andam por aí".
 *
 * @param over o que se desenha por cima do texto, sem lhe mudar o sítio.
 */
@Composable
private fun Bubble(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    border: BorderStroke? = null,
    over: @Composable BoxScope.() -> Unit = {},
) {
    Surface(
        color = color,
        shape = MaterialTheme.shapes.large,
        border = border,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.padding(BubblePadding)) {
            Text(
                text = stringResource(R.string.scam_family_example),
                style = MaterialTheme.typography.titleLarge,
            )
            over()
        }
    }
}

/**
 * A mensagem onde se prime: tem contorno, mostra o gesto e muda de cor enquanto o dedo lá está.
 * Com o TalkBack o gesto é o de premir, que ele anuncia.
 */
@Composable
private fun PressBubble(
    holding: Boolean,
    onHolding: (Boolean) -> Unit,
    onReleasedEarly: () -> Unit,
    onHeld: () -> Unit,
) {
    val holds by rememberUpdatedState(onHolding)
    val held by rememberUpdatedState(onHeld)
    val releasedEarly by rememberUpdatedState(onReleasedEarly)
    val copyLabel = stringResource(R.string.tutorial_copy)
    val touch = Modifier
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val allowed = DragAllowed.toPx()
                holds(true)
                // Verdadeiro se largou, falso se arrastou; nulo se ficou o tempo todo.
                val lifted = withTimeoutOrNull(HOLD_MILLIS) {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || change.isConsumed) break
                        if ((change.position - down.position).getDistance() > allowed) break
                        if (!change.pressed) return@withTimeoutOrNull true
                        // Um tremor não desloca a página nem estraga a contagem.
                        change.consume()
                    }
                    false
                }
                holds(false)
                if (lifted == true) releasedEarly()
                if (lifted == null) held()
            }
        }
        .semantics(mergeDescendants = true) {
            onClick {
                releasedEarly()
                true
            }
            onLongClick(copyLabel) {
                held()
                true
            }
        }
    val colors = MaterialTheme.colorScheme
    Bubble(
        modifier = touch,
        color = if (holding) colors.primaryContainer else colors.surfaceContainerHigh,
        border = BorderStroke(PressBorder, colors.primary),
    ) {
        // Só desenho: o texto do passo já diz o que fazer. Com o dedo dela em cima, sai.
        if (!holding) FingerGesture(Modifier.matchParentSize())
    }
}

/**
 * Uma mão que sobe até tocar na mensagem com o indicador, com um anel a encher à volta da ponta,
 * em ciclo. Com as animações desligadas no telemóvel fica parada, já a tocar e com o anel cheio.
 */
@Composable
private fun FingerGesture(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val still = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
    val time = if (still) {
        null
    } else {
        rememberInfiniteTransition(label = "gesture").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(GESTURE_MILLIS, easing = LinearEasing)),
            label = "gesture",
        )
    }
    val ring = MaterialTheme.colorScheme.primary
    BoxWithConstraints(modifier = modifier) {
        val tipX = maxWidth * TIP_ACROSS
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = time?.value ?: 1f
            val filled = ((t - GESTURE_DOWN) / (1f - GESTURE_DOWN)).coerceIn(0f, 1f)
            val radius = RingRadius.toPx()
            drawArc(
                color = ring,
                startAngle = -90f,
                sweepAngle = 360f * filled,
                useCenter = false,
                topLeft = Offset(tipX.toPx() - radius, TipDown.toPx() - radius),
                size = Size(2 * radius, 2 * radius),
                style = Stroke(width = PressBorder.toPx() * 2),
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_finger),
            contentDescription = null,
            modifier = Modifier
                .offset(x = tipX - FingerSize * TIP_X, y = TipDown - FingerSize * TIP_Y)
                .size(FingerSize)
                .graphicsLayer {
                    val t = time?.value ?: 1f
                    val arrived = (t / GESTURE_DOWN).coerceIn(0f, 1f)
                    // Inclinada à volta da ponta, para a mão ficar em baixo e à direita.
                    transformOrigin = TransformOrigin(TIP_X, TIP_Y)
                    rotationZ = FINGER_TILT
                    translationY = (1f - arrived) * FingerTravel.toPx()
                },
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
