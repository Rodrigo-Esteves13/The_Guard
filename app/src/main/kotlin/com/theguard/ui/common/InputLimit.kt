package com.theguard.ui.common

import com.theguard.core.text.TextPreparer

/**
 * Um pouco acima do que o `core` aceita em bruto, para o corte feito aqui também dar o aviso de
 * mensagem cortada. São 2 a mais porque o corte pode tirar meio emoji.
 */
const val MAX_INPUT_CHARS = TextPreparer.MAX_RAW_CHARS + 2

/** Corta em [MAX_INPUT_CHARS] sem deixar metade de um emoji (que ocupa dois caracteres). */
fun limitInput(text: String): String {
    if (text.length <= MAX_INPUT_CHARS) return text
    val cut = text.take(MAX_INPUT_CHARS)
    return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
}
