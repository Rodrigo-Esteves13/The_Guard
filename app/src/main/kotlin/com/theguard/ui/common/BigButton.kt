package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Altura mínima dos botões da app: um alvo grande é mais fácil de acertar. */
val ButtonMinHeight = 56.dp

private val ButtonIconSize = 24.dp
private val ButtonIconSpacing = 12.dp

/**
 * Botão secundário, a toda a largura. Preenchido em tom claro porque um botão só com contorno
 * vê-se mal.
 */
@Composable
fun BigTonalButton(
    @StringRes text: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight),
    ) {
        ButtonContent(text, icon)
    }
}

/** O ícone, só decorativo (o nome do botão diz tudo), e o nome de um botão. */
@Composable
fun ButtonContent(@StringRes text: Int, @DrawableRes icon: Int? = null) {
    if (icon != null) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(ButtonIconSize),
        )
        Spacer(Modifier.width(ButtonIconSpacing))
    }
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
    )
}
