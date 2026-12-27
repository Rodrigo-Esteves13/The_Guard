package com.theguard.ui.analysis

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.core.rules.RuleBook
import com.theguard.core.rules.Weight
import com.theguard.ui.guide.remoteAppsLine

// Que textos correspondem a cada resultado. O ecrã e a leitura em voz alta usam os mesmos;
// a ordem está escrita duas vezes (em AnalysisResult.kt e em spokenLines): mudar nos dois sítios.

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
 *
 * Uma mensagem que parece estar noutra língua, ou que foi cortada, não foi analisada (ou só em
 * parte): o título diz isso, e nunca "Sem sinais detetados". A língua vem primeiro porque, nesse
 * caso, nem o início foi avaliado a sério. O mesmo quando o Naive Bayes não conhece nenhuma
 * palavra da mensagem.
 */
@StringRes
internal fun noAlertTitle(result: Analysis.NoAlert): Int = when {
    InputNote.MAYBE_NOT_PORTUGUESE in result.notes -> R.string.result_not_portuguese_title
    InputNote.TRUNCATED in result.notes -> R.string.result_truncated_title
    // Só acontece com o Naive Bayes, quando não conhece nenhuma palavra: não avaliou.
    result.weakSignals.any { it.id == NaiveBayesDetector.noKnownWords.id } ->
        R.string.result_not_portuguese_title
    result.weakSignals.isEmpty() && InputNote.HAS_LINK !in result.notes ->
        R.string.result_no_alert_title
    else -> R.string.result_unsure_title
}

/** Os avisos sobre a leitura. O do link não é um deles: tem um destaque próprio, mais acima. */
internal fun readingNotes(notes: Set<InputNote>): List<InputNote> =
    notes.filter { it != InputNote.HAS_LINK }

/** O identificador da regra do link, o mesmo que em `RuleBook`. */
private const val LINK_RULE = "has-link"

/** O identificador da regra das aplicações de controlo à distância, o mesmo que em `RuleBook`. */
private const val REMOTE_RULE = "remote-access"

/**
 * Se o resultado fala de controlo à distância (AnyDesk e parecidos). Nesse caso o aviso das
 * aplicações instaladas aparece logo no resultado.
 */
internal fun mentionsRemoteAccess(result: Analysis?): Boolean = when (result) {
    is Analysis.Alert -> result.signals.any { it.id == REMOTE_RULE }
    is Analysis.NoAlert -> result.weakSignals.any { it.id == REMOTE_RULE }
    is Analysis.Unreadable, null -> false
}

/** O identificador da regra "Fala de dinheiro ou de pagamentos", o mesmo que em `RuleBook`. */
private const val MONEY_RULE = "money"

/** As regras de peso médio ou forte: um motivo destes explica melhor do que "fala de dinheiro". */
private val betterRules: Set<String> =
    RuleBook.rules.filter { it.weight != Weight.WEAK }.map { it.id }.toSet()

/**
 * Os motivos a mostrar. Só muda o que se mostra, não a deteção.
 *
 * - Quando a caixa do link está no ecrã, o motivo do link não se repete na lista: a pessoa lia a
 *   mesma coisa duas vezes.
 * - "Fala de dinheiro" sai quando há um motivo de uma regra média ou forte: quase todas as
 *   mensagens do banco falam de dinheiro, e esse motivo só tirava atenção ao que interessa. Com
 *   só motivos fracos fica, porque aí ajuda a perceber o aviso.
 */
internal fun shownSignals(signals: List<Signal>, notes: Set<InputNote>): List<Signal> {
    val hidesLink = InputNote.HAS_LINK in notes
    val hidesMoney = signals.any { it.id in betterRules }
    return signals.filter { signal ->
        when (signal.id) {
            LINK_RULE -> !hidesLink
            MONEY_RULE -> !hidesMoney
            else -> true
        }
    }
}

/**
 * Se, sem alerta, aparece logo a seguir ao título o aviso grande "Pode ser burla na mesma".
 * Só quando a mensagem foi mesmo avaliada: nos títulos "Não consegui avaliar" (outra língua ou
 * mensagem cortada) dizer "na mesma" dava a entender que a app a leu toda, e o aviso por baixo
 * do título já explica o que fazer.
 */
internal fun showsNoAlertNow(result: Analysis.NoAlert): Boolean =
    noAlertTitle(result) in setOf(R.string.result_no_alert_title, R.string.result_unsure_title)

