package com.theguard.ui.common

import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Verdadeiro com um leitor de ecrã como o TalkBack ligado, em que se passa de botão em botão.
 *
 * Com uma barra presa em baixo, o TalkBack ia do último botão à vista diretamente para a barra, e
 * passava por cima dos que ainda estavam por mostrar (no ensaio, "Já enviei dinheiro ou códigos").
 * Quem ouve o ecrã não ganha nada com a barra à vista: ganha em ter tudo, pela ordem certa.
 */
@Composable
fun isTalkBackOn(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var on by remember(manager) { mutableStateOf(manager.isTouchExplorationEnabled) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { on = it }
        manager.addTouchExplorationStateChangeListener(listener)
        onDispose { manager.removeTouchExplorationStateChangeListener(listener) }
    }
    return on
}
