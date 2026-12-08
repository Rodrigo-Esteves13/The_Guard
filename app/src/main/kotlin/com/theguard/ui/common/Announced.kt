package com.theguard.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

// Uma zona sem altura não existe para o TalkBack, e o que lá aparecesse não era anunciado.
private val MinAnnouncedHeight = 1.dp

/**
 * Zona cujo conteúdo o TalkBack lê quando muda. Tem de estar no ecrã mesmo quando está vazia:
 * o que aparece junto com a própria zona pode não ser anunciado.
 */
fun Modifier.announced(): Modifier = this
    .fillMaxWidth()
    .heightIn(min = MinAnnouncedHeight)
    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
