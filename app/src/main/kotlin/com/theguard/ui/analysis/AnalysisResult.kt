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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.detect.UnreadableReason
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.CardInnerPadding
import com.theguard.ui.common.announced
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.guide.ReportButtons
import com.theguard.ui.theme.AlertColors
import com.theguard.ui.theme.alertColors

private val CardSpacing = 12.dp
private val CompactPadding = 8.dp
private val VerdictIconSize = 64.dp
private val BulletSize = 10.dp
private val LinkBorder = 3.dp

// Quanto a cor do texto do cartão se vê na linha de separação.
private const val DIVIDER_ALPHA = 0.25f

/**
 * Zona por baixo dos botões: o problema ao obter o texto e o resultado da análise.
 * Nenhum texto aqui é clicável, para ninguém abrir um link que venha numa mensagem. Os únicos
 * botões são os da app: ouvir, "Já paguei ou carreguei no link" (com alerta ou sem ele) e
 * "É mesmo da família?" (sem alerta e no alerta de falso familiar).
 *
 * @param listen o botão de ouvir, posto logo a seguir ao veredito (e às três ordens do alerta),
 * para se ver sem deslocar o ecrã.
 * @param onFamilyCheck abre "É mesmo da família?" sem alerta, e no alerta quando o conselho o
 * oferece.
 * @param onAlreadyActed abre o guia "Já caí numa burla" a partir da resposta.
 * @param remoteWarning o aviso das aplicações de controlo à distância, posto no alerta logo a
 * seguir ao botão de ouvir e, sem alerta, a seguir à caixa do link: o Naive Bayes pode não dar
 * alerta numa mensagem em que a regra do controlo à distância disparou.
 */
@Composable
internal fun AnalysisFeedback(
    problem: InputProblem?,
    result: Analysis?,
    modifier: Modifier = Modifier,
    listen: @Composable () -> Unit = {},
    onFamilyCheck: () -> Unit = {},
    onAlreadyActed: () -> Unit = {},
    realStep: RealStep = RealStep(),
    remoteWarning: @Composable () -> Unit = {},
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(CardSpacing)) {
        if (problem != null) {
            ProblemCard(problem)
        }
        when (result) {
            is Analysis.Alert ->
                AlertCard(result, listen, onFamilyCheck, onAlreadyActed, realStep, remoteWarning)
            is Analysis.NoAlert ->
                NoAlertCard(result, listen, onFamilyCheck, onAlreadyActed, remoteWarning)
            is Analysis.Unreadable -> UnreadableCard(result.reason, listen)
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

/**
 * O alerta tem uma faixa vermelha a cheio no topo: percebe-se antes de ler. As cores são as do
 * alerta ([alertColors]), para o desenho ser o mesmo no modo claro e no escuro.
 */
@Composable
private fun AlertCard(
    result: Analysis.Alert,
    listen: @Composable () -> Unit,
    onFamilyCheck: () -> Unit,
    onAlreadyActed: () -> Unit,
    realStep: RealStep,
    remoteWarning: @Composable () -> Unit,
) {
    val colors = alertColors()
    val advice = alertAdvice(result.signals)
    val reasons = shownSignals(result.signals, result.notes)
    // Com a letra grande, menos margem em cima e em baixo da faixa: a faixa e as três ordens têm
    // de caber sem deslocar.
    val top = if (hasRoomForDecoration()) CardInnerPadding else CompactPadding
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
                .padding(horizontal = CardInnerPadding, vertical = top),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.onBand) {
                CardTitle(R.string.result_alert_title, icon = R.drawable.ic_warning)
            }
        }
        CardBody(top = top) {
            // O que fazer vem primeiro: é o mais importante e fica visível sem deslocar.
            Text(
                text = stringResource(R.string.result_alert_now),
                style = MaterialTheme.typography.titleLarge,
            )
            listen()
            remoteWarning()
            LinkWarning(result.notes, colors)
            BodyText(advice.textRes)
            if (advice.offersFamilyCheck) {
                BigButton(
                    text = R.string.family_check_title,
                    onClick = onFamilyCheck,
                    icon = R.drawable.ic_family,
                )
            }
            AlreadyActedButton(onAlreadyActed)
            RealMessageStep(realStep)
            if (reasons.isNotEmpty()) {
                HorizontalDivider(color = LocalContentColor.current.copy(alpha = DIVIDER_ALPHA))
                SectionTitle(R.string.result_reasons_title)
                SignalList(reasons)
            }
            NoteList(result.notes)
            // Fazer queixa vem no fim: primeiro proteger-se, depois avisar quem pode travar a burla.
            HorizontalDivider(color = LocalContentColor.current.copy(alpha = DIVIDER_ALPHA))
            SectionTitle(R.string.result_report_title)
            BodyText(R.string.result_report_body)
            ReportButtons()
        }
    }
}

