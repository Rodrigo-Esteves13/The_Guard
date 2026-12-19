package com.theguard.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.family.PickPhoneNumber
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.openContacts
import com.theguard.family.readPickedContact
import com.theguard.family.saveRelative
import com.theguard.family.startChange
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ConfirmDialog
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.announced

/** Escolher, trocar ou apagar o familiar a quem se liga com um só toque. */
@Composable
internal fun RelativeSettings() {
    val context = LocalContext.current
    val store = remember { PreferencesRelativeStore(context) }
    var relative by remember { mutableStateOf(store.load()) }
    // O texto do erro a mostrar, ou nulo.
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }
    var asksForget by rememberSaveable { mutableStateOf(false) }
    var asksChange by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        // Nulo: voltou atrás sem escolher.
        if (contact != null) {
            val failed = saveRelative(readPickedContact(context, contact), store)
            problem = if (failed == null) null else R.string.call_problem_no_number
            relative = store.load()
        }
    }

    fun openPicker() {
        problem = if (picker.openContacts()) null else R.string.settings_relative_no_contacts
    }

    ContentCard {
        SectionTitle(R.string.settings_relative)
        BodyText(R.string.settings_relative_help)
        val saved = relative
        Column(modifier = Modifier.announced()) {
            if (saved != null) {
                Text(
                    text = stringResource(R.string.settings_relative_saved, saved.name, saved.number),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        BigTonalButton(
            text = if (saved == null) {
                R.string.settings_relative_choose
            } else {
                R.string.settings_relative_change
            },
            // Trocar pergunta primeiro: um toque sem querer não apaga o familiar que lá estava.
            onClick = { startChange(saved, confirm = { asksChange = true }, pick = ::openPicker) },
            icon = R.drawable.ic_family,
        )
        Column(modifier = Modifier.announced()) {
            problem?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        if (saved != null) {
            BigTonalButton(
                text = R.string.settings_relative_forget,
                onClick = { asksForget = true },
            )
        }
    }
    if (asksChange) {
        ConfirmDialog(
            question = R.string.settings_relative_change_question,
            confirm = R.string.settings_relative_change_yes,
            onConfirm = ::openPicker,
            onDismiss = { asksChange = false },
        )
    }
    if (asksForget) {
        ConfirmDialog(
            question = R.string.settings_relative_forget_question,
            confirm = R.string.settings_relative_forget_yes,
            onConfirm = {
                store.forget()
                relative = null
                problem = null
            },
            onDismiss = { asksForget = false },
        )
    }
}
