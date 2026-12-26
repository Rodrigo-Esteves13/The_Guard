package com.theguard.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.appearance.AppAppearance
import com.theguard.appearance.TextSize
import com.theguard.R
import com.theguard.collect.Consent
import com.theguard.language.AppLanguage
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.consent.PrivacyNotice
import com.theguard.ui.theme.GuardTheme

/**
 * Definições, por esta ordem: o familiar a quem ligar, a língua, o aspeto, o tamanho da letra, a voz, se as mensagens são
 * guardadas, informação sobre a app e, no fim, a comparação das duas abordagens. Cada escolha é
 * uma opção grande, e a que está escolhida tem um visto.
 *
 * @param canCollect falso quando a app não tem base de dados: a parte das mensagens não aparece.
 * @param onTryVoice lê em voz alta a frase de exemplo.
 * @param speech o estado da voz, para avisar quando o telemóvel não consegue falar.
 */
@Composable
fun SettingsScreen(
    language: AppLanguage,
    onLanguage: (AppLanguage) -> Unit,
    canCollect: Boolean,
    consent: Consent?,
    onConsent: (Consent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    voiceSlow: Boolean = false,
    onVoiceSlow: (Boolean) -> Unit = {},
    onTryVoice: (String) -> Unit = {},
    appearance: AppAppearance = AppAppearance.LIGHT,
    onAppearance: (AppAppearance) -> Unit = {},
    onOpenArena: () -> Unit = {},
    speech: SpeechState = SpeechState.IDLE,
    textSize: TextSize = TextSize.NORMAL,
    onTextSize: (TextSize) -> Unit = {},
    voiceAuto: Boolean = false,
    onVoiceAuto: (Boolean) -> Unit = {},
) {
    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(title = R.string.settings_title, icon = R.drawable.ic_settings)
        RelativeSettings()
        ContentCard {
            SectionTitle(R.string.settings_language)
            Choices {
                Choice(R.string.language_portuguese, language == AppLanguage.PORTUGUESE) {
                    onLanguage(AppLanguage.PORTUGUESE)
                }
                Choice(R.string.language_english, language == AppLanguage.ENGLISH) {
                    onLanguage(AppLanguage.ENGLISH)
                }
            }
        }
        ContentCard {
            SectionTitle(R.string.settings_appearance)
            Choices {
                Choice(R.string.appearance_light, appearance == AppAppearance.LIGHT) {
                    onAppearance(AppAppearance.LIGHT)
                }
                Choice(R.string.appearance_dark, appearance == AppAppearance.DARK) {
                    onAppearance(AppAppearance.DARK)
                }
            }
        }
        ContentCard {
            SectionTitle(R.string.settings_text_size)
            Choices {
                Choice(R.string.text_size_normal, textSize == TextSize.NORMAL) {
                    onTextSize(TextSize.NORMAL)
                }
                Choice(R.string.text_size_larger, textSize == TextSize.LARGER) {
                    onTextSize(TextSize.LARGER)
                }
                Choice(R.string.text_size_largest, textSize == TextSize.LARGEST) {
                    onTextSize(TextSize.LARGEST)
                }
            }
        }
        VoiceSettings(voiceSlow, onVoiceSlow, onTryVoice, speech, voiceAuto, onVoiceAuto)
        if (canCollect) {
            ContentCard {
                SectionTitle(R.string.settings_messages)
                BodyText(R.string.settings_messages_help)
                Choices {
                    Choice(R.string.settings_messages_yes, consent == Consent.YES) {
                        onConsent(Consent.YES)
                    }
                    Choice(R.string.settings_messages_no, consent != Consent.YES) {
                        onConsent(Consent.NO)
                    }
                }
                PrivacyNotice()
            }
        }
        AboutSettings()
        // Só serve para a demonstração do projeto: discreto e no fim.
        TextButton(
            onClick = onOpenArena,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonMinHeight),
        ) {
            Text(
                text = stringResource(R.string.arena_open),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    GuardTheme {
        SettingsScreen(AppLanguage.PORTUGUESE, {}, true, Consent.YES, {}, {})
    }
}
