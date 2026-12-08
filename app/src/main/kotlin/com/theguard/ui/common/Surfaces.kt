package com.theguard.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Peças visuais que vários ecrãs usam.

/** Espaço por dentro dos cartões. */
val CardInnerPadding = 20.dp

private const val ICON_IN_BADGE = 0.56f
private const val PRESSED_SCALE = 0.96f

/** Um desenho dentro de um quadrado de cantos redondos. Só decorativo: o texto ao lado diz tudo. */
@Composable
fun IconBadge(
    @DrawableRes icon: Int,
    size: Dp,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(container, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(size * ICON_IN_BADGE),
        )
    }
}

/** Cartão neutro que agrupa o texto de um guia, para se separar dos botões. */
@Composable
fun ContentCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            content = content,
        )
    }
}

/**
 * O botão encolhe um pouco enquanto está carregado: vê-se que o toque foi sentido. [source] vai
 * para o botão e [modifier] para o seu desenho.
 */
class PressFeedback(val source: MutableInteractionSource, val modifier: Modifier)

@Composable
fun rememberPressFeedback(): PressFeedback {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    // Com as animações desligadas no telemóvel, o Compose muda logo de tamanho.
    val scale by animateFloatAsState(if (pressed) PRESSED_SCALE else 1f, label = "press")
    return PressFeedback(
        source = source,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    )
}
