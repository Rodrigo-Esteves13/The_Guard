package com.theguard.tutorial

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

private const val FILE_NAME = "tutorial"
private const val KEY_ANSWERED = "answered"

/** Se a pessoa já respondeu a "Vamos experimentar uma vez?". É só um sim ou não. */
interface TutorialStore {
    fun isAnswered(): Boolean

    fun markAnswered()
}

/** Guarda nas preferências da app, no mesmo estilo de "Quem o ajuda?". */
class PreferencesTutorialStore(context: Context) : TutorialStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun isAnswered(): Boolean = preferences.getBoolean(KEY_ANSWERED, false)

    override fun markAnswered() {
        preferences.edit().putBoolean(KEY_ANSWERED, true).apply()
    }
}

/**
 * Decide se se oferece o exemplo na primeira abertura. A oferta aparece uma só vez, e nunca a
 * quem chegou por uma partilha: essa pessoa tem uma mensagem à espera. Numa partilha nada se
 * guarda, por isso a oferta fica para a próxima abertura pelo ícone.
 */
class TutorialViewModel(private val store: TutorialStore) : ViewModel() {
    private var answered by mutableStateOf(store.isAnswered())
    private var shared by mutableStateOf(false)

    val asks: Boolean get() = !answered && !shared

    fun onShare() {
        shared = true
    }

    /** "Experimentar", "Agora não" ou voltar: qualquer resposta conta. */
    fun answer() {
        store.markAnswered()
        answered = true
    }

    companion object {
        fun factory(store: TutorialStore): ViewModelProvider.Factory =
            viewModelFactory { initializer { TutorialViewModel(store) } }
    }
}
