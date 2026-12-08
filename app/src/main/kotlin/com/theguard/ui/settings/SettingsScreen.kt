package com.theguard.ui.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.theguard.R
import com.theguard.collect.Consent
import com.theguard.language.AppLanguage
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.theme.GuardTheme

/**
 * Definições: a língua e se as mensagens são guardadas. Cada escolha é um botão grande, e o que
 * está escolhido fica a cheio com um visto.
 *
 * @param canCollect falso quando a app não tem base de dados: a segunda parte não aparece.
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
) {
    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(title = R.string.settings_title, icon = R.drawable.ic_settings)
        ContentCard {
            SectionTitle(R.string.settings_language)
            Choice(R.string.language_portuguese, language == AppLanguage.PORTUGUESE) {
                onLanguage(AppLanguage.PORTUGUESE)
            }
            Choice(R.string.language_english, language == AppLanguage.ENGLISH) {
                onLanguage(AppLanguage.ENGLISH)
            }
        }
        if (canCollect) {
            ContentCard {
                SectionTitle(R.string.settings_messages)
                BodyText(R.string.settings_messages_help)
                Choice(R.string.settings_messages_yes, consent == Consent.YES) {
                    onConsent(Consent.YES)
                }
                Choice(R.string.settings_messages_no, consent != Consent.YES) {
                    onConsent(Consent.NO)
                }
            }
        }
    }
}

@Composable
private fun Choice(@StringRes text: Int, chosen: Boolean, onClick: () -> Unit) {
    BigButton(
        text = text,
        onClick = onClick,
        modifier = Modifier.semantics { selected = chosen },
        icon = if (chosen) R.drawable.ic_check else null,
        primary = chosen,
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    GuardTheme {
        SettingsScreen(AppLanguage.PORTUGUESE, {}, true, Consent.YES, {}, {})
    }
}
