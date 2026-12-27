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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.CardInnerPadding
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.announced
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.guide.ReportButtons
import com.theguard.ui.theme.alertColors

private val CardSpacing = 12.dp
private val CompactPadding = 8.dp
private val VerdictPadding = 10.dp
private val VerdictIconSize = 48.dp
private val BulletSize = 10.dp
private val LinkBorder = 3.dp

/**
 * O que se vê logo: o problema ao obter o texto, ou o veredito e o que fazer. O resto está em
 * [ResultDetails], atrás de "Saber mais". Aqui só há texto: os botões vêm por baixo.
 *
 * Nenhum texto é clicável, para ninguém abrir um link que venha numa mensagem.
 *
 * @param remoteWarning o aviso das aplicações de controlo à distância, a seguir ao veredito. Não
 * fica escondido: o Naive Bayes pode não dar alerta numa mensagem em que essa regra disparou.
 */
@Composable
internal fun AnalysisFeedback(
    problem: InputProblem?,
    result: Analysis?,
    modifier: Modifier = Modifier,
    remoteWarning: @Composable () -> Unit = {},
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
        remoteWarning()
    }
}

/**
 * O que abre com "Saber mais", no mesmo ecrã: pedir ajuda à família, o conselho completo, os
 * motivos e a queixa. Pela mesma ordem em que se lê em voz alta ([spokenLines]).
 *
 * @param share os botões de enviar à família, que vêm primeiro.
 * @param otherCall ligar a outra pessoa que não a do botão preso em baixo.
 * @param onFamilyCheck abre "É mesmo da família?": sempre sem alerta, e no alerta quando o conselho
 * o oferece.
 */
@Composable
internal fun ResultDetails(
    result: Analysis,
    onFamilyCheck: () -> Unit,
    realStep: RealStep,
    share: @Composable () -> Unit = {},
    otherCall: @Composable () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        share()
        when (result) {
            is Analysis.Alert -> AlertDetails(result, onFamilyCheck, realStep, otherCall)
            is Analysis.NoAlert -> NoAlertDetails(result, onFamilyCheck, otherCall)
            is Analysis.Unreadable -> Unit
        }
    }
}

@Composable
private fun ProblemCard(problem: InputProblem) {
    NeutralCard {
        BodyText(problemText(problem))
    }
}

/**
 * O alerta tem uma faixa vermelha a cheio no topo: percebe-se antes de ler. Por baixo, só as três
 * ordens. As cores são as do alerta ([alertColors]), para o desenho ser o mesmo no modo claro e no
 * escuro.
 */
@Composable
private fun AlertCard(result: Analysis.Alert) {
    val colors = alertColors()
    Card(
        colors = CardDefaults.cardColors(
            containerColor = colors.body,
            contentColor = colors.onBody,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.band)
                .padding(horizontal = CardInnerPadding, vertical = verdictPadding()),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.onBand) {
                CardTitle(R.string.result_alert_title, icon = R.drawable.ic_warning)
            }
        }
        CardBody(vertical = verdictPadding()) {
            Orders(alertOrders(result))
        }
    }
}

/** Com a letra grande, menos margem: a faixa e as ordens têm de caber sem deslocar. */
@Composable
private fun verdictPadding(): Dp = if (hasRoomForDecoration()) VerdictPadding else CompactPadding

/** O que fazer, em letra grande. */
@Composable
private fun Orders(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.titleLarge)
}

/** O conselho completo, os motivos, "Acho que é verdadeira" e a queixa. */
@Composable
private fun AlertDetails(
    result: Analysis.Alert,
    onFamilyCheck: () -> Unit,
    realStep: RealStep,
    otherCall: @Composable () -> Unit,
) {
    val advice = alertAdvice(result.signals)
    val reasons = shownSignals(result.signals, result.notes)
    LinkWarning(result.notes) { BodyText(R.string.result_link_help) }
    BodyText(advice.textRes)
    if (advice.offersFamilyCheck) {
        FamilyCheckButton(onFamilyCheck)
    }
    if (reasons.isNotEmpty()) {
        SectionTitle(R.string.result_reasons_title)
        SignalList(reasons)
    }
    NoteList(result.notes)
    otherCall()
    RealMessageStep(realStep)
    // Fazer queixa vem no fim: primeiro proteger-se, depois avisar quem pode travar a burla.
    HorizontalDivider()
    SectionTitle(R.string.result_report_title)
    BodyText(R.string.result_report_body)
    ReportButtons()
}

/**
 * Cores neutras de propósito: não ter sinais não é uma aprovação da mensagem. O que muda o valor
 * da resposta (outra língua, texto cortado, um link) fica aqui, e não atrás de "Saber mais".
 */
