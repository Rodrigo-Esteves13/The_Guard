package com.theguard.ui.common

import android.content.ClipboardManager
import android.content.Context
import android.text.Html
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.core.text.TextPreparer

private const val MESSAGE_MIN_LINES = 4
private const val MESSAGE_MAX_LINES = 10

// O HTML tem etiquetas, por isso cabe mais do que no texto simples. Limita o trabalho de o
// converter, que se faz antes do corte da mensagem.
private const val MAX_HTML_CHARS = 4 * TextPreparer.MAX_RAW_CHARS

/** O campo onde se escreve ou cola a mensagem. Usado nos ecrãs que analisam mensagens. */
@Composable
fun MessageField(
    message: String,
    onMessageChange: (String) -> Unit,
    @StringRes label: Int,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = message,
        onValueChange = onMessageChange,
        label = { Text(stringResource(label)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        minLines = MESSAGE_MIN_LINES,
        maxLines = MESSAGE_MAX_LINES,
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * "Colar", o botão de analisar e "Limpar". Fica a cheio o passo que falta: colar com o campo
 * vazio, analisar quando já há texto.
 *
 * @param showSubmit falso quando o botão de analisar está preso acima do teclado: assim não
 * aparece duas vezes.
 * @param showPaste falso quando o ecrã já tem "Colar" noutro sítio (em "Isto é burla?" fica por
 * cima do campo). A arena mantém-no aqui.
 */
@Composable
fun MessageActions(
    hasText: Boolean,
    showClear: Boolean,
    @StringRes pasteLabel: Int,
    @StringRes submitLabel: Int,
    @StringRes clearLabel: Int,
    onPaste: () -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    showSubmit: Boolean = true,
    showPaste: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        if (showPaste) {
            BigButton(pasteLabel, onClick = onPaste, icon = R.drawable.ic_paste, primary = !hasText)
        }
        if (showSubmit) {
            SubmitButton(submitLabel, hasText, onSubmit)
        }
        if (showClear) {
            QuietButton(clearLabel, onClear)
        }
    }
}

/** O botão de analisar: a cheio quando já há texto. Também é o que fica preso acima do teclado. */
@Composable
fun SubmitButton(@StringRes label: Int, hasText: Boolean, onSubmit: () -> Unit) {
    BigButton(label, onClick = onSubmit, icon = R.drawable.ic_search, primary = hasText)
}

/** Botão só com texto, para o que se faz menos vezes. */
@Composable
fun QuietButton(@StringRes label: Int, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight),
    ) {
        Text(text = stringResource(label), style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Texto copiado, ou nulo se não houver texto. Algumas apps copiam só HTML: nesse caso fica o
 * texto sem a formatação. Nunca abre ligações nem ficheiros da área de transferência.
 */
fun readClipboardText(context: Context): String? {
    val clip = context.getSystemService(ClipboardManager::class.java)?.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    val item = clip.getItemAt(0)
    val text = item.text
        ?: item.htmlText?.take(MAX_HTML_CHARS)?.let { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY) }
    return text?.toString()
}
