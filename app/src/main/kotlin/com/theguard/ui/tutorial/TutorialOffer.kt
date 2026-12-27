package com.theguard.ui.tutorial

import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.speech.SpeechState
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.ScreenHeader

/** "Vamos experimentar uma vez?", na primeira abertura. Voltar é o mesmo que "Agora não". */
@Composable
fun TutorialOffer(
    onTry: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
) {
    BackHandler(onBack = onSkip)
    // Substitui o início: a saída está no sítio de sempre, com o nome da resposta.
    GuardScreen(modifier = modifier, onBack = onSkip, exitText = R.string.tutorial_skip) {
        ScreenHeader(title = R.string.tutorial_offer_title)
        Text(
            text = stringResource(R.string.tutorial_offer_text),
            style = MaterialTheme.typography.titleLarge,
        )
        BigButton(R.string.tutorial_try, onClick = onTry)
        val spoken = stringResource(R.string.tutorial_offer_title) + "\n" +
            stringResource(R.string.tutorial_offer_text)
        ListenControls(spoken, speech, onListen, onStopListening)
    }
}