/** O título do cartão do resultado, o mesmo que vai na partilha com um familiar. */
@StringRes
internal fun resultTitle(result: Analysis): Int = when (result) {
    is Analysis.Alert -> R.string.result_alert_title
    is Analysis.NoAlert -> noAlertTitle(result)
    is Analysis.Unreadable -> unreadableTitle(result.reason)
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

@StringRes
internal fun problemText(problem: InputProblem): Int = when (problem) {
    InputProblem.CLIPBOARD_EMPTY -> R.string.problem_clipboard_empty
    InputProblem.SHARE_WITHOUT_TEXT -> R.string.problem_share_without_text
}

/**
 * O que se lê em voz alta: o mesmo que está no ecrã, pela mesma ordem. A mensagem recebida nunca é
 * lida.
 *
 * @param problem o aviso que está por cima do resultado, por exemplo quando colar falhou.
 * @param remoteApps as aplicações de controlo à distância instaladas: o aviso delas é lido no
 * alerta que fala nisso, no sítio onde está no ecrã.
 * @param details "Saber mais" está aberto: lê também o que lá está.
 */
internal fun spokenLines(
    result: Analysis,
    problem: InputProblem? = null,
    remoteApps: List<String> = emptyList(),
    details: Boolean = false,
): List<Line> = buildList {
    fun text(@StringRes id: Int) = add(Line.Resource(id))
    fun remoteWarning() {
        if (remoteApps.isNotEmpty() && mentionsRemoteAccess(result)) {
            text(R.string.remote_warning_title)
            add(remoteAppsLine(remoteApps))
        }
    }
    problem?.let { text(problemText(it)) }
    when (result) {
        is Analysis.Alert -> {
            text(R.string.result_alert_title)
            text(alertOrders(result))
            remoteWarning()
            if (details) alertDetails(result)
        }
        is Analysis.NoAlert -> {
            val judged = showsNoAlertNow(result)
            text(noAlertTitle(result))
            if (judged) text(R.string.result_no_alert_now)
            // Logo a seguir ao título: explica porque é que não se conseguiu avaliar.
            readingNotes(result.notes).forEach { text(noteText(it)) }
            if (InputNote.HAS_LINK in result.notes) text(R.string.result_link_warning)
            if (!judged) text(R.string.result_no_alert_explanation)
            // O Naive Bayes pode não dar alerta e a regra ter disparado.
            remoteWarning()
            if (details) noAlertDetails(result, judged)
        }
        is Analysis.Unreadable -> {
            text(unreadableTitle(result.reason))
            text(unreadableHelp(result.reason))
        }
    }
}

private fun MutableList<Line>.alertDetails(result: Analysis.Alert) {
    if (InputNote.HAS_LINK in result.notes) {
        add(Line.Resource(R.string.result_link_warning))
        add(Line.Resource(R.string.result_link_help))
    }
    add(Line.Resource(alertAdvice(result.signals).textRes))
    val reasons = shownSignals(result.signals, result.notes)
    if (reasons.isNotEmpty()) {
        add(Line.Resource(R.string.result_reasons_title))
        reasons.forEach { add(signalLine(it)) }
    }
    readingNotes(result.notes).forEach { add(Line.Resource(noteText(it))) }
    // A queixa vem no fim, também na voz: é lá que se diz para não apagar a mensagem.
    add(Line.Resource(R.string.result_report_title))
    add(Line.Resource(R.string.result_report_body))
}

private fun MutableList<Line>.noAlertDetails(result: Analysis.NoAlert, judged: Boolean) {
    if (InputNote.HAS_LINK in result.notes) add(Line.Resource(R.string.result_link_help))
    if (judged) add(Line.Resource(R.string.result_no_alert_explanation))
    val weak = shownSignals(result.weakSignals, result.notes)
    if (weak.isNotEmpty()) {
        add(Line.Resource(R.string.result_weak_signals_title))
        weak.forEach { add(signalLine(it)) }
    }
}

/** Junta as linhas num só texto, cada uma terminada com pontuação para a voz fazer pausa. */
internal fun joinForSpeech(lines: List<String>): String =
    lines.map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" ") { if (it.last() in SENTENCE_ENDS) it else "$it." }

/** O que o TalkBack diz quando o resultado aparece: o veredito e o que fazer. */
internal fun paneTexts(result: Analysis): List<Int> = when (result) {
    is Analysis.Alert -> listOf(R.string.result_alert_title, alertOrders(result))
    is Analysis.NoAlert -> listOf(
        noAlertTitle(result),
        if (showsNoAlertNow(result)) {
            R.string.result_no_alert_now
        } else {
            R.string.result_no_alert_explanation
        },
    )
    is Analysis.Unreadable -> listOf(unreadableTitle(result.reason), unreadableHelp(result.reason))
}
