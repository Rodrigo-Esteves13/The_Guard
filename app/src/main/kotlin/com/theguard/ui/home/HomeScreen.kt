package com.theguard.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.CardInnerPadding
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.IconBadge
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.common.rememberPressFeedback
import com.theguard.ui.theme.GuardTheme

// Os três percursos têm de caber sem deslocar num telemóvel estreito.
private val BadgeSize = 56.dp
private val LineSpacing = 4.dp
private val PathBorder = 2.dp
private val ProgressSpacing = 8.dp
private val ProgressHeight = 12.dp
private val PrivacySpacing = 8.dp

/** O progresso do guia que ficou a meio. */
private data class Resume(val step: Int, val total: Int)

/**
 * Ecrã de início, com os três percursos da app. "Isto é burla?" é o que mais se usa, por isso é
 * o único a cheio.
 *
 * @param resumeStep passo em que ficou o guia "Já caí numa burla"; nulo se não começou.
 * @param privacy o que acontece às mensagens, conforme o que a pessoa escolheu.
 * @param question a pergunta sobre uma mensagem verificada antes, quando há uma. Fica por baixo
 * dos três percursos: não os empurra para fora do ecrã.
 * @param remoteWarning o aviso de uma aplicação de controlo à distância instalada. Fica por cima
 * dos percursos: quem está a ser controlado tem de o ver logo.
 */
@Composable
fun HomeScreen(
    resumeStep: Int?,
    totalSteps: Int,
    onOpen: (Screen) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes privacy: Int = R.string.home_privacy,
    question: @Composable () -> Unit = {},
    remoteWarning: @Composable () -> Unit = {},
) {
    GuardScreen(modifier = modifier) {
        ScreenHeader(title = R.string.app_name, intro = R.string.home_intro, icon = R.drawable.ic_shield)
        remoteWarning()
        PathButton(
            icon = R.drawable.ic_message,
            title = R.string.analysis_title,
            hint = R.string.home_analysis_hint,
            onClick = { onOpen(Screen.ANALYSIS) },
            main = true,
        )
        PathButton(
            icon = R.drawable.ic_family,
            title = R.string.family_check_title,
            hint = R.string.home_family_check_hint,
            onClick = { onOpen(Screen.FAMILY_CHECK) },
        )
        PathButton(
            icon = R.drawable.ic_lifebuoy,
            title = R.string.guide_title,
            hint = R.string.home_guide_hint,
            onClick = { onOpen(Screen.SCAM_GUIDE) },
            resume = resumeStep?.let { Resume(it, totalSteps) },
        )
        question()
        // Por baixo dos três percursos e sem ser um deles: prevenir, antes de a mensagem chegar.
        BigTonalButton(
            text = R.string.scams_title,
            onClick = { onOpen(Screen.KNOWN_SCAMS) },
            icon = R.drawable.ic_warning,
        )
        BigTonalButton(
            text = R.string.settings_open,
            onClick = { onOpen(Screen.SETTINGS) },
            icon = R.drawable.ic_settings,
        )
        Text(
            text = stringResource(privacy),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = PrivacySpacing),
        )
        // A comparação das duas abordagens é para a demonstração do projeto, não para quem usa a
        // app: abre-se nas Definições.
    }
}

/**
 * Botão grande com o desenho e o nome do percurso e para que serve. Os secundários têm contorno,
 * como os outros botões da app: sem ele o tom claro parecia um cartão de texto.
 *
 * @param main o percurso principal, a cheio.
 */
@Composable
private fun PathButton(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes hint: Int,
    onClick: () -> Unit,
    main: Boolean = false,
    resume: Resume? = null,
) {
    val colors = MaterialTheme.colorScheme
    val press = rememberPressFeedback()
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = if (main) {
            ButtonDefaults.buttonColors()
        } else {
            ButtonDefaults.filledTonalButtonColors()
        },
        border = if (main) null else BorderStroke(PathBorder, colors.outline),
        contentPadding = PaddingValues(CardInnerPadding),
        interactionSource = press.source,
        modifier = Modifier
            .fillMaxWidth()
            .then(press.modifier),
    ) {
        // O desenho por cima do texto: o texto fica com a largura toda, mesmo num ecrã estreito.
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(LineSpacing),
        ) {
            if (hasRoomForDecoration()) {
                IconBadge(
                    icon = icon,
                    size = BadgeSize,
                    container = if (main) colors.onPrimary else colors.surface,
                    content = colors.primary,
                )
            }
            Text(text = stringResource(title), style = MaterialTheme.typography.headlineSmall)
            Text(text = stringResource(hint), style = MaterialTheme.typography.bodyLarge)
            resume?.let { ResumeProgress(it) }
        }
    }
}

/** "Parou no passo 3 de 8" e uma barra. A barra é só desenho: o texto diz o mesmo. */
@Composable
private fun ResumeProgress(resume: Resume) {
    Text(
        text = stringResource(R.string.home_guide_resume, resume.step, resume.total),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = ProgressSpacing),
    )
    LinearProgressIndicator(
        progress = { resume.step.toFloat() / resume.total },
        trackColor = MaterialTheme.colorScheme.surface,
        drawStopIndicator = {},
        modifier = Modifier
            .fillMaxWidth()
            .height(ProgressHeight)
            .clearAndSetSemantics {},
    )
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    GuardTheme {
        HomeScreen(resumeStep = 3, totalSteps = ScamStep.entries.size, onOpen = {})
    }
}
