package com.theguard.family

import android.content.Context

private const val FILE_NAME = "helper_prompt"
private const val KEY_ANSWERED = "answered"

/**
 * Onde fica a indicação de que o passo "Quem o ajuda?" já foi respondido, com "Escolher agora" ou
 * com "Mais tarde". É só um sim ou não: não guarda nomes nem números (esses ficam em
 * [RelativeStore]).
 */
interface HelperPromptStore {
    fun isAnswered(): Boolean

    fun markAnswered()
}

/** Guarda nas preferências da app, no mesmo estilo do progresso do guia. Fica só no telemóvel. */
class PreferencesHelperPromptStore(context: Context) : HelperPromptStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun isAnswered(): Boolean = preferences.getBoolean(KEY_ANSWERED, false)

    override fun markAnswered() {
        preferences.edit().putBoolean(KEY_ANSWERED, true).apply()
    }
}

/**
 * Se o passo "Quem o ajuda?" aparece antes do início. Só na primeira vez e só a quem ainda não tem
 * familiar guardado: depois de "Mais tarde" não volta a aparecer, e nas Definições fica sempre.
 */
fun shouldAskHelper(answered: Boolean, saved: SavedRelative?): Boolean = !answered && saved == null
