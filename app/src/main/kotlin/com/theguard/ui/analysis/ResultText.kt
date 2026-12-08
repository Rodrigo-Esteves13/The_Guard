package com.theguard.ui.analysis

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.UnreadableReason

// Que textos correspondem a cada resultado. O ecrã e a leitura em voz alta usam os mesmos;
// a ordem está escrita duas vezes (nos cartões e em spokenLines): mudar nos dois sítios.

/** Uma linha do resultado: um texto da app, ou um texto já escrito que veio da análise. */
internal sealed interface Line {
    /**
     * @property args o que preenche os espaços do texto: a palavra do Naive Bayes ou os números
     * do passo do guia.
     */
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : Line

    /** Um texto com singular e plural, escolhido por [count]. */
    data class Plural(@PluralsRes val id: Int, val count: Int, val args: List<Any>) : Line

    data class Plain(val text: String) : Line
}

private const val SENTENCE_ENDS = ".!?:"

@StringRes
internal fun noteText(note: InputNote): Int = when (note) {
    InputNote.TRUNCATED -> R.string.note_truncated
    InputNote.MAYBE_NOT_PORTUGUESE -> R.string.note_maybe_not_portuguese
    InputNote.HAS_LINK -> R.string.result_link_warning
}

/**
 * Quando não há alerta mas há um link ou algum ponto a ter em atenção, o título não diz que não
 * há sinais: seria o contrário do que vem escrito por baixo.
 */
@StringRes
internal fun noAlertTitle(result: Analysis.NoAlert): Int =
    if (result.weakSignals.isEmpty() && InputNote.HAS_LINK !in result.notes) {
        R.string.result_no_alert_title
    } else {
        R.string.result_unsure_title
    }

/** Os avisos sobre a leitura. O do link não é um deles: tem um destaque próprio, mais acima. */
internal fun readingNotes(notes: Set<InputNote>): List<InputNote> =
    notes.filter { it != InputNote.HAS_LINK }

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

@StringRes
internal fun problemText(problem: InputProblem): Int = when (problem) {
    InputProblem.CLIPBOARD_EMPTY -> R.string.problem_clipboard_empty
    InputProblem.SHARE_WITHOUT_TEXT -> R.string.problem_share_without_text
}

/**
 * O que se lê em voz alta: o mesmo que está nos cartões, pela mesma ordem. A mensagem recebida
 * nunca é lida.
 *
 * @param problem o aviso que está por cima do resultado, por exemplo quando colar falhou.
 */
internal fun spokenLines(result: Analysis, problem: InputProblem? = null): List<Line> = buildList {
    fun text(@StringRes id: Int) = add(Line.Resource(id))
    fun linkWarning(notes: Set<InputNote>) {
        if (InputNote.HAS_LINK in notes) {
            text(R.string.result_link_warning)
            text(R.string.result_link_help)
        }
    }
    problem?.let { text(problemText(it)) }
    when (result) {
        is Analysis.Alert -> {
            text(R.string.result_alert_title)
            text(R.string.result_alert_now)
            linkWarning(result.notes)
            text(R.string.result_alert_advice)
            text(R.string.result_reasons_title)
            result.signals.forEach { add(signalLine(it)) }
            readingNotes(result.notes).forEach { text(noteText(it)) }
        }
        is Analysis.NoAlert -> {
            text(noAlertTitle(result))
            linkWarning(result.notes)
            text(R.string.result_no_alert_explanation)
            if (result.weakSignals.isNotEmpty()) {
                text(R.string.result_weak_signals_title)
                result.weakSignals.forEach { add(signalLine(it)) }
            }
            readingNotes(result.notes).forEach { text(noteText(it)) }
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
