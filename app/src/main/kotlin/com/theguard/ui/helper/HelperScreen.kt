package com.theguard.ui.helper

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.theguard.R
import com.theguard.family.PickPhoneNumber
import com.theguard.family.openContacts
import com.theguard.family.readPickedContact
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.joinForSpeech
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.announced
import com.theguard.ui.common.spokenPane

/** O que se lê em voz alta, pela ordem do ecrã. */
internal val HelperSpeech = listOf(
    R.string.helper_title,
    R.string.helper_body,
    R.string.helper_note,
)

/**
 * "Quem o ajuda?": explica numa frase para que serve e deixa escolher agora (o mesmo seletor de
 * contactos das Definições) ou mais tarde. Depois de escolher, confirma o nome antes de sair.
 *
 * O botão vem logo a seguir ao texto principal, e "Mais tarde" está preso em baixo, onde as outras
 * páginas têm a saída.
 *
 * @param onPicking verdadeiro enquanto a lista de contactos está aberta. Ela para a app, e isso não
 * pode contar como a pessoa a ter deixado.
 */
@Composable
fun HelperScreen(
    helper: HelperViewModel,
    modifier: Modifier = Modifier,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
    onPicking: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        onPicking(false)
        // Nulo: voltou atrás sem escolher.
        if (contact != null) helper.chosen(readPickedContact(context, contact))
    }
    fun later() {
        onStopListening()
        helper.later()
    }
    GuardScreen(
        modifier = modifier,
        // Substitui o início: a saída está no sítio de sempre, com o nome da resposta. Depois de
        // escolher, sai-se com "Continuar".
        onBack = if (helper.savedName == null) ::later else null,
        exitText = R.string.helper_later,
    ) {
        Text(
            text = stringResource(R.string.helper_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        val name = helper.savedName
        if (name != null) {
            val saved = stringResource(R.string.helper_saved, name)
            Text(
                text = saved,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.spokenPane(saved),
            )
            BigButton(
                text = R.string.helper_continue,
                onClick = {
                    onStopListening()
                    helper.dismissSaved()
                },
            )
            return@GuardScreen
        }
        BodyText(R.string.helper_body)
        BigButton(
            text = R.string.helper_choose,
            onClick = {
                onStopListening()
                onPicking(true)
                if (!picker.openContacts()) {
                    onPicking(false)
                    helper.contactsUnavailable()
                }
            },
            icon = R.drawable.ic_family,
        )
        // Anunciado: carregar e nada acontecer deixava a pessoa sem saber porquê.
        Column(modifier = Modifier.announced()) {
            helper.problem?.let {
                Text(
                    text = stringResource(problemText(it)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        BodyText(R.string.helper_note)
        ListenControls(
            joinForSpeech(HelperSpeech.map { stringResource(it) }),
            speech,
            onListen,
            onStopListening,
        )
    }
}

private fun problemText(problem: HelperProblem): Int = when (problem) {
    HelperProblem.NO_NUMBER -> R.string.call_problem_no_number
    HelperProblem.NO_CONTACTS -> R.string.helper_problem_no_contacts
}
