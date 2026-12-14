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

    /** O ecrã atual foi aberto a partir de uma resposta: voltar atrás regressa a ela. */
    var openedFromResult: Boolean by mutableStateOf(false)
        private set

    fun open(destination: Screen) {
        screen = destination
        openedFromResult = false
    }

    /** Abre um ecrã a partir da resposta de "Isto é burla?", por exemplo "É mesmo da família?". */
    fun openFromResult(destination: Screen) {
        screen = destination
        openedFromResult = true
    }

    /** Passa a outro ecrã sem esquecer que se veio de uma resposta: voltar ainda regressa a ela. */
    fun openKeepingOrigin(destination: Screen) {
        screen = destination
    }

    /** Uma partilha vai sempre para a análise, esteja a pessoa onde estiver. */
    fun onShared(input: SharedInput) {
        if (input != SharedInput.None) {
            open(Screen.ANALYSIS)
        }
    }

    /** Repõe o ecrã depois de o Android ter fechado a app. A resposta já não existe. */
    fun restore(savedName: String?) {
        open(Screen.entries.firstOrNull { it.name == savedName } ?: Screen.HOME)
    }
}
