package com.theguard.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// Uma zona sem altura não existe para o TalkBack, e o que lá aparecesse não era anunciado.
private val MinAnnouncedHeight = 1.dp

// Mais do que o TalkBack espera para juntar as mudanças de um ecrã (550 ms).
private const val PANE_DELAY_MS = 1_000L

/**
 * Zona cujo conteúdo o TalkBack lê quando muda. Tem de estar no ecrã mesmo quando está vazia:
 * o que aparece junto com a própria zona pode não ser anunciado.
 */
fun Modifier.announced(): Modifier = this
    .fillMaxWidth()
    .heightIn(min = MinAnnouncedHeight)
    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }

/**
 * O TalkBack diz [text] quando isto aparece, como o nome de um painel novo. É para o que nasce já
 * com o texto (um resultado, um passo): uma zona [announced] que aparece junto com ele não é lida.
 * Quem usa põe-no dentro de um `key`, para voltar a ser dito mesmo com o texto igual, e não junta
 * uma zona anunciada ao mesmo texto, para não o dizer duas vezes.
 *
 * O nome só é posto um pouco depois: quando vem junto com o do ecrã, o TalkBack diz o do ecrã por
 * último e tapa este.
 */
fun Modifier.spokenPane(text: String): Modifier = composed {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(PANE_DELAY_MS)
        ready = true
    }
    if (ready) semantics { paneTitle = text } else this
}
