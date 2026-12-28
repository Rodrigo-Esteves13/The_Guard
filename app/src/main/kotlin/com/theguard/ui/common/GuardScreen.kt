package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
private val BarPadding = 8.dp
private val BarSpacing = 8.dp
private val BarLine = 2.dp

// Num ecrã compacto o conteúdo começa mais acima e com menos espaço entre as coisas.
private val CompactPadding = 8.dp
private val CompactSpacing = 8.dp

// Com o telemóvel deitado, dois botões um por cima do outro tapavam quase metade do ecrã.
private const val SHORT_SCREEN_DP = 480

/**
 * O que faz o botão "Voltar" (recuar um ecrã), no fim do conteúdo. Nulo quando não há ecrã a que
 * recuar além do início: então só há "Voltar ao início", preso em baixo. É a app que o define, num só sítio, para os ecrãs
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
 * Base de todos os ecrãs: margens, deslocamento, espaço para o teclado e a saída.
 *
 * A saída é sempre a mesma: com [onBack], "Voltar ao início" fica preso em baixo, à vista sem
 * deslocar, com o mesmo nome e no mesmo sítio em todos os ecrãs. Só o próprio início não o tem.
 * Com o TalkBack ligado, a barra de baixo vai no fim do ecrã: ver [isTalkBackOn].
 *
 * @param exitText o nome da saída, quando é outro: as perguntas que substituem o início têm lá a
 * resposta que as deixa para depois ("Agora não", "Mais tarde").
 * @param pinned o que fica preso por baixo do ecrã, fora do deslocamento, logo acima da saída.
 * Com a letra grande e o teclado aberto, um botão no meio do ecrã deixava de se ver.
 * @param header o que fica preso no topo, fora do deslocamento.
 * @param compact menos margem em cima e menos espaço entre os elementos, para o resultado, o início
 * e a pergunta "O que aconteceu?" caberem num só ecrã.
 * @param showsStepBack falso: sem o botão "Voltar" no fim, para o que está no ecrã caber sem deslocar.
 * O voltar do telemóvel continua a recuar um ecrã.
 */
@Composable
fun GuardScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    @StringRes exitText: Int = R.string.back_home,
    scrollState: ScrollState = rememberScrollState(),
    pinned: (@Composable () -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    compact: Boolean = false,
    showsStepBack: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    // Com o teclado aberto a saída esconde-se: o pouco espaço que sobra é para o que se escreve.
    val exit = onBack.takeUnless { isKeyboardOpen() }
    val barAtTheEnd = isTalkBackOn()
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
                        .padding(
                            horizontal = ScreenPadding,
                            vertical = if (compact) CompactPadding else ScreenPadding,
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (compact) CompactSpacing else ItemSpacing),
                ) {
                    content()
                    val stepBack = LocalStepBack.current
                    if (showsStepBack && onBack != null && stepBack != null) {
                        BigTonalButton(R.string.back_step, onClick = stepBack, icon = R.drawable.ic_back)
                    }
                    if (barAtTheEnd) {
                        pinned?.invoke()
                        onBack?.let { HomeButton(exitText, it) }
                    }
                }
            }
            if (!barAtTheEnd && (pinned != null || exit != null)) {
                BottomBar(pinned, exit, exitText)
            }
        }
    }
}

/**
 * O que fica preso em baixo: a ação do ecrã, se a houver, e por baixo dela a saída. Com o telemóvel
 * deitado ficam lado a lado.
 */
@Composable
private fun BottomBar(
    action: (@Composable () -> Unit)?,
    onHome: (() -> Unit)?,
    @StringRes exitText: Int,
) {
    HorizontalDivider(thickness = BarLine, color = MaterialTheme.colorScheme.outlineVariant)
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val bar = Modifier
            .widthIn(max = ContentMaxWidth)
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = BarPadding)
        val isShort = LocalConfiguration.current.screenHeightDp < SHORT_SCREEN_DP
        if (isShort && action != null && onHome != null) {
            Row(
                modifier = bar,
                horizontalArrangement = Arrangement.spacedBy(BarSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) { action() }
                Box(modifier = Modifier.weight(1f)) { HomeButton(exitText, onHome) }
            }
        } else {
            Column(modifier = bar, verticalArrangement = Arrangement.spacedBy(BarSpacing)) {
                action?.invoke()
                onHome?.let { HomeButton(exitText, it) }
            }
        }
    }
}

/**
 * "Voltar ao início": claro e com contorno, para não competir com a ação do ecrã. Com a letra
 * muito grande sai o desenho, para o nome caber numa linha.
 */
@Composable
private fun HomeButton(@StringRes text: Int, onHome: () -> Unit) {
    BigButton(
        text = text,
        onClick = onHome,
        icon = R.drawable.ic_back.takeIf { hasRoomForDecoration() },
        primary = false,
        plain = true,
    )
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
