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
 * Só uma partilha nova conta. Quando a atividade é recriada (rotação, processo morto) ou
 * aberta pelos ecrãs recentes, o Android volta a entregar a partilha antiga.
 *
 * @param recreated a atividade está a ser reposta, em vez de criada de novo.
 */
fun isNewShare(recreated: Boolean, intentFlags: Int): Boolean =
    !recreated && intentFlags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0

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
