package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.speech.SpeechState

private val PairSpacing = 8.dp

/**
 * "Ouvir" ou "Parar", com a explicação quando o telemóvel não consegue falar. Usado no
 * resultado e nos dois guias: lê sempre textos da app que estão escritos no ecrã.
 *
 * @param text o que se lê.
 * @param beside outro botão, ao lado deste: no resultado, "Saber mais". Os dois dividem a linha; com
 * a letra muito grande, um fica por baixo do outro.
 */
@Composable
fun ListenControls(
    text: String,
    speech: SpeechState,
    onListen: (String) -> Unit,
    onStopListening: () -> Unit,
    beside: (@Composable () -> Unit)? = null,
) {
    val speaking = speech == SpeechState.SPEAKING
    // Um só botão que muda de nome: com dois, o TalkBack perdia o foco na troca.
    val listen = @Composable {
        BigTonalButton(
            text = if (speaking) R.string.speech_stop else R.string.speech_listen,
            onClick = { if (speaking) onStopListening() else onListen(text) },
            icon = if (speaking) R.drawable.ic_stop else R.drawable.ic_speaker,
        )
    }
    Column {
        when {
            beside == null -> listen()
            hasRoomForDecoration() -> Row(horizontalArrangement = Arrangement.spacedBy(PairSpacing)) {
                Box(modifier = Modifier.weight(1f)) { listen() }
                Box(modifier = Modifier.weight(1f)) { beside() }
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(PairSpacing)) {
                listen()
                beside()
            }
        }
        // O conselho do volume não é anunciado: o TalkBack falaria por cima da leitura. Tem um
        // bloco próprio porque, no resultado, estes controlos estão dentro de uma zona anunciada:
        // sem ele o texto juntava-se ao do resultado, que era anunciado outra vez.
        if (speaking) {
            Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                Hint(R.string.speech_volume_hint)
            }
        }
        Column(modifier = Modifier.announced()) {
            if (speech == SpeechState.UNAVAILABLE) {
                Hint(R.string.speech_unavailable)
            }
        }
    }
}

@Composable
private fun Hint(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = ItemSpacing),
    )
}
