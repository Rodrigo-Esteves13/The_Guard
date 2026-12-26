package com.theguard.incidents

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.theguard.core.detect.Analysis

/** Passando disto, sai o aviso mais antigo. */
const val INCIDENT_LIMIT = 50

/**
 * O registo de avisos (ver a decisão 0032). Os ecrãs veem as mudanças sozinhos.
 *
 * @param clock a hora atual em milissegundos.
 */
class IncidentLog(
    private val store: IncidentStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** Os avisos, do mais recente para o mais antigo. */
    var incidents: List<Incident> by mutableStateOf(decodeIncidents(store.load()))
        private set

    val pendingCount: Int get() = incidents.count { it.pending }

    // Só em memória, para analisar duas vezes a mesma mensagem (voltar ao campo e carregar outra
    // vez em "Analisar") não dar dois avisos. Nem isto vai para o telemóvel.
    private var lastRecorded: Int? = null

    /**
     * Chamado a cada verificação a sério, em "Isto é burla?". Só um alerta fica registado, e só com
     * a hora e os identificadores das regras: [message] não é guardada.
     */
    fun onAnalyzed(message: String, result: Analysis) {
        if (result !is Analysis.Alert) return
        val fingerprint = message.trim().hashCode()
        if (fingerprint == lastRecorded) return
        lastRecorded = fingerprint
        val added = Incident(
            id = (incidents.maxOfOrNull { it.id } ?: 0) + 1,
            atMillis = clock(),
            ruleIds = storableRules(result.signals.map { it.id }),
        )
        update((listOf(added) + incidents).take(INCIDENT_LIMIT))
    }

    fun resolve(id: Long, resolution: Resolution) {
        val now = clock()
        update(
            incidents.map {
                if (it.id == id) it.copy(resolution = resolution, resolvedAtMillis = now) else it
            },
        )
    }

    /**
     * "Mudar resposta", para quem carregou por engano: o aviso volta a ficar por resolver. A marca
     * da partilha sai, porque o resumo que se enviou já não corresponde.
     */
    fun reopen(id: Long) {
        update(
            incidents.map {
                if (it.id == id && !it.pending) {
                    it.copy(resolution = null, resolvedAtMillis = null, summaryShared = false)
                } else {
                    it
                }
            },
        )
    }

    /** A folha "Partilhar" abriu com o resumo destes avisos. */
    fun markShared(ids: Set<Long>) {
        update(incidents.map { if (it.id in ids) it.copy(summaryShared = true) else it })
    }

    /** "Apagar registo". */
    fun clear() {
        lastRecorded = null
        update(emptyList())
    }

    private fun update(changed: List<Incident>) {
        incidents = changed
        store.save(if (changed.isEmpty()) null else encodeIncidents(changed))
    }
}

private var shared: IncidentLog? = null

/** Um só para toda a app: duas janelas (por exemplo depois de partilhar) vêem o mesmo. */
fun incidentLogFor(context: Context): IncidentLog = shared ?: IncidentLog(
    PreferencesIncidentStore(context.applicationContext),
).also { shared = it }
