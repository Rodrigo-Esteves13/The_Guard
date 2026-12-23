package com.theguard.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.StringRes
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
import com.theguard.family.CallProblem
import com.theguard.family.PickPhoneNumber
import com.theguard.family.PickedContact
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.SavedRelative
import com.theguard.family.forgetFirst
import com.theguard.family.openContacts
import com.theguard.family.readPickedContact
import com.theguard.family.saveRelative
import com.theguard.family.saveSecondRelative
import com.theguard.family.startChange
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ConfirmDialog
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.announced

/** Os textos de um dos dois cartões: cada pessoa tem o seu, com as mesmas perguntas. */
private class SlotTexts(
    @StringRes val title: Int,
    @StringRes val help: Int,
    @StringRes val choose: Int,
    @StringRes val change: Int,
    @StringRes val forget: Int,
    @StringRes val changeQuestion: Int,
    @StringRes val forgetQuestion: Int,
)

private val FirstTexts = SlotTexts(
    title = R.string.settings_relative,
    help = R.string.settings_relative_help,
    choose = R.string.settings_relative_choose,
    change = R.string.settings_relative_change,
    forget = R.string.settings_relative_forget,
    changeQuestion = R.string.settings_relative_change_question,
    forgetQuestion = R.string.settings_relative_forget_question,
)

private val SecondTexts = SlotTexts(
    title = R.string.second_title,
    help = R.string.second_help,
    choose = R.string.second_choose,
    change = R.string.second_change,
    forget = R.string.second_forget,
    changeQuestion = R.string.second_change_question,
    forgetQuestion = R.string.second_forget_question,
)

/**
 * Escolher, trocar ou apagar o familiar a quem se liga com um só toque e, com ele guardado, uma
 * segunda pessoa, opcional, para quando a primeira não atende. Sem primeira, a segunda não aparece.
 */
@Composable
internal fun RelativeSettings() {
    val context = LocalContext.current
    val store = remember { PreferencesRelativeStore(context) }
    var first by remember { mutableStateOf(store.load()) }
    var second by remember { mutableStateOf(store.loadSecond()) }
    fun reload() {
        first = store.load()
        second = store.loadSecond()
    }

    RelativeCard(
        texts = FirstTexts.copyForgetQuestion(
            if (second == null) R.string.settings_relative_forget_question else R.string.second_forget_first_question,
        ),
        saved = first,
        save = { saveRelative(it, store) },
        forget = { forgetFirst(store) },
        onChanged = ::reload,
    )
    if (first != null) {
        RelativeCard(
            texts = SecondTexts,
            saved = second,
            save = { saveSecondRelative(it, store) },
            forget = { store.forgetSecond() },
            onChanged = ::reload,
        )
    }
}

private fun SlotTexts.copyForgetQuestion(@StringRes question: Int) = SlotTexts(
    title, help, choose, change, forget, changeQuestion, question,
)

/** Um cartão de pessoa: o que está guardado, escolher ou trocar (com pergunta) e apagar (com pergunta). */
@Composable
private fun RelativeCard(
    texts: SlotTexts,
    saved: SavedRelative?,
    save: (PickedContact?) -> CallProblem?,
    forget: () -> Unit,
    onChanged: () -> Unit,
) {
    val context = LocalContext.current
    // O texto do erro a mostrar, ou nulo.
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }
    var asksForget by rememberSaveable { mutableStateOf(false) }
    var asksChange by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        // Nulo: voltou atrás sem escolher.
        if (contact != null) {
            val failed = save(readPickedContact(context, contact))
            problem = failed?.let(::problemText)
            onChanged()
        }
    }

    fun openPicker() {
        problem = if (picker.openContacts()) null else R.string.settings_relative_no_contacts
    }

    ContentCard {
        SectionTitle(texts.title)
        BodyText(texts.help)
        Column(modifier = Modifier.announced()) {
            if (saved != null) {
                Text(
                    text = stringResource(R.string.settings_relative_saved, saved.name, saved.number),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
        BigTonalButton(
            text = if (saved == null) texts.choose else texts.change,
            // Trocar pergunta primeiro: um toque sem querer não apaga a pessoa que lá estava.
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
                text = texts.forget,
                onClick = { asksForget = true },
            )
        }
    }
    if (asksChange) {
        ConfirmDialog(
            question = texts.changeQuestion,
            confirm = R.string.settings_relative_change_yes,
            onConfirm = ::openPicker,
            onDismiss = { asksChange = false },
        )
    }
    if (asksForget) {
        ConfirmDialog(
            question = texts.forgetQuestion,
            confirm = R.string.settings_relative_forget_yes,
            onConfirm = {
                forget()
                problem = null
                onChanged()
            },
            onDismiss = { asksForget = false },
        )
    }
}

/** O texto do erro de guardar um contacto. */
@StringRes
private fun problemText(problem: CallProblem): Int = when (problem) {
    CallProblem.SAME_PERSON -> R.string.second_problem_same
    // Só um contacto sem número chega aqui; "sem telefone" é de ligar, não de guardar.
    CallProblem.NO_NUMBER, CallProblem.NO_PHONE_APP -> R.string.call_problem_no_number
}
