package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.theguard.R

private val ScreenPadding = 20.dp

// Num tablet ou com o telemóvel deitado, linhas muito compridas custam a ler.
private val ContentMaxWidth = 600.dp
private val HeaderBadgeSize = 56.dp
private val HeaderSpacing = 8.dp
private val PinnedPadding = 8.dp
private val BackButtonBorder = 2.dp

/**
 * O que faz o botão "Voltar" (recuar um ecrã). Nulo quando não há ecrã a que recuar além do
 * início: então só aparece "Voltar ao início". É a app que o define, num só sítio, para os ecrãs
 * não precisarem de saber por onde se chegou até eles.
 */
val LocalStepBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Espaço entre os elementos de um ecrã. */
val ItemSpacing = 16.dp

// A partir desta escala de letra do telemóvel, o espaço é todo para o texto.
private const val LARGE_FONT_SCALE = 1.5f

/** Falso com a letra muito grande: os desenhos decorativos tiravam largura ao texto. */
@Composable
fun hasRoomForDecoration(): Boolean = LocalDensity.current.fontScale < LARGE_FONT_SCALE

/** Verdadeiro enquanto o teclado do telemóvel está aberto. */
@Composable
fun isKeyboardOpen(): Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0

/**
 * Base de todos os ecrãs: margens, deslocamento, espaço para o teclado e, quando há [onBack],
 * o botão para voltar ao início.
 *
 * @param backAtBottom põe o "Voltar ao início" no fim do ecrã em vez de no topo: por exemplo com
 * uma resposta, que tem de ser a primeira coisa a ver.
 * @param pinned o que fica preso por baixo do ecrã, fora do deslocamento, logo acima do teclado.
 * Com a letra grande e o teclado aberto, um botão no meio do ecrã deixava de se ver.
 * @param header o que fica preso no topo, fora do deslocamento.
 */
@Composable
fun GuardScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    scrollState: ScrollState = rememberScrollState(),
    backAtBottom: Boolean = false,
    pinned: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { systemBarsPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(systemBarsPadding)
                // Evita que o espaço da barra de baixo conte outra vez no espaço do teclado.
                .consumeWindowInsets(systemBarsPadding)
                .imePadding(),
        ) {
            header?.invoke()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = ContentMaxWidth)
                        .fillMaxWidth()
                        .padding(ScreenPadding),
                    verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                ) {
                    if (onBack != null && !backAtBottom) {
                        BackButtons(onBack)
                    }
                    content()
                    if (onBack != null && backAtBottom) {
                        BackButtons(onBack)
                    }
                }
            }
            if (pinned != null) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = ContentMaxWidth)
                            .fillMaxWidth()
                            .padding(horizontal = ScreenPadding, vertical = PinnedPadding),
                    ) {
                        pinned()
                    }
                }
            }
        }
    }
}

/**
 * Título do ecrã e, quando ajuda, uma frase de explicação em tom mais leve.
 *
 * @param icon desenho do percurso, ao lado do título, para se reconhecer o ecrã.
 */
@Composable
fun ScreenHeader(
    @StringRes title: Int,
    @StringRes intro: Int? = null,
    @DrawableRes icon: Int? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(HeaderSpacing)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            if (icon != null && hasRoomForDecoration()) {
                IconBadge(
                    icon = icon,
                    size = HeaderBadgeSize,
                    container = MaterialTheme.colorScheme.primaryContainer,
                    content = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
        }
        if (intro != null) {
            Text(
                text = stringResource(intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Para quem não usa o botão ou o gesto de voltar do telemóvel. Tem contorno, como os outros
 * botões secundários, para não se confundir com um cartão.
 */
@Composable
private fun BackButtons(onHome: () -> Unit) {
    val stepBack = LocalStepBack.current
    if (stepBack != null) {
        BackButton(R.string.back_step, stepBack)
    }
    BackButton(R.string.back_home, onHome)
}

@Composable
private fun BackButton(@StringRes label: Int, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        shape = ButtonShape,
        border = BorderStroke(BackButtonBorder, MaterialTheme.colorScheme.outline),
        modifier = Modifier.heightIn(min = ButtonMinHeight),
    ) {
        ButtonContent(label, R.drawable.ic_back)
    }
}
