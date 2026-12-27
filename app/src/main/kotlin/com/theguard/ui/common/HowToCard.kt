package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.theguard.R
import com.theguard.speech.SpeechState

/**
 * Como trazer a mensagem para a app, no início e em "Isto é burla?": um cartão para o WhatsApp e
 * outro para as SMS, que não se copiam da mesma maneira. Os textos dizem o que se vê no telemóvel.
 *
 * É o passo mais difícil, por isso também se pode ouvir. Fechar a ajuda ou sair do ecrã cala a
 * leitura.
 *
 * @param lastStep o último passo, que diz o que fazer no ecrã onde a ajuda está.
 */
@Composable
fun HowToCard(
    @StringRes lastStep: Int,
    speech: SpeechState,
    onListen: (String) -> Unit,
    onStopListening: () -> Unit,
) {
    val stop by rememberUpdatedState(onStopListening)
    DisposableEffect(Unit) { onDispose { stop() } }
    // Pela ordem do ecrã.
    val spoken = listOf(
        R.string.howto_whatsapp,
        R.string.howto_hold,
        R.string.howto_dots,
        R.string.howto_squares,
        R.string.howto_copy,
        R.string.howto_sms,
        R.string.howto_hold,
        R.string.howto_copy,
        R.string.howto_squares,
        R.string.howto_share,
        lastStep,
    ).map { stringResource(it) }.joinToString("\n")
    Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        // Antes dos passos: quem não os consegue ler acha o botão sem deslocar.
        ListenControls(spoken, speech, onListen, onStopListening)
        ContentCard {
            HowToTitle(R.string.howto_whatsapp)
            HowToStep(1, HowToDrawing.HOLD, R.string.howto_hold)
            HowToStep(2, HowToDrawing.DOTS, R.string.howto_dots, note = R.string.howto_squares)
            HowToStep(3, HowToDrawing.COPY, R.string.howto_copy)
        }
        ContentCard {
            HowToTitle(R.string.howto_sms)
            HowToStep(1, HowToDrawing.HOLD, R.string.howto_hold)
            // Nas Mensagens da Google não está escrito: são só os dois quadrados.
            HowToStep(2, HowToDrawing.COPY, R.string.howto_copy, note = R.string.howto_squares)
            Text(
                text = stringResource(R.string.howto_share),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(text = stringResource(lastStep), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun HowToTitle(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { heading() },
    )
}
