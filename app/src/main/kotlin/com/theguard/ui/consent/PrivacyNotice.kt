package com.theguard.ui.consent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.theguard.R
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.ItemSpacing

/** O que a lei pede que se diga sobre os dados, pela ordem em que se lê. */
private val PrivacyLines = listOf(
    R.string.privacy_who,
    R.string.privacy_what,
    R.string.privacy_why,
    R.string.privacy_where,
    R.string.privacy_how_long,
    R.string.privacy_rights,
)

/**
 * "Como tratamos os seus dados": fechado até a pessoa carregar, para não encher o ecrã. Aparece na
 * pergunta sobre guardar mensagens e nas Definições.
 *
 * O botão é só texto sublinhado, para não parecer uma terceira resposta ao lado de "Sim" e "Não".
 */
@Composable
fun PrivacyNotice(modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
        TextButton(
            onClick = { open = !open },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ButtonMinHeight),
        ) {
            Text(
                text = stringResource(if (open) R.string.privacy_close else R.string.privacy_open),
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
            )
        }
        if (open) {
            PrivacyLines.forEach { BodyText(it) }
            OwnerContact()
        }
    }
}

/** O contacto do autor. Não aparece enquanto o texto `owner_contact` estiver vazio. */
@Composable
internal fun OwnerContact() {
    val contact = stringResource(R.string.owner_contact)
    if (contact.isNotBlank()) {
        Text(
            text = stringResource(R.string.about_contact, contact),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
