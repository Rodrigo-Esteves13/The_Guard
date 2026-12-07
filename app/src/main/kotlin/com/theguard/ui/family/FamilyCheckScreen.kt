package com.theguard.ui.family

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.theguard.R
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

// Pela ordem em que se fazem. Não há caixas para marcar: marcar tudo daria a ideia de que o
// pedido ficou confirmado, e só a pessoa ao telefone o pode confirmar.
private val FamilyChecks = listOf(
    R.string.family_check_wait,
    R.string.family_check_known_number,
    R.string.family_check_ask,
    R.string.family_check_no_answer,
    R.string.family_check_voice,
)

// Em sp para o círculo crescer com a letra do telemóvel.
private val BadgeSize = 36.sp

/**
 * Ecrã "É mesmo da família?": o que fazer antes de enviar dinheiro ou códigos.
 *
 * @param familyCall o botão de ligar a um familiar.
 */
@Composable
fun FamilyCheckScreen(
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
    familyCall: @Composable () -> Unit = {},
) {
    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(
            title = R.string.family_check_title,
            intro = R.string.family_check_intro,
            icon = R.drawable.ic_family,
        )
        FamilyChecks.forEachIndexed { index, check -> NumberedCheck(index + 1, check) }
        familyCall()
        BigTonalButton(R.string.family_check_already_sent, onClick = onOpenGuide)
    }
}

/** Um número num círculo e o que fazer. O TalkBack lê os dois de uma vez. */
@Composable
private fun NumberedCheck(number: Int, @StringRes text: Int) {
    val density = LocalDensity.current
    val badge = with(density) { BadgeSize.toDp() }
    val line = with(density) { MaterialTheme.typography.bodyLarge.lineHeight.toDp() }
    // Desce o texto para a primeira linha ficar a meio do círculo.
    val textTop = ((badge - line) / 2).coerceAtLeast(0.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(ItemSpacing),
    ) {
        Box(
            modifier = Modifier
                .size(badge)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(top = textTop),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyCheckPreview() {
    GuardTheme {
        FamilyCheckScreen(onBack = {}, onOpenGuide = {})
    }
}
