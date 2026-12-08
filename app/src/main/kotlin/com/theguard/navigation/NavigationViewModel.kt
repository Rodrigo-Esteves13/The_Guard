package com.theguard.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.theguard.share.SharedInput

/** Os ecrãs da app. */
enum class Screen {
    HOME,
    ANALYSIS,
    FAMILY_CHECK,
    SCAM_GUIDE,
    ARENA,
    SETTINGS,
}

/**
 * Que ecrã se está a ver. A app tem poucos ecrãs e nenhum leva dados de um para o outro, por
 * isso chega um valor, sem biblioteca de navegação.
 */
class NavigationViewModel : ViewModel() {
    var screen: Screen by mutableStateOf(Screen.HOME)
        private set

    fun open(destination: Screen) {
        screen = destination
    }

    /** Uma partilha vai sempre para a análise, esteja a pessoa onde estiver. */
    fun onShared(input: SharedInput) {
        if (input != SharedInput.None) {
            screen = Screen.ANALYSIS
        }
    }

    /** Repõe o ecrã depois de o Android ter fechado a app. */
    fun restore(savedName: String?) {
        screen = Screen.entries.firstOrNull { it.name == savedName } ?: Screen.HOME
    }
}
