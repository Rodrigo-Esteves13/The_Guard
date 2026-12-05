package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Altura mínima dos botões da app: um alvo grande é mais fácil de acertar. */
val ButtonMinHeight = 56.dp

/**
 * Botão secundário, a toda a largura. Preenchido em tom claro porque um botão só com contorno
 * vê-se mal.
 */
@Composable
fun BigTonalButton(@StringRes text: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight),
    ) {
        Text(text = stringResource(text), style = MaterialTheme.typography.titleMedium)
    }
}
