package com.theguard.collect

import android.content.Context

private const val FILE_NAME = "collection"
private const val KEY_CONSENT = "consent"
private const val KEY_SAMPLES = "samples"
private const val KEY_USED = "used_database"
private const val KEY_ANSWERED_AT = "answered_at"
private const val KEY_CHECKED = "checked_message"
private const val FIELD = '\t'
private const val FIELDS = 4

/** O que fica no telemóvel sobre a recolha. */
interface CollectionStore {
    fun consent(): Consent?

    fun saveConsent(consent: Consent)

    fun samples(): List<SentSample>

    fun saveSamples(samples: List<SentSample>)

    /** Já se escreveu alguma coisa na base de dados: pode haver envios por acabar. */
    fun usedDatabase(): Boolean

    fun markDatabaseUsed()

    /** Quando a pessoa respondeu pela última vez a "era uma burla?", ou nulo. */
    fun answeredAtMillis(): Long?

    fun saveAnsweredAtMillis(millis: Long)

    /** Já se verificou pelo menos uma mensagem: só então se pergunta se se podem guardar. */
    fun checkedMessage(): Boolean

    fun markMessageChecked()
}

/** Guarda nas preferências da app. As cópias de segurança estão desligadas no manifesto. */
class PreferencesCollectionStore(context: Context) : CollectionStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun consent(): Consent? {
        val saved = preferences.getString(KEY_CONSENT, null)
        return Consent.entries.firstOrNull { it.name == saved }
    }

    override fun saveConsent(consent: Consent) {
        preferences.edit().putString(KEY_CONSENT, consent.name).apply()
    }

    override fun samples(): List<SentSample> =
        decodeSamples(preferences.getString(KEY_SAMPLES, null).orEmpty())

    override fun saveSamples(samples: List<SentSample>) {
        preferences.edit().putString(KEY_SAMPLES, encodeSamples(samples)).apply()
    }

    override fun usedDatabase(): Boolean = preferences.getBoolean(KEY_USED, false)

    override fun markDatabaseUsed() {
        preferences.edit().putBoolean(KEY_USED, true).apply()
    }

    override fun answeredAtMillis(): Long? =
        if (preferences.contains(KEY_ANSWERED_AT)) preferences.getLong(KEY_ANSWERED_AT, 0L) else null

    override fun saveAnsweredAtMillis(millis: Long) {
        preferences.edit().putLong(KEY_ANSWERED_AT, millis).apply()
    }

    override fun checkedMessage(): Boolean = preferences.getBoolean(KEY_CHECKED, false)

    override fun markMessageChecked() {
        preferences.edit().putBoolean(KEY_CHECKED, true).apply()
    }
}

/** Uma mensagem por linha, com os campos separados por tabulações. */
internal fun encodeSamples(samples: List<SentSample>): String =
    samples.joinToString("\n") { sample ->
        listOf(sample.id, sample.fingerprint, sample.sentAtMillis, sample.snippet.orEmpty())
            .joinToString(FIELD.toString())
    }

/** Uma linha estragada é ignorada: não pode impedir a app de abrir. */
internal fun decodeSamples(text: String): List<SentSample> =
    text.lineSequence().mapNotNull { line ->
        val fields = line.split(FIELD, limit = FIELDS)
        if (fields.size < FIELDS) return@mapNotNull null
        SentSample(
            id = fields[0].ifEmpty { return@mapNotNull null },
            fingerprint = fields[1].toIntOrNull() ?: return@mapNotNull null,
            sentAtMillis = fields[2].toLongOrNull() ?: return@mapNotNull null,
            snippet = fields[3].ifEmpty { null },
        )
    }.toList()
