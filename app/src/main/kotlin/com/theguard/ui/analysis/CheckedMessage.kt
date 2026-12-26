package com.theguard.ui.analysis

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.theguard.R

/** Quantos caracteres do início da mensagem se mostram por cima do resultado. */
internal const val CHECKED_PREVIEW_CHARS = 80

private const val CHECKED_PREVIEW_LINES = 3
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
 * "Mensagem verificada: ..." por cima do resultado, porque pode estar copiado um texto antigo.
 * É texto simples: nunca clicável, não é lido em voz alta nem guardado.
 */
@Composable
internal fun CheckedMessage(message: String) {
    Text(
        text = stringResource(R.string.result_checked, checkedPreview(message)),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = CHECKED_PREVIEW_LINES,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * Com a letra grande, [CheckedMessage] fica por baixo do cartão e não se nota que o texto copiado era
 * antigo: esta linha, por cima do veredito, mostra só o início. É para os olhos: o TalkBack não a
 * lê, para não dizer a mensagem antes do veredito nem duas vezes.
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
