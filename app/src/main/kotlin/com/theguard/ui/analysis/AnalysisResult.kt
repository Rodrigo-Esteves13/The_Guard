package com.theguard.ui.analysis

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason

private val CardPadding = 16.dp
private val CardSpacing = 12.dp

/**
 * Zona por baixo dos botões: o problema ao obter o texto e o resultado da análise.
 * Nada aqui é clicável, para ninguém abrir uma ligação que venha numa mensagem.
 */
@Composable
internal fun AnalysisFeedback(
    problem: InputProblem?,
    result: Analysis?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(CardSpacing)) {
        if (problem != null) {
            ProblemCard(problem)
        }
        when (result) {
            is Analysis.Alert -> AlertCard(result)
            is Analysis.NoAlert -> NoAlertCard(result)
            is Analysis.Unreadable -> UnreadableCard(result.reason)
            null -> Unit
        }
    }
}

@Composable
private fun ProblemCard(problem: InputProblem) {
    val text = when (problem) {
        InputProblem.CLIPBOARD_EMPTY -> R.string.problem_clipboard_empty
        InputProblem.SHARE_WITHOUT_TEXT -> R.string.problem_share_without_text
    }
    NeutralCard {
        BodyText(text)
    }
}

@Composable
private fun AlertCard(result: Analysis.Alert) {
    ResultCard(
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
    ) {
        CardTitle(R.string.result_alert_title)
        // O que fazer vem primeiro: é o mais importante e fica visível sem deslocar.
        BodyText(R.string.result_alert_advice)
        SectionTitle(R.string.result_reasons_title)
        SignalList(result.signals)
        NoteList(result.notes)
    }
}

/** Cores neutras de propósito: não ter sinais não é uma aprovação da mensagem. */
@Composable
private fun NoAlertCard(result: Analysis.NoAlert) {
    NeutralCard {
        CardTitle(R.string.result_no_alert_title)
        BodyText(R.string.result_no_alert_explanation)
        if (result.weakSignals.isNotEmpty()) {
            SectionTitle(R.string.result_weak_signals_title)
            SignalList(result.weakSignals)
        }
        NoteList(result.notes)
    }
}

@Composable
private fun UnreadableCard(reason: UnreadableReason) {
    val title: Int
    val help: Int
    when (reason) {
        UnreadableReason.EMPTY -> {
            title = R.string.unreadable_empty_title
            help = R.string.unreadable_empty_help
        }
        UnreadableReason.NO_WORDS -> {
            title = R.string.unreadable_no_words_title
            help = R.string.unreadable_no_words_help
        }
        UnreadableReason.TOO_LONG -> {
            title = R.string.unreadable_too_long_title
            help = R.string.unreadable_too_long_help
        }
    }
    NeutralCard {
        CardTitle(title)
        BodyText(help)
    }
}

@Composable
private fun NeutralCard(content: @Composable () -> Unit) {
    ResultCard(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        content = content,
    )
}

@Composable
private fun ResultCard(
    containerColor: Color,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(CardSpacing),
        ) {
            content()
        }
    }
}

@Composable
private fun CardTitle(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.headlineSmall)
}

@Composable
private fun SectionTitle(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun BodyText(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.bodyLarge)
}

/** Um motivo por linha. */
@Composable
private fun SignalList(signals: List<Signal>) {
    signals.forEach { signal ->
        Text(
            text = stringResource(R.string.result_list_item, signal.reason),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

/** Avisos sobre a forma como a mensagem foi lida. */
@Composable
private fun NoteList(notes: Set<InputNote>) {
    notes.forEach { note ->
        val text = when (note) {
            InputNote.TRUNCATED -> R.string.note_truncated
            InputNote.MAYBE_NOT_PORTUGUESE -> R.string.note_maybe_not_portuguese
        }
        BodyText(text)
    }
}
