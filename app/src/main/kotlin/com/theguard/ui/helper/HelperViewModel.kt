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
 * O passo "Quem o ajuda?": escolher agora, ou deixar para mais tarde. Aparece no início, ao voltar
 * de um resultado ou no fim do exemplo (ver `GuardApp`). Depois de uma das duas respostas não volta
 * a aparecer. O familiar escolhido guarda-se no mesmo sítio que o das Definições.
 */
class HelperViewModel(
    private val relatives: RelativeStore,
    private val answers: HelperPromptStore,
) : ViewModel() {
    private var answered: Boolean by mutableStateOf(answers.isAnswered())

    /**
     * Se o passo ainda faz falta. O familiar lê-se de cada vez: pode ter sido escolhido nas
     * Definições antes de o passo aparecer.
     */
    val asks: Boolean get() = !answered && shouldAskHelper(answered, relatives.load())

    /** O que correu mal, para mostrar junto aos botões, ou nulo. */
    var problem: HelperProblem? by mutableStateOf(null)
        private set

    /** O nome que acabou de ficar guardado, para o confirmar antes de sair do passo, ou nulo. */
    var savedName: String? by mutableStateOf(null)
        private set

    /** "Continuar", ou a app saiu do ecrã: a confirmação já não se mostra. */
    fun dismissSaved() {
        savedName = null
    }

    /** O contacto escolhido na lista. Sem número, o passo fica e diz porquê. */
    fun chosen(contact: PickedContact?) {
        if (saveRelative(contact, relatives) == null) {
            savedName = relatives.load()?.name
            answer()
        } else {
            problem = HelperProblem.NO_NUMBER
        }
    }

    /** A lista de contactos não abriu. O passo fica: "Mais tarde" continua a funcionar. */
    fun contactsUnavailable() {
        problem = HelperProblem.NO_CONTACTS
    }

    /** "Mais tarde": não volta a aparecer. */
    fun later() = answer()

    private fun answer() {
        answers.markAnswered()
        problem = null
        answered = true
    }

    companion object {
        fun factory(relatives: RelativeStore, answers: HelperPromptStore): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { HelperViewModel(relatives, answers) }
            }
    }
}
