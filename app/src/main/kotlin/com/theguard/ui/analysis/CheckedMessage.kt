package com.theguard.ui.analysis

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextOverflow

/** Quantos caracteres do início da mensagem se mostram por cima do resultado. */
internal const val CHECKED_PREVIEW_CHARS = 80

internal const val CHECKED_LINE_TAG = "checked-line"
private const val CUT_MARK = "..."
private val Spaces = Regex("\\s+")

// Invisíveis e de direção, que trocam a ordem do que se lê. O U+200D fica: junta os emojis.
private val Invisible = Regex("[\\u200B\\u200E\\u200F\\u202A-\\u202E\\u2060-\\u2069\\uFEFF]")

/** O início da mensagem numa só linha de texto: sem mudanças de linha e, se for comprida, cortada. */
internal fun checkedPreview(message: String): String {
    val oneLine = message.replace(Invisible, "").trim().replace(Spaces, " ")
    if (oneLine.length <= CHECKED_PREVIEW_CHARS) return oneLine
    var end = CHECKED_PREVIEW_CHARS
    // Não partir um emoji ao meio (são dois caracteres seguidos).
    if (oneLine[end - 1].isHighSurrogate()) end--
    return oneLine.substring(0, end).trimEnd() + CUT_MARK
}

/**
 * O início da mensagem verificada numa linha, por cima do veredito: pode estar copiado um texto
 * antigo. É texto simples, nunca clicável nem guardado. É para os olhos: o TalkBack não a lê, para
 * não dizer a mensagem antes do veredito; inteira, está em "Saber mais".
 */
@Composable
internal fun CheckedLine(message: String) {
    Text(
        text = checkedPreview(message),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.clearAndSetSemantics { testTag = CHECKED_LINE_TAG },
    )
}
