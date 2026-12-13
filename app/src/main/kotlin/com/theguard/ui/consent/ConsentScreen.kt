package com.theguard.ui.consent

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

/** O que se explica antes de perguntar, pela ordem em que se lê. */
internal val ConsentLines = listOf(
    R.string.consent_why,
    R.string.consent_removed,
    R.string.consent_where,
)

/**
 * A pergunta que se faz uma vez, antes de guardar seja o que for. Os dois botões são iguais, para
 * "não" ser tão fácil como "sim".
 */
@Composable
fun ConsentScreen(
    onChoose: (Consent) -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
) {
    fun choose(choice: Consent) {
        onStopListening()
        onChoose(choice)
    }
    GuardScreen(modifier = modifier) {
        ScreenHeader(title = R.string.consent_title, icon = R.drawable.ic_shield)
        val spoken = (ConsentLines + R.string.consent_question).map { stringResource(it) }
        ListenControls(joinForSpeech(spoken), speech, onListen, onStopListening)
        ContentCard {
            ConsentLines.forEach { BodyText(it) }
        }
        Text(
            text = stringResource(R.string.consent_question),
            style = MaterialTheme.typography.headlineSmall,
        )
        BigTonalButton(R.string.consent_yes, onClick = { choose(Consent.YES) })
        BigTonalButton(R.string.consent_no, onClick = { choose(Consent.NO) })
        // Depois dos botões, para não empurrar a pergunta para fora do ecrã.
        PrivacyNotice()
    }
}

@Preview(showBackground = true)
@Composable
private fun ConsentPreview() {
    GuardTheme {
        ConsentScreen(onChoose = {})
    }
}
