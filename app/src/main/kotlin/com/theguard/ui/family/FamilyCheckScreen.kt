package com.theguard.ui.family

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.family.FamilyCheck
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.joinForSpeech
import com.theguard.ui.analysis.lineText
import com.theguard.ui.common.Appear
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.CardInnerPadding
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ItemSpacing
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

/**
 * Ecrã "É mesmo da família?": uma pergunta de cada vez, antes de enviar dinheiro ou códigos.
 * A ordem das perguntas está em [FamilyCheck]; este ecrã só a mostra.
 *
 * @param familyCall o botão de ligar a um familiar, mostrado no início.
 * @param speech estado da leitura em voz alta.
 * @param onListen pede para ler o texto dado: o da pergunta que está no ecrã.
 */
@Composable
fun FamilyCheckScreen(
    onBack: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    familyCall: @Composable () -> Unit = {},
) {
    // Fica guardado ao rodar o telemóvel. Ao sair do ecrã e voltar, começa do início.
    var check by rememberSaveable { mutableStateOf(FamilyCheck.CALL_OLD_NUMBER) }

    // O voltar do telemóvel recua uma pergunta. No início, deixa o voltar normal da app.
    BackHandler(enabled = !check.isFirst) { check = check.previous() }

    // Mudar de pergunta cala a leitura da anterior.
    LaunchedEffect(check) { onStopListening() }

    val scrollState = rememberScrollState()
    // A pergunta nova começa a ver-se de cima. Rodar o telemóvel não mexe: é a mesma.
    var shownCheck by rememberSaveable { mutableStateOf(check) }
    LaunchedEffect(check) {
        if (check != shownCheck) {
            scrollState.scrollTo(0)
            shownCheck = check
        }
    }

    val text = familyTextOf(check)
    // No início há um só avanço, "Já liguei", e fica preso no fundo: com a explicação toda, saía
    // do ecrã. Nas perguntas as duas respostas ficam juntas, no sítio do texto.
    val firstAnswer = text.yes?.takeIf { check.isFirst }
    GuardScreen(
        modifier = modifier,
        onBack = onBack,
        scrollState = scrollState,
        pinned = if (firstAnswer != null) {
            { BigButton(firstAnswer, onClick = { check = check.answer(yes = true) }) }
        } else {
            null
        },
    ) {
        ScreenHeader(
            title = R.string.family_check_title,
            // A explicação só faz falta no início.
            intro = R.string.family_check_intro.takeIf { check.isFirst },
            icon = R.drawable.ic_family,
        )
        // Antes do texto, para quem tem dificuldade em ler ver logo o botão.
        val spoken = joinForSpeech(familySpeech(check).map { lineText(it) })
        ListenControls(spoken, speech, onListen, onStopListening)
        Appear(
            key = check,
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            CheckCard(text, warning = check == FamilyCheck.SCAM || check == FamilyCheck.NO_ANSWER)
        }
        if (check.isFirst) {
            familyCall()
        }
        // As duas respostas com o mesmo peso: nenhuma é a "certa".
        text.yes?.takeIf { !check.isFirst }?.let { label ->
            BigButton(label, onClick = { check = check.answer(yes = true) })
        }
        text.no?.let { label ->
            BigButton(label, onClick = { check = check.answer(yes = false) })
        }
        // Sempre disponível: quem já enviou não precisa de responder a mais nada.
        BigTonalButton(R.string.family_check_already_sent, onClick = onOpenGuide)
        val startAgain = { check = FamilyCheck.CALL_OLD_NUMBER }
        // No resultado, recomeçar é o que resta fazer: vê-se melhor.
        if (check.isResult) {
            BigTonalButton(R.string.family_check_again, onClick = startAgain)
        } else if (!check.isFirst) {
            QuietButton(R.string.family_check_again, onClick = startAgain)
        }
    }
}

/**
 * O título e o texto de uma pergunta ou de um resultado. "É burla" e "Não pague ainda" vão em
 * cor de aviso. Nenhum resultado leva verde nem visto: confirmar com a pessoa não torna o
 * pedido sem riscos.
 */
@Composable
private fun CheckCard(text: FamilyCheckText, warning: Boolean) {
    val colors = if (warning) {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
    } else {
        CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
    }
    Card(colors = colors, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            text.title?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() },
                )
            }
            text.body.forEach {
                Text(text = stringResource(it), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyCheckPreview() {
    GuardTheme {
        FamilyCheckScreen(onBack = {}, onOpenGuide = {})
    }
}
