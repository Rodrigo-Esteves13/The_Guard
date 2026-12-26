package com.theguard.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.announced

/** A velocidade da voz, com um botão para a ouvir, e se o resultado se lê sozinho. */
@Composable
internal fun VoiceSettings(
    slow: Boolean,
    onSlow: (Boolean) -> Unit,
    onTry: (String) -> Unit,
    speech: SpeechState,
    auto: Boolean,
    onAuto: (Boolean) -> Unit,
) {
    ContentCard {
        SectionTitle(R.string.settings_voice)
        Choices {
            Choice(R.string.settings_voice_normal, !slow) { onSlow(false) }
            Choice(R.string.settings_voice_slow, slow) { onSlow(true) }
        }
        val sample = stringResource(R.string.settings_voice_sample)
        BigTonalButton(
            text = R.string.settings_voice_try,
            onClick = { onTry(sample) },
            icon = R.drawable.ic_speaker,
        )
        // O conselho do volume não é anunciado: o TalkBack falaria por cima da leitura.
        if (speech == SpeechState.SPEAKING) {
            BodyText(R.string.speech_volume_hint)
        }
        Column(modifier = Modifier.announced()) {
            if (speech == SpeechState.UNAVAILABLE) {
                BodyText(R.string.speech_unavailable)
            }
        }
        BodyText(R.string.settings_read_result)
        Choices {
            Choice(R.string.settings_read_on_press, !auto) { onAuto(false) }
            Choice(R.string.settings_read_always, auto) { onAuto(true) }
        }
        BodyText(R.string.settings_read_warning)
    }
}
