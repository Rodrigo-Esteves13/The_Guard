package com.theguard.speech

import android.content.Context

private const val FILE_NAME = "voice"
private const val KEY_SLOW = "slow"
private const val KEY_AUTO = "auto_read"

/** O que a pessoa escolheu para a voz: a velocidade e se o resultado se lê sozinho. */
interface VoicePreferences {
    fun isSlow(): Boolean

    fun saveSlow(slow: Boolean)

    fun isAutoRead(): Boolean

    fun saveAutoRead(auto: Boolean)
}

/** Lembra a escolha só enquanto a app está aberta. É o que os testes usam. */
class MemoryVoicePreferences : VoicePreferences {
    private var slow = false

    override fun isSlow(): Boolean = slow

    override fun saveSlow(slow: Boolean) {
        this.slow = slow
    }

    private var auto = false

    override fun isAutoRead(): Boolean = auto

    override fun saveAutoRead(auto: Boolean) {
        this.auto = auto
    }
}

/** Guarda a escolha nas preferências da app. */
class StoredVoicePreferences(context: Context) : VoicePreferences {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun isSlow(): Boolean = preferences.getBoolean(KEY_SLOW, false)

    override fun saveSlow(slow: Boolean) {
        preferences.edit().putBoolean(KEY_SLOW, slow).apply()
    }

    override fun isAutoRead(): Boolean = preferences.getBoolean(KEY_AUTO, false)

    override fun saveAutoRead(auto: Boolean) {
        preferences.edit().putBoolean(KEY_AUTO, auto).apply()
    }
}
