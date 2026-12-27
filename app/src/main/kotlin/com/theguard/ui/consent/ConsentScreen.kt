package com.theguard.ui.consent

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.collect.Consent
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.joinForSpeech
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.theme.GuardTheme

/** O que se explica por baixo dos botões, para quem quiser saber mais antes de responder. */
private val ConsentDetails = listOf(
    R.string.consent_why,
    R.string.consent_removed,
    R.string.consent_where,
)

/**
 * O que se lê em voz alta, pela ordem do ecrã: a pergunta, o essencial, as duas respostas que se
 * podem dar e o resto da explicação.
 */
internal val ConsentSpeech = listOf(
    R.string.consent_question,
    R.string.consent_short,
    R.string.consent_yes,
    R.string.consent_no,
) + ConsentDetails

/**
 * A pergunta que se faz uma vez, antes de guardar seja o que for. Os dois botões são iguais, para
 * "não" ser tão fácil como "sim".
 *
 * Este ecrã substitui o início, por isso a pergunta, o essencial e os dois botões vêm no topo:
 * com os parágrafos por cima, os botões ficavam fora do ecrã.
 *
 * @param onBack "Voltar ao início" sem responder: nada se guarda e pergunta-se noutra ocasião.
 */
@Composable
fun ConsentScreen(
    onChoose: (Consent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
) {
    fun choose(choice: Consent) {
        onStopListening()
        onChoose(choice)
    }
    GuardScreen(modifier = modifier, onBack = onBack) {
        Text(
            text = stringResource(R.string.consent_question),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        BodyText(R.string.consent_short)
        BigTonalButton(R.string.consent_yes, onClick = { choose(Consent.YES) })
        BigTonalButton(R.string.consent_no, onClick = { choose(Consent.NO) })
        val spoken = ConsentSpeech.map { stringResource(it) }
        ListenControls(joinForSpeech(spoken), speech, onListen, onStopListening)
        ContentCard {
            ConsentDetails.forEach { BodyText(it) }
        }
        PrivacyNotice()
    }
}

@Preview(showBackground = true)
@Composable
private fun ConsentPreview() {
    GuardTheme {
        ConsentScreen(onChoose = {}, onBack = {})
    }
}
