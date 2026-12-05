package com.theguard.guide

import android.content.Context

private const val FILE_NAME = "scam_guide"
private const val KEY_STEP = "step"

/** Onde fica o passo em que vai o guia "Já caí numa burla". Só guarda o nome do passo. */
interface ProgressStore {
    /** Nome do passo guardado, ou nulo se não houver. */
    fun load(): String?

    /** Guarda o passo. Com nulo, apaga. */
    fun save(step: String?)
}

/**
 * Guarda o passo nas preferências da app. Ficam no telemóvel, e as cópias de segurança estão
 * desligadas no manifesto.
 */
class PreferencesProgressStore(context: Context) : ProgressStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY_STEP, null)

    override fun save(step: String?) {
        // Com nulo, putString apaga a chave.
        preferences.edit().putString(KEY_STEP, step).apply()
    }
}
