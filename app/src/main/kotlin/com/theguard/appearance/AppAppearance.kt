package com.theguard.appearance

import android.app.Activity
import android.content.Context

private const val FILE_NAME = "appearance"
private const val KEY_DARK = "dark"

/** O aspeto da app. Não segue o modo do telemóvel: é claro até a pessoa escolher o escuro. */
enum class AppAppearance { LIGHT, DARK }

/** O aspeto escolhido nas Definições, guardado no telemóvel como a língua. */
object AppearanceSetting {

    fun read(context: Context): AppAppearance =
        if (preferences(context).getBoolean(KEY_DARK, false)) AppAppearance.DARK else AppAppearance.LIGHT

    /** Muda o aspeto. A janela é recriada já com ele. */
    fun choose(activity: Activity, appearance: AppAppearance) {
        preferences(activity).edit().putBoolean(KEY_DARK, appearance == AppAppearance.DARK).apply()
        activity.recreate()
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}
