package com.theguard.ui.arena

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Agreement
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.SideBySide
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.CardTitle
import com.theguard.ui.analysis.NeutralCard
import com.theguard.ui.analysis.NoteList
import com.theguard.ui.analysis.ResultCard
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.analysis.SignalList
import com.theguard.ui.analysis.unreadableHelp
import com.theguard.ui.analysis.unreadableTitle
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.announced

private val VerdictIconSize = 28.dp
private val VerdictIconSpacing = 8.dp

/**
 * Zona por baixo dos botões: o problema, se o houve, e as respostas das duas abordagens à
 * mesma mensagem. Nada aqui é clicável, para ninguém abrir uma ligação que venha numa mensagem.
 *
 * O TalkBack anuncia só o resumo. Cada abordagem é um bloco à parte, para se ouvir uma de cada
 * vez.
 */
@Composable
internal fun ArenaFeedback(
    problem: ArenaProblem?,
    result: SideBySide?,
    modifier: Modifier = Modifier,
    forms: Map<String, String> = emptyMap(),
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        Column(
            modifier = Modifier.announced(),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            if (problem != null) {
                NeutralCard { BodyText(problemText(problem)) }
            }
            if (result != null) {
                SummaryCard(result)
            }
        }
        // Sem texto para analisar as duas dizem o mesmo: fica só o resumo.
        if (result != null && result.agreement != Agreement.UNREADABLE) {
            ApproachCard(R.string.arena_rules_title, R.string.arena_rules_about, result.rules)
            ApproachCard(
                title = R.string.arena_bayes_title,
                about = R.string.arena_bayes_about,
                analysis = result.bayes,
                evaluated = result.bayesEvaluated,
                forms = forms,
            )
        }
    }
}

@StringRes
private fun problemText(problem: ArenaProblem): Int = when (problem) {
    ArenaProblem.CLIPBOARD_EMPTY -> R.string.problem_clipboard_empty
    ArenaProblem.MODEL_UNAVAILABLE -> R.string.arena_problem_model_unavailable
}

@StringRes
private fun agreementText(agreement: Agreement): Int = when (agreement) {
    Agreement.BOTH_ALERT -> R.string.arena_agreement_both_alert
    Agreement.ONLY_RULES -> R.string.arena_agreement_only_rules
    Agreement.ONLY_BAYES -> R.string.arena_agreement_only_bayes
    Agreement.NEITHER_ALERT -> R.string.arena_agreement_neither
    Agreement.BAYES_NOT_EVALUATED -> R.string.arena_agreement_bayes_unknown
    // Nunca é mostrado: sem texto para analisar, o cartão de texto ilegível trata do caso.
    Agreement.UNREADABLE -> R.string.unreadable_empty_help
}

/** Se concordam ou não. Sem texto para analisar, explica porquê, como no ecrã normal. */
@Composable
private fun SummaryCard(result: SideBySide) {
    if (result.agreement == Agreement.UNREADABLE) {
        val reason = listOf(result.rules, result.bayes)
            .filterIsInstance<Analysis.Unreadable>()
            .firstOrNull()?.reason ?: UnreadableReason.EMPTY
        NeutralCard {
            CardTitle(unreadableTitle(reason))
            BodyText(unreadableHelp(reason))
        }
        return
    }

    NeutralCard {
        CardTitle(R.string.arena_agreement_title)
        BodyText(agreementText(result.agreement))
    }
}

/**
 * O cartão de uma abordagem. Só o alerta é destacado; "sem alerta" nunca fica a verde.
 *
 * @param evaluated falso quando a abordagem não conseguiu avaliar a mensagem: o cartão diz "Não
 * avaliou" em vez de "Sem alerta".
 */
@Composable
private fun ApproachCard(
    @StringRes title: Int,
    @StringRes about: Int,
    analysis: Analysis,
    evaluated: Boolean = true,
    forms: Map<String, String> = emptyMap(),
) {
    // O TalkBack lê o cartão de uma vez.
    val oneBlock = Modifier.semantics(mergeDescendants = true) {}
    when (analysis) {
        is Analysis.Alert -> ResultCard(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            modifier = oneBlock,
        ) {
            CardHeader(title, R.string.arena_verdict_alert)
            SectionTitle(R.string.result_reasons_title)
            SignalList(analysis.signals, forms)
            NoteList(analysis.notes)
            About(about)
        }

        is Analysis.NoAlert -> NeutralCard(modifier = oneBlock) {
            // Como no ecrã normal: uma mensagem que parece estar noutra língua não foi avaliada.
            val judged = evaluated && InputNote.MAYBE_NOT_PORTUGUESE !in analysis.notes
            val verdict =
                if (judged) R.string.arena_verdict_no_alert else R.string.arena_verdict_not_evaluated
            CardHeader(title, verdict)
            if (analysis.weakSignals.isNotEmpty()) {
                SectionTitle(R.string.result_weak_signals_title)
                SignalList(analysis.weakSignals, forms)
            }
            NoteList(analysis.notes)
            About(about)
        }

        // Nunca chega aqui: o texto sem palavras já foi tratado antes dos cartões.
        is Analysis.Unreadable -> Unit
    }
}

/** Como funciona a abordagem: ajuda a comparar, mas não é a resposta, por isso vai no fim. */
@Composable
private fun About(@StringRes about: Int) {
    Text(text = stringResource(about), style = MaterialTheme.typography.bodyMedium)
}

/** O nome da abordagem e logo a resposta dela. */
@Composable
private fun CardHeader(@StringRes title: Int, @StringRes verdict: Int) {
    CardTitle(title)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VerdictIconSpacing),
    ) {
        Icon(
            painter = painterResource(verdictIcon(verdict)),
            contentDescription = null,
            modifier = Modifier.size(VerdictIconSize),
        )
        Text(
            text = stringResource(verdict),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Triângulo só no alerta; "sem alerta" e "não avaliou" ficam com a interrogação. */
@DrawableRes
private fun verdictIcon(@StringRes verdict: Int): Int =
    if (verdict == R.string.arena_verdict_alert) R.drawable.ic_warning else R.drawable.ic_question
