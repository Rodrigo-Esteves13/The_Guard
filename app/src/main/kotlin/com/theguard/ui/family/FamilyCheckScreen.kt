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
 * O início começa por ligar: a frase do que fazer e, logo a seguir, o botão. Quem está aflito não
 * lê uma explicação antes. "Já liguei" fica por baixo, em tom claro: a cheio, carregava-se nele sem
 * se ter ligado.
 *
 * Nas perguntas de duas respostas, a pergunta é a primeira coisa do ecrã e as respostas vêm logo
 * a seguir; o "Ouvir" fica por baixo delas. Com o título do ecrã e o
 * cartão por cima, com a letra grande só se via uma das respostas, ou nenhuma.
 *
 * @param startCall os botões de ligar do início, sem explicações: a frase por cima já diz a quem.
 * @param familyCall os botões de ligar a um familiar, mostrados quando a pessoa não atendeu.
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
    startCall: @Composable () -> Unit = {},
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
    GuardScreen(modifier = modifier, onBack = onBack, scrollState = scrollState) {
        val spoken = joinForSpeech(familySpeech(check).map { lineText(it) })
        val listen: @Composable () -> Unit = {
            ListenControls(spoken, speech, onListen, onStopListening)
        }
        if (check.isResult) {
            ScreenHeader(title = R.string.family_check_title, icon = R.drawable.ic_family)
            // Antes do texto, para quem tem dificuldade em ler ver logo o botão.
            listen()
        }
        Appear(
            key = check,
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            when {
                check.isFirst -> StartLines()
                // A pergunta vai sem cartão, que tirava altura e largura às respostas.
                text.isQuestion -> CheckLines(text)
                else -> CheckCard(text, warning = check == FamilyCheck.SCAM || check == FamilyCheck.NO_ANSWER)
            }
        }
        if (check.isFirst) {
            startCall()
            Text(
                text = stringResource(R.string.family_check_until),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        // "Tente mais tarde ou ligue a outro familiar": o botão para isso tem de estar aqui.
        if (check == FamilyCheck.NO_ANSWER) {
            familyCall()
        }
        // As duas respostas com o mesmo peso: nenhuma é a "certa".
        text.yes?.let { label ->
            val answerYes = { check = check.answer(yes = true) }
            if (check.isFirst) {
                BigTonalButton(label, onClick = answerYes)
            } else {
                BigButton(label, onClick = answerYes)
            }
        }
        text.no?.let { label ->
            BigButton(label, onClick = { check = check.answer(yes = false) })
        }
        if (text.isQuestion) {
            listen()
        }
        // Sempre disponível: quem já enviou não precisa de responder a mais nada.
        BigTonalButton(R.string.family_check_already_sent, onClick = onOpenGuide)
        if (check.isFirst) {
            listen()
        }
        val startAgain = { check = FamilyCheck.CALL_OLD_NUMBER }
        // No resultado, recomeçar é o que resta fazer: vê-se melhor.
        if (check.isResult) {
            BigTonalButton(R.string.family_check_again, onClick = startAgain)
        } else if (!check.isFirst) {
            QuietButton(R.string.family_check_again, onClick = startAgain)
        }
    }
}

/** O início: o nome do ecrã e o que fazer, em letra grande. */
@Composable
private fun StartLines() {
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        Text(
            text = stringResource(R.string.family_check_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.family_check_call),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

/**
 * O cartão dos resultados. "É burla" e "Não pague ainda" vão em cor de aviso. Nenhum resultado leva verde nem visto: confirmar com a pessoa não torna o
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
            CheckLines(text)
        }
    }
}

/** O título e o texto de um ponto da verificação. */
@Composable
private fun CheckLines(text: FamilyCheckText) {
    Text(
        text = stringResource(text.title),
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
    text.body.forEach {
        Text(text = stringResource(it), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyCheckPreview() {
    GuardTheme {
        FamilyCheckScreen(onBack = {}, onOpenGuide = {})
    }
}
