package com.theguard.incidents

import android.content.Context

private const val FILE_NAME = "incidents"
private const val KEY_LOG = "log"

/** Onde fica o registo de avisos, como um só texto (ver [encodeIncidents]). */
interface IncidentStore {
    /** O texto guardado, ou nulo se não houver. */
    fun load(): String?

    /** Guarda o texto. Com nulo, apaga. */
    fun save(text: String?)
}

/**
 * Guarda o registo nas preferências da app. Fica no telemóvel, sobrevive ao fecho da app e ao
 * reinício, e as cópias de segurança estão desligadas no manifesto.
 */
class PreferencesIncidentStore(context: Context) : IncidentStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY_LOG, null)

    override fun save(text: String?) {
        preferences.edit().putString(KEY_LOG, text).apply()
    }
}
