package com.theguard.ui.arena

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.theguard.core.detect.Arena
import com.theguard.ui.common.limitInput
import java.io.IOException

/**
 * Guarda o estado do ecrã da arena. O texto fica só em memória: não é gravado nem registado.
 *
 * @param loadArena lê o modelo e monta as duas abordagens. Só é chamada quando a pessoa
 * compara pela primeira vez, e outra vez se falhou.
 */
class ArenaViewModel(private val loadArena: () -> Arena) : ViewModel() {

    var state: ArenaUiState by mutableStateOf(ArenaUiState())
        private set

    private var arena: Arena? = null

    /** O texto mudou: o resultado e o problema anteriores deixam de valer. */
    fun onMessageChange(text: String) {
        state = ArenaUiState(message = limitInput(text))
    }

    fun compare() {
        val ready = arena ?: load()
        state = if (ready == null) {
            state.copy(result = null, problem = ArenaProblem.MODEL_UNAVAILABLE)
        } else {
            state.copy(result = ready.compare(state.message), problem = null)
        }
    }

    /** Cola o texto copiado e compara logo. Sem texto, mantém o que estava no ecrã. */
    fun paste(text: String?) {
        if (text.isNullOrBlank()) {
            state = state.copy(problem = ArenaProblem.CLIPBOARD_EMPTY)
        } else {
            onMessageChange(text)
            compare()
        }
    }

    fun clear() {
        state = ArenaUiState()
    }

    private fun load(): Arena? =
        try {
            loadArena().also { arena = it }
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }

    companion object {
        fun factory(loadArena: () -> Arena): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ArenaViewModel(loadArena) as T
            }
    }
}
