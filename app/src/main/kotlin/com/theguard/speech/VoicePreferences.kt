package com.theguard.speech

import android.content.Context

private const val FILE_NAME = "voice"
private const val KEY_SLOW = "slow"

/** A velocidade que a pessoa escolheu para a voz. */
interface VoicePreferences {
    fun isSlow(): Boolean

    fun saveSlow(slow: Boolean)
}

/** Lembra a escolha só enquanto a app está aberta. É o que os testes usam. */
class MemoryVoicePreferences : VoicePreferences {
    private var slow = false

    override fun isSlow(): Boolean = slow

    override fun saveSlow(slow: Boolean) {
        this.slow = slow
    }
}

/** Guarda a escolha nas preferências da app. */
class StoredVoicePreferences(context: Context) : VoicePreferences {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun isSlow(): Boolean = preferences.getBoolean(KEY_SLOW, false)

    override fun saveSlow(slow: Boolean) {
        preferences.edit().putBoolean(KEY_SLOW, slow).apply()
    }
}
