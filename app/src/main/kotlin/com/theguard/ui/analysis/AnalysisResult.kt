package com.theguard.ui.analysis

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.common.CardInnerPadding

private val CardSpacing = 12.dp
private val VerdictIconSize = 64.dp
private val BulletSize = 10.dp
private val LinkBorder = 3.dp

// Quanto a cor do texto do cartão se vê na linha de separação.
private const val DIVIDER_ALPHA = 0.25f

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
    NeutralCard {
        BodyText(problemText(problem))
    }
}

/** O alerta tem uma faixa vermelha a cheio no topo: percebe-se antes de ler. */
@Composable
private fun AlertCard(result: Analysis.Alert) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.error)
                .padding(CardInnerPadding),
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onError) {
                CardTitle(R.string.result_alert_title, icon = R.drawable.ic_warning)
            }
        }
        CardBody {
            // O que fazer vem primeiro: é o mais importante e fica visível sem deslocar.
            Text(
                text = stringResource(R.string.result_alert_now),
                style = MaterialTheme.typography.titleLarge,
            )
            LinkWarning(result.notes)
            BodyText(R.string.result_alert_advice)
            HorizontalDivider(color = LocalContentColor.current.copy(alpha = DIVIDER_ALPHA))
            SectionTitle(R.string.result_reasons_title)
            SignalList(result.signals)
            NoteList(result.notes)
        }
    }
}

/** Cores neutras de propósito: não ter sinais não é uma aprovação da mensagem. */
@Composable
private fun NoAlertCard(result: Analysis.NoAlert) {
    NeutralCard {
        CardTitle(noAlertTitle(result), icon = R.drawable.ic_question)
        LinkWarning(result.notes)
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
    NeutralCard {
        CardTitle(unreadableTitle(reason))
        BodyText(unreadableHelp(reason))
    }
}

@Composable
internal fun NeutralCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    ResultCard(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
        content = content,
    )
}

@Composable
internal fun ResultCard(
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        CardBody(content)
    }
}

@Composable
private fun CardBody(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(CardInnerPadding),
        verticalArrangement = Arrangement.spacedBy(CardSpacing),
    ) {
        content()
    }
}

/**
 * O título de um cartão. É um cabeçalho: como o TalkBack lê o cartão do resultado de uma vez,
 * é o bloco inteiro que passa a cabeçalho, e salta-se diretamente para o resultado.
 *
 * @param icon desenho grande por cima do título, só decorativo: o título diz o resultado, e quem
 * não distingue as cores tem a forma.
 */
@Composable
internal fun CardTitle(@StringRes text: Int, @DrawableRes icon: Int? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(CardSpacing)) {
        icon?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                modifier = Modifier.size(VerdictIconSize),
            )
        }
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
internal fun SectionTitle(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.titleLarge)
}

@Composable
internal fun BodyText(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.bodyLarge)
}

/** O texto de uma linha na língua do telemóvel. */
@Composable
internal fun lineText(line: Line): String = when (line) {
    is Line.Plain -> line.text
    is Line.Plural -> pluralStringResource(line.id, line.count, *line.args.toTypedArray())
    // Sem argumentos não se formata: um "%" num texto faria a formatação falhar.
    is Line.Resource ->
        if (line.args.isEmpty()) {
            stringResource(line.id)
        } else {
            stringResource(line.id, *line.args.toTypedArray())
        }
}

/** Um motivo por linha, com um ponto à frente. O texto que passa de linha fica alinhado. */
@Composable
internal fun SignalList(signals: List<Signal>) {
    // O ponto fica a meio da primeira linha, mesmo com a letra grande.
    val line = with(LocalDensity.current) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
    val bulletTop = ((line - BulletSize) / 2).coerceAtLeast(0.dp)
    signals.forEach { signal ->
        Row(horizontalArrangement = Arrangement.spacedBy(CardSpacing)) {
            Box(
                modifier = Modifier
                    .padding(top = bulletTop)
                    .size(BulletSize)
                    .background(LocalContentColor.current, CircleShape),
            )
            Text(
                text = lineText(signalLine(signal)),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** Avisos sobre a forma como a mensagem foi lida. */
@Composable
internal fun NoteList(notes: Set<InputNote>) {
    readingNotes(notes).forEach { note -> BodyText(noteText(note)) }
}

/**
 * Cuidado extra quando há um link, com alerta ou sem ele: uma caixa com contorno vermelho. O
 * endereço não é mostrado aqui nem fica clicável.
 */
@Composable
private fun LinkWarning(notes: Set<InputNote>) {
    if (InputNote.HAS_LINK !in notes) return
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(LinkBorder, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CardSpacing),
            verticalArrangement = Arrangement.spacedBy(CardSpacing),
        ) {
            Text(
                text = stringResource(R.string.result_link_warning),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error,
            )
            BodyText(R.string.result_link_help)
        }
    }
}
