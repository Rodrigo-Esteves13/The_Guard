package com.theguard.appearance

import android.content.Context

private const val FILE_NAME = "appearance"
private const val KEY_TEXT_SIZE = "text_size"

/** A letra nunca passa o dobro da normal: é o máximo com que os ecrãs foram ensaiados. */
internal const val MAX_FONT_SCALE = 2.0f

/**
 * O tamanho da letra escolhido na app. [factor] multiplica a definição do telemóvel.
 *
 * O Android não aumenta todas as letras por igual (escala não linear, que o Compose também usa):
 * as pequenas crescem quase o que diz o fator, as que já são grandes crescem pouco, para os
 * títulos não encherem o ecrã. Por isso os fatores são altos: com 1,5 o texto normal (20 sp)
 * fica com cerca de 26 e com 2,0 com cerca de 34. Com 1,25 quase não se notava.
 */
enum class TextSize(val factor: Float) {
    NORMAL(1.0f),
    LARGER(1.5f),
    LARGEST(2.0f),
}

/**
 * A escala de letra com que a app desenha: a do telemóvel vezes a escolhida, sem passar de
 * [MAX_FONT_SCALE]. Um telemóvel que já esteja acima disso fica como está.
 */
internal fun fontScaleFor(phone: Float, size: TextSize): Float =
    maxOf(phone, minOf(phone * size.factor, MAX_FONT_SCALE))

/** O tamanho da letra, guardado no telemóvel como o aspeto. */
object TextSizeSetting {

    fun read(context: Context): TextSize {
        val saved = preferences(context).getString(KEY_TEXT_SIZE, null)
        return TextSize.entries.firstOrNull { it.name == saved } ?: TextSize.NORMAL
    }

    fun save(context: Context, size: TextSize) {
        preferences(context).edit().putString(KEY_TEXT_SIZE, size.name).apply()
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}