/**
 * Cores neutras de propósito: não ter sinais não é uma aprovação da mensagem. Os avisos sobre a
 * leitura (outra língua, texto cortado) vêm logo a seguir ao título, que é o que eles explicam.
 */
@Composable
private fun NoAlertCard(
    result: Analysis.NoAlert,
    listen: @Composable () -> Unit,
    onFamilyCheck: () -> Unit,
    onAlreadyActed: () -> Unit,
    remoteWarning: @Composable () -> Unit,
) {
    val weak = shownSignals(result.weakSignals, result.notes)
    NeutralCard {
        CardTitle(noAlertTitle(result), icon = R.drawable.ic_question)
        // Logo a seguir ao título e em letra grande, como as ordens do alerta: um ponto de
        // interrogação cinzento podia ler-se como "está tudo bem".
        if (showsNoAlertNow(result)) {
            Text(
                text = stringResource(R.string.result_no_alert_now),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        NoteList(result.notes)
        listen()
        LinkWarning(result.notes)
        remoteWarning()
        BodyText(R.string.result_no_alert_explanation)
        // Um "Olá mãe" sem sinais continua a poder ser um falso familiar.
        BigTonalButton(
            text = R.string.family_check_title,
            onClick = onFamilyCheck,
            icon = R.drawable.ic_family,
        )
        // Uma burla pode escapar à app: quem já pagou tem de ter o atalho também aqui.
        AlreadyActedButton(onAlreadyActed)
        if (weak.isNotEmpty()) {
            SectionTitle(R.string.result_weak_signals_title)
            SignalList(weak)
        }
    }
}

/**
 * Para quem já pagou ou já carregou no link: vai direto ao guia "Já caí numa burla", sem ter de
 * voltar ao início e descobrir o terceiro botão.
 */
@Composable
private fun AlreadyActedButton(onClick: () -> Unit) {
    BigTonalButton(
        text = R.string.result_already_acted,
        onClick = onClick,
        icon = R.drawable.ic_lifebuoy,
    )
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
private fun UnreadableCard(reason: UnreadableReason, listen: @Composable () -> Unit) {
    NeutralCard {
        CardTitle(unreadableTitle(reason))
        listen()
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
        CardBody(content = content)
    }
}

@Composable
private fun CardBody(top: Dp = CardInnerPadding, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.padding(
            start = CardInnerPadding,
            top = top,
            end = CardInnerPadding,
            bottom = CardInnerPadding,
        ),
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
 * não distingue as cores tem a forma. Com a letra muito grande não aparece: o espaço é para o
 * título e as ordens se verem sem deslocar.
 */
@Composable
internal fun CardTitle(@StringRes text: Int, @DrawableRes icon: Int? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(CardSpacing)) {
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
 * Cuidado extra quando há um link, com alerta ou sem ele: uma caixa com contorno vermelho. O
 * endereço não é mostrado aqui nem fica clicável.
 *
 * @param colors as do alerta; sem alerta, as do modo claro ou escuro do telemóvel.
 */
@Composable
private fun LinkWarning(notes: Set<InputNote>, colors: AlertColors = alertColors()) {
    if (InputNote.HAS_LINK !in notes) return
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
            BodyText(R.string.result_link_help)
        }
    }
}
