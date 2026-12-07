package com.theguard.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

private const val APPEAR_MILLIS = 260
private val RiseDistance = 12.dp

// Quase invisível, mas não zero: o que está totalmente transparente não conta para o TalkBack,
// que podia não anunciar o resultado ou o passo novo.
private const val START_PROGRESS = 0.01f

/**
 * Uma coluna que aparece suavemente (ganha cor e sobe um pouco) quando [key] muda: um ecrã novo,
 * um resultado novo ou um passo novo do guia. Há uma só cópia do conteúdo, por isso o TalkBack
 * não lê nada duas vezes.
 *
 * Não anima ao abrir a app nem ao rodar o telemóvel. Com as animações desligadas nas definições
 * do telemóvel, o Compose salta logo para o fim.
 */
@Composable
fun Appear(
    key: Any?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    var shown by remember { mutableStateOf(key) }
    // Só anima quando a chave é diferente da última mostrada.
    val progress = remember(key) { Animatable(if (key == shown) 1f else START_PROGRESS) }
    LaunchedEffect(progress) {
        shown = key
        progress.animateTo(1f, tween(APPEAR_MILLIS))
    }
    Column(
        modifier = modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * RiseDistance.toPx()
        },
        verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        content = content,
    )
}
