package com.theguard.ui.incidents

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.theguard.R
import com.theguard.core.detect.Signal
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.incidents.Incident
import com.theguard.incidents.Resolution
import com.theguard.incidents.SummaryWords
import com.theguard.incidents.incidentSummary
import com.theguard.incidents.stateOf
import com.theguard.share.openShareSheet
import com.theguard.speech.SpeechState
import com.theguard.ui.analysis.SignalList
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ConfirmDialog
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.GuardScreen
import com.theguard.ui.common.ListenControls
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.ScreenHeader
import com.theguard.ui.common.announced
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DATE_PATTERN = "dd/MM/yyyy, HH:mm"

/** A data e a hora de um aviso, no fuso do telemóvel. */
internal fun incidentDate(millis: Long): String =
    SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(Date(millis))

@Composable
private fun summaryWords() = SummaryWords(
    intro = stringResource(R.string.summary_intro),
    item = stringResource(R.string.summary_item),
    end = stringResource(R.string.summary_end),
    pending = stringResource(R.string.incidents_pending),
    scam = stringResource(R.string.incidents_scam),
    genuine = stringResource(R.string.incidents_genuine),
    acted = stringResource(R.string.incidents_acted),
)

/**
 * "Avisos recebidos": os avisos do mais recente para o mais antigo, cada um por resolver ou
 * resolvido. Nenhum tem o texto da mensagem, porque a app não o guarda.
 *
 * @param onResolve a resposta da pessoa a um aviso. "Já paguei ou dei dados" também abre o guia.
 * @param onReopen "Mudar resposta" num aviso já resolvido.
 * @param onShared a folha "Partilhar" abriu com o resumo destes avisos.
 * @param onClear "Apagar registo", já confirmado.
 */
@Composable
fun IncidentsScreen(
    incidents: List<Incident>,
    onResolve: (Long, Resolution) -> Unit,
    onShared: (Set<Long>) -> Unit,
    onReopen: (Long) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    speech: SpeechState = SpeechState.IDLE,
    onListen: (String) -> Unit = {},
    onStopListening: () -> Unit = {},
) {
    val context = LocalContext.current
    var asksClear by rememberSaveable { mutableStateOf(false) }
    var noShare by rememberSaveable { mutableStateOf(false) }
    val words = summaryWords()
    val summary = incidentSummary(incidents, words, ::incidentDate)

    if (asksClear) {
        ConfirmDialog(
            question = R.string.incidents_clear_question,
            confirm = R.string.incidents_clear_yes,
            onConfirm = {
                onStopListening()
                onClear()
            },
            onDismiss = { asksClear = false },
        )
    }

    GuardScreen(modifier = modifier, onBack = onBack) {
        ScreenHeader(
            title = R.string.incidents_title,
            intro = R.string.incidents_intro,
            icon = R.drawable.ic_warning,
        )
        // Sempre no ecrã, para o TalkBack dizer que ficou vazio depois de apagar.
        Column(modifier = Modifier.announced()) {
            if (incidents.isEmpty()) {
                Text(
                    text = stringResource(R.string.incidents_empty),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        if (incidents.isEmpty()) return@GuardScreen
        BigButton(
            text = R.string.incidents_share,
            onClick = {
                onStopListening()
                val opened = openShareSheet(context, summary)
                noShare = !opened
                if (opened) onShared(incidents.map { it.id }.toSet())
            },
            icon = R.drawable.ic_family,
        )
        Column(modifier = Modifier.announced()) {
            if (noShare) {
                Text(
                    text = stringResource(R.string.incidents_share_problem),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        ListenControls(summary, speech, onListen, onStopListening)
        incidents.forEach { incident ->
            key(incident.id) {
                IncidentCard(
                    incident = incident,
                    words = words,
                    onResolve = { onResolve(incident.id, it) },
                    onReopen = {
                        onStopListening()
                        onReopen(incident.id)
                    },
                )
            }
        }
        BigTonalButton(R.string.incidents_clear, onClick = { asksClear = true })
    }
}

/** Um aviso. O estado é texto, sem cor nem visto: "era verdadeira" não é uma aprovação da app. */
@Composable
private fun IncidentCard(
    incident: Incident,
    words: SummaryWords,
    onResolve: (Resolution) -> Unit,
    onReopen: () -> Unit,
) {
    ContentCard {
        Text(
            text = stringResource(R.string.incidents_item, incidentDate(incident.atMillis)),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        // Um aviso dado só pelo Naive Bayes não tem regras: fica o motivo geral.
        val ids = incident.ruleIds.ifEmpty { listOf(NaiveBayesDetector.generalReason.id) }
        SignalList(ids.map { Signal(id = it, reason = it) })
        // Muda quando se responde: o TalkBack diz o estado novo.
        Column(modifier = Modifier.announced()) {
            Text(text = words.stateOf(incident), style = MaterialTheme.typography.titleLarge)
        }
        if (incident.summaryShared) {
            Text(
                text = stringResource(R.string.incidents_shared),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (incident.pending) {
            BigTonalButton(R.string.incidents_answer_scam, { onResolve(Resolution.SCAM) })
            BigTonalButton(R.string.incidents_answer_genuine, { onResolve(Resolution.GENUINE) })
            BigTonalButton(R.string.incidents_answer_acted, { onResolve(Resolution.ACTED) })
        } else {
            // Discreto: serve para emendar um engano.
            QuietButton(R.string.incidents_change, onReopen)
        }
    }
}
