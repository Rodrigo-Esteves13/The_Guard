package com.theguard.ui.helper

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.theguard.family.HelperPromptStore
import com.theguard.family.PickedContact
import com.theguard.family.RelativeStore
import com.theguard.family.saveRelative
import com.theguard.family.shouldAskHelper

/** O que correu mal no passo "Quem o ajuda?". */
enum class HelperProblem {
    /** O contacto escolhido não tem número. */
    NO_NUMBER,

    /** Não foi possível abrir a lista de contactos. */
    NO_CONTACTS,
}

/**
 * O passo "Quem o ajuda?" do primeiro arranque: escolher agora, ou deixar para mais tarde. Depois
 * de uma das duas respostas não volta a aparecer. O familiar escolhido guarda-se no mesmo sítio
 * que o das Definições.
 */
class HelperViewModel(
    private val relatives: RelativeStore,
    private val answers: HelperPromptStore,
) : ViewModel() {
    /** O passo está à vista, antes do início. */
    var asks: Boolean by mutableStateOf(shouldAskHelper(answers.isAnswered(), relatives.load()))
        private set

    /** O que correu mal, para mostrar junto aos botões, ou nulo. */
    var problem: HelperProblem? by mutableStateOf(null)
        private set

    /** O contacto escolhido na lista. Sem número, o passo fica e diz porquê. */
    fun chosen(contact: PickedContact?) {
        if (saveRelative(contact, relatives) == null) {
            answer()
        } else {
            problem = HelperProblem.NO_NUMBER
        }
    }

    /** A lista de contactos não abriu. O passo fica: "Mais tarde" continua a funcionar. */
    fun contactsUnavailable() {
        problem = HelperProblem.NO_CONTACTS
    }

    /** "Mais tarde": não volta a aparecer. Também quando a pessoa chega por uma mensagem partilhada. */
    fun later() = answer()

    private fun answer() {
        answers.markAnswered()
        problem = null
        asks = false
    }

    companion object {
        fun factory(relatives: RelativeStore, answers: HelperPromptStore): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HelperViewModel(relatives, answers) }
            }
    }
}
