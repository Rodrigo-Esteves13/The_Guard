package com.theguard.share

import android.content.Intent

private const val PLAIN_TEXT_TYPE = "text/plain"

/** O que chegou à app através de "Partilhar". */
sealed interface SharedInput {
    /** A app não foi aberta por uma partilha. */
    data object None : SharedInput

    /** Partilharam texto, tal como veio. */
    data class Text(val value: String) : SharedInput

    /** Partilharam uma coisa sem texto que se possa analisar. */
    data object Unsupported : SharedInput
}

/**
 * Decide o que fazer com os dados do intent. Os dados vêm de outra app, por isso confirma-se
 * a ação, o tipo e o conteúdo. Recebe valores soltos, e não o intent, para se testar sem
 * telemóvel.
 */
fun readSharedInput(action: String?, mimeType: String?, text: CharSequence?): SharedInput = when {
    action != Intent.ACTION_SEND -> SharedInput.None
    mimeType != PLAIN_TEXT_TYPE || text.isNullOrBlank() -> SharedInput.Unsupported
    else -> SharedInput.Text(text.toString())
}
