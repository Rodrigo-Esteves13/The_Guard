package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.theguard.R

private val ScreenPadding = 24.dp

/** Espaço entre os elementos de um ecrã. */
val ItemSpacing = 16.dp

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(systemBarsPadding)
                // Evita que o espaço da barra de baixo conte outra vez no espaço do teclado.
                .consumeWindowInsets(systemBarsPadding)
                .imePadding()
                .verticalScroll(scrollState)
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

/** Título do ecrã e uma frase de explicação. */
@Composable
fun ScreenHeader(@StringRes title: Int, @StringRes intro: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = stringResource(intro), style = MaterialTheme.typography.titleLarge)
    }
}

/** Para quem não usa o botão ou o gesto de voltar do telemóvel. */
@Composable
private fun BackHomeButton(onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = Modifier.heightIn(min = ButtonMinHeight)) {
        Text(text = stringResource(R.string.back_home), style = MaterialTheme.typography.titleMedium)
    }
}