@Composable
private fun NoAlertCard(result: Analysis.NoAlert) {
    NeutralCard(vertical = verdictPadding()) {
        CardTitle(noAlertTitle(result), icon = R.drawable.ic_question)
        // Logo a seguir ao título e em letra grande, como as ordens do alerta: um ponto de
        // interrogação cinzento podia ler-se como "está tudo bem".
        if (showsNoAlertNow(result)) {
            Orders(R.string.result_no_alert_now)
        }
        NoteList(result.notes)
        LinkWarning(result.notes)
        if (!showsNoAlertNow(result)) {
            BodyText(R.string.result_no_alert_explanation)
        }
    }
}

@Composable
private fun NoAlertDetails(
    result: Analysis.NoAlert,
    onFamilyCheck: () -> Unit,
    otherCall: @Composable () -> Unit,
) {
    val weak = shownSignals(result.weakSignals, result.notes)
    if (InputNote.HAS_LINK in result.notes) BodyText(R.string.result_link_help)
    if (showsNoAlertNow(result)) BodyText(R.string.result_no_alert_explanation)
    // Um "Olá mãe" sem sinais continua a poder ser um falso familiar.
    FamilyCheckButton(onFamilyCheck)
    if (weak.isNotEmpty()) {
        SectionTitle(R.string.result_weak_signals_title)
        SignalList(weak)
    }
    otherCall()
}

@Composable
private fun FamilyCheckButton(onClick: () -> Unit) {
    BigTonalButton(R.string.family_check_title, onClick = onClick, icon = R.drawable.ic_family)
}

/**
 * O estado e as ações do passo "Acho que esta mensagem é verdadeira".
 *
 * @param howShown já se mostra como confirmar (e o botão "Já confirmei").
 * @param thanked a pessoa já disse que confirmou: mostra-se o agradecimento.
 */
internal data class RealStep(
    val howShown: Boolean = false,
    val thanked: Boolean = false,
    val onThinks: () -> Unit = {},
    val onConfirmed: () -> Unit = {},
)

/**
 * Para quem acha que o alerta é um falso alarme. A app não dá razão a ninguém: manda confirmar
 * por outro canal, e só depois de a pessoa confirmar é que a resposta segue para a recolha.
 * O agradecimento não diz que a mensagem é segura.
 */
@Composable
private fun RealMessageStep(step: RealStep) {
    if (!step.howShown) {
        BigTonalButton(text = R.string.result_real_think, onClick = step.onThinks)
    }
    // Aparece num resultado já aberto: a zona tem de existir antes do texto para ser lida.
    Column(modifier = Modifier.announced()) {
        if (step.howShown) {
            BodyText(R.string.result_real_how)
            if (step.thanked) BodyText(R.string.result_real_thanks)
        }
    }
    if (step.howShown && !step.thanked) {
        BigTonalButton(text = R.string.result_real_confirmed, onClick = step.onConfirmed)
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
internal fun NeutralCard(
    modifier: Modifier = Modifier,
    vertical: Dp = CardInnerPadding,
    content: @Composable () -> Unit,
) {
    ResultCard(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
        vertical = vertical,
        content = content,
    )
}

@Composable
internal fun ResultCard(
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    vertical: Dp = CardInnerPadding,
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
        CardBody(vertical, content)
    }
}

@Composable
private fun CardBody(vertical: Dp = CardInnerPadding, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = CardInnerPadding, vertical = vertical),
        verticalArrangement = Arrangement.spacedBy(CardSpacing),
    ) {
        content()
    }
}

/**
 * O título de um cartão. É um cabeçalho: como o TalkBack lê o cartão do resultado de uma vez,
 * é o bloco inteiro que passa a cabeçalho, e salta-se diretamente para o resultado.
 *
 * @param icon desenho grande ao lado do título, só decorativo: o título diz o resultado, e quem não
 * distingue as cores tem a forma. Com a letra muito grande não aparece: o espaço é para o título e
 * as ordens se verem sem deslocar.
 */
@Composable
internal fun CardTitle(@StringRes text: Int, @DrawableRes icon: Int? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CardSpacing),
    ) {
        icon?.takeIf { hasRoomForDecoration() }?.let {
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

/** O título de uma secção. É um cabeçalho: com o TalkBack salta-se de secção em secção. */
@Composable
internal fun SectionTitle(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() },
    )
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
internal fun SignalList(signals: List<Signal>, forms: Map<String, String> = emptyMap()) {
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
                text = lineText(signalLine(signal, forms)),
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
 * Cuidado extra quando há um link: uma caixa com contorno vermelho. O endereço não é mostrado aqui
 * nem fica clicável.
 *
 * @param help o que se diz por baixo, em "Saber mais".
 */
@Composable
private fun LinkWarning(notes: Set<InputNote>, help: @Composable () -> Unit = {}) {
    if (InputNote.HAS_LINK !in notes) return
    val colors = alertColors()
    Surface(
        color = colors.linkBox,
        contentColor = colors.onLinkBox,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(LinkBorder, colors.linkAccent),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(CardSpacing),
            verticalArrangement = Arrangement.spacedBy(CardSpacing),
        ) {
            Text(
                text = stringResource(R.string.result_link_warning),
                style = MaterialTheme.typography.titleLarge,
                color = colors.linkAccent,
            )
            help()
        }
    }
}
