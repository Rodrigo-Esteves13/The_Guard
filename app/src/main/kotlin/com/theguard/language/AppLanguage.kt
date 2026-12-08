package com.theguard.language

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

private const val FILE_NAME = "language"
private const val KEY_TAG = "tag"

/** As línguas da interface. A deteção é sempre só para português. */
enum class AppLanguage(val tag: String) {
    PORTUGUESE("pt-PT"),
    ENGLISH("en");

    companion object {
        /** A língua que se está a ver, a partir da etiqueta dos textos ("pt-PT", "en-GB"). */
        fun ofTag(tag: String): AppLanguage = if (tag.startsWith(ENGLISH.tag)) ENGLISH else PORTUGUESE
    }
}

/**
 * A língua escolhida na app. Até se escolher, a app segue a língua do telemóvel.
 *
 * Do Android 13 em diante é o próprio Android que a guarda (e também se muda nas definições do
 * telemóvel). Antes disso a app guarda-a e aplica-a ao abrir cada janela.
 */
object LanguageSetting {

    /** Muda a língua. A janela é recriada já na língua nova. */
    fun choose(activity: Activity, language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(language.tag)
        } else {
            preferences(activity).edit().putString(KEY_TAG, language.tag).apply()
            activity.recreate()
        }
    }

    /** O contexto com a língua escolhida, para usar em `attachBaseContext`. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val tag = preferences(base).getString(KEY_TAG, null) ?: return base
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(configuration)
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}
