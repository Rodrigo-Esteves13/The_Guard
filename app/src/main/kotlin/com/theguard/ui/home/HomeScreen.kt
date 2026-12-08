package com.theguard.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.theme.GuardTheme

private val ButtonPadding = 20.dp
private val LineSpacing = 4.dp
private val PathIconSize = 40.dp

/**
 * Ecrã de início, com os três percursos da app.
 *
 * @param resumeStep passo em que ficou o guia "Já caí numa burla"; nulo se não começou.
 */
@Composable
fun HomeScreen(
    resumeStep: Int?,
    totalSteps: Int,
    onOpen: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    GuardScreen(modifier = modifier) {
        ScreenHeader(title = R.string.app_name, intro = R.string.home_intro, icon = R.drawable.ic_shield)
        PathButton(
            icon = R.drawable.ic_message,
            title = R.string.analysis_title,
            hint = R.string.home_analysis_hint,
            onClick = { onOpen(Screen.ANALYSIS) },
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
            note = resumeStep?.let { stringResource(R.string.home_guide_resume, it, totalSteps) },
            onClick = { onOpen(Screen.SCAM_GUIDE) },
        )
        // Para a demonstração do projeto, não para quem usa a app: fica discreto, no fim.
        TextButton(
            onClick = { onOpen(Screen.ARENA) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonMinHeight),
        ) {
            Text(text = stringResource(R.string.arena_open), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Botão grande com o desenho e o nome do percurso e para que serve. */
@Composable
private fun PathButton(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes hint: Int,
    onClick: () -> Unit,
    note: String? = null,
) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(ButtonPadding),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (hasRoomForDecoration()) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(PathIconSize),
            )
            Spacer(Modifier.width(ButtonPadding))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(LineSpacing),
        ) {
            Text(text = stringResource(title), style = MaterialTheme.typography.headlineSmall)
            Text(text = stringResource(hint), style = MaterialTheme.typography.bodyLarge)
            note?.let { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePreview() {
    GuardTheme {
        HomeScreen(resumeStep = 3, totalSteps = ScamStep.entries.size, onOpen = {})
    }
}
