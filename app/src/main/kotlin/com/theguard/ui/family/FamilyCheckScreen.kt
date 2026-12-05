package com.theguard.ui.family

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.GuardScreen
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
        ScreenHeader(title = R.string.family_check_title, intro = R.string.family_check_intro)
        FamilyChecks.forEachIndexed { index, check ->
            Text(
                text = stringResource(R.string.numbered_item, index + 1, stringResource(check)),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        familyCall()
        BigTonalButton(R.string.family_check_already_sent, onClick = onOpenGuide)
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyCheckPreview() {
    GuardTheme {
        FamilyCheckScreen(onBack = {}, onOpenGuide = {})
    }
}
