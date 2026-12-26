package com.theguard.ui.scams

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.scams.KnownScam
import com.theguard.scams.KnownScams
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.CardInnerPadding
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

private val CardBorder = 2.dp
private val LabelSpacing = 4.dp

/**
 * Ecrã "Aprender e treinar": o botão do treino e, por baixo, "Burlas que andam por aí", uma lista
 * fixa de cartões que se abrem um a um. Só um fica aberto de cada vez, para o ecrã não crescer
 * demasiado com a letra grande. Não usa a internet.
 *
 * @param onOpenGuide abre o guia "Já caí numa burla".
 */
@Composable
fun KnownScamsScreen(
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
    onTrain: () -> Unit = {},
    onTutorial: () -> Unit = {},
) {
    // Guardado ao rodar o telemóvel. Ao ir ao guia e voltar, o cartão continua aberto (a `GuardApp`
    // guarda o que cada ecrã escolheu enquanto ele está no caminho); só fecha quando o ecrã sai do
    // caminho, por exemplo com "Voltar ao início".
    var openId by rememberSaveable { mutableStateOf<String?>(null) }

    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(
            title = R.string.scams_title,
            intro = R.string.scams_train_intro,
            icon = R.drawable.ic_warning,
        )
        BigButton(R.string.scams_train, onClick = onTrain)
        BigTonalButton(R.string.tutorial_open, onClick = onTutorial)
        Text(
            text = stringResource(R.string.scams_list_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.scams_intro),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        KnownScams.all.forEach { scam ->
            ScamCard(
                scam = scam,
                expanded = scam.id == openId,
                onToggle = { openId = if (scam.id == openId) null else scam.id },
            )
        }
        Text(
            text = stringResource(R.string.scams_note),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.scams_footer),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        BigButton(R.string.guide_title, onClick = onOpenGuide, icon = R.drawable.ic_lifebuoy)
    }
}

/**
 * Um cartão que abre e fecha. O título é um só alvo de toque, com o estado "Aberto" ou "Fechado"
 * dito ao TalkBack, e é marcado como título para se saltar de um para outro.
 */
@Composable
private fun ScamCard(scam: KnownScam, expanded: Boolean, onToggle: () -> Unit) {
    val state = stringResource(if (expanded) R.string.scams_state_open else R.string.scams_state_closed)
    val clickLabel = stringResource(if (expanded) R.string.scams_label_close else R.string.scams_label_open)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(CardBorder, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonMinHeight)
                .clickable(onClickLabel = clickLabel, role = Role.Button, onClick = onToggle)
                .semantics {
                    heading()
                    stateDescription = state
                }
                .padding(CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(LabelSpacing),
        ) {
            Text(text = stringResource(scam.name), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(if (expanded) R.string.scams_hint_close else R.string.scams_hint_open),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (expanded) {
            Column(
                modifier = Modifier.padding(start = CardInnerPadding, end = CardInnerPadding, bottom = CardInnerPadding),
                verticalArrangement = Arrangement.spacedBy(ItemSpacing),
            ) {
                Section(R.string.scams_appears, scam.appears)
                Section(R.string.scams_example, scam.example, italic = true)
                Section(R.string.scams_sign, scam.sign)
                Section(R.string.scams_action, scam.action)
            }
        }
    }
}

@Composable
private fun Section(@StringRes label: Int, @StringRes body: Int, italic: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(LabelSpacing)) {
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(body),
            style = MaterialTheme.typography.bodyLarge,
            fontStyle = if (italic) FontStyle.Italic else null,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KnownScamsPreview() {
    GuardTheme {
        KnownScamsScreen(onBack = {}, onOpenGuide = {})
    }
}
