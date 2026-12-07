package com.theguard.ui.analysis

import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.UnreadableReason

// Que textos correspondem a cada resultado. O ecrã e a leitura em voz alta usam os mesmos;
// a ordem está escrita duas vezes (nos cartões e em spokenLines): mudar nos dois sítios.

/** Uma linha do resultado: um texto da app, ou um texto já escrito que veio da análise. */
internal sealed interface Line {
    /** @property args o que preenche os espaços do texto, como a palavra do Naive Bayes. */
    data class Resource(@StringRes val id: Int, val args: List<String> = emptyList()) : Line

    data class Plain(val text: String) : Line
}

private const val SENTENCE_ENDS = ".!?:"

@StringRes
internal fun noteText(note: InputNote): Int = when (note) {
    InputNote.TRUNCATED -> R.string.note_truncated
    InputNote.MAYBE_NOT_PORTUGUESE -> R.string.note_maybe_not_portuguese
}

@StringRes
internal fun unreadableTitle(reason: UnreadableReason): Int = when (reason) {
    UnreadableReason.EMPTY -> R.string.unreadable_empty_title
    UnreadableReason.NO_WORDS -> R.string.unreadable_no_words_title
    UnreadableReason.TOO_LONG -> R.string.unreadable_too_long_title
}

@StringRes
internal fun unreadableHelp(reason: UnreadableReason): Int = when (reason) {
    UnreadableReason.EMPTY -> R.string.unreadable_empty_help
    UnreadableReason.NO_WORDS -> R.string.unreadable_no_words_help
    UnreadableReason.TOO_LONG -> R.string.unreadable_too_long_help
}

/**
 * O que se lê em voz alta: o mesmo que está no cartão do resultado, pela mesma ordem. A
 * mensagem recebida nunca é lida.
 */
internal fun spokenLines(result: Analysis): List<Line> = buildList {
    fun text(@StringRes id: Int) = add(Line.Resource(id))
    when (result) {
        is Analysis.Alert -> {
            text(R.string.result_alert_title)
            text(R.string.result_alert_advice)
            text(R.string.result_reasons_title)
            result.signals.forEach { add(signalLine(it)) }
            result.notes.forEach { text(noteText(it)) }
        }
        is Analysis.NoAlert -> {
            text(R.string.result_no_alert_title)
            text(R.string.result_no_alert_explanation)
            if (result.weakSignals.isNotEmpty()) {
                text(R.string.result_weak_signals_title)
                result.weakSignals.forEach { add(signalLine(it)) }
            }
            result.notes.forEach { text(noteText(it)) }
        }
        is Analysis.Unreadable -> {
            text(unreadableTitle(result.reason))
            text(unreadableHelp(result.reason))
        }
    }
}

/** Junta as linhas num só texto, cada uma terminada com pontuação para a voz fazer pausa. */
internal fun joinForSpeech(lines: List<String>): String =
    lines.map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" ") { if (it.last() in SENTENCE_ENDS) it else "$it." }
