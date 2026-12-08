package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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

/** Espaço entre os elementos de um ecrã. */
val ItemSpacing = 16.dp

// A partir desta escala de letra do telemóvel, o espaço é todo para o texto.
private const val LARGE_FONT_SCALE = 1.5f

/** Falso com a letra muito grande: os desenhos decorativos tiravam largura ao texto. */
@Composable
fun hasRoomForDecoration(): Boolean = LocalDensity.current.fontScale < LARGE_FONT_SCALE

/**
 * Base de todos os ecrãs: margens, deslocamento, espaço para o teclado e, quando há [onBack],
 * o botão para voltar ao início.
 */
@Composable
fun GuardScreen(
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { systemBarsPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(systemBarsPadding)
                // Evita que o espaço da barra de baixo conte outra vez no espaço do teclado.
                .consumeWindowInsets(systemBarsPadding)
                .imePadding()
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
                if (onBack != null) {
                    BackHomeButton(onBack)
                }
                content()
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

/** Para quem não usa o botão ou o gesto de voltar do telemóvel. */
@Composable
private fun BackHomeButton(onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = Modifier.heightIn(min = ButtonMinHeight)) {
        ButtonContent(R.string.back_home, R.drawable.ic_back)
    }
}
