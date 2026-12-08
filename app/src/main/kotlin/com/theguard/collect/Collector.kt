package com.theguard.collect

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.privacy.Redactor
import com.theguard.core.rules.RuleBook
import java.util.concurrent.TimeUnit

/** Quanto tempo depois de verificar uma mensagem se pergunta por ela. */
private val QUESTION_DELAY = TimeUnit.HOURS.toMillis(24)

/** Na versão de desenvolvimento a pergunta vem logo, para se poder experimentar. */
private val QUESTION_DELAY_DEBUG = TimeUnit.MINUTES.toMillis(1)

/** Passado este tempo a pessoa já não se lembra: não se pergunta e apaga-se o excerto. */
internal val QUESTION_EXPIRY = TimeUnit.DAYS.toMillis(30)

internal const val SNIPPET_CHARS = 90

private val whitespace = Regex("""\s+""")

private val knownRules: Set<String> = RuleBook.rules.map { it.id }.toSet()

/**
 * Decide o que se guarda e o que se pergunta. Nada sai do telemóvel sem a pessoa ter dito que
 * sim, e a mensagem passa sempre pelo [Redactor] antes.
 *
 * @param questionDelayMillis quanto se espera antes de perguntar "era uma burla?".
 */
class Collector(
    private val store: CollectionStore,
    private val sink: SampleSink,
    private val questionDelayMillis: Long = QUESTION_DELAY,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** Falso sem base de dados: a app não pergunta nem envia nada. */
    val available: Boolean get() = sink.available

    var consent: Consent? by mutableStateOf(store.consent())
        private set

    /** A mensagem por que se está a perguntar, ou nulo. */
    var question: SentSample? by mutableStateOf(null)
        private set

    /** A pessoa acabou de responder: mostra-se o agradecimento. */
    var thanked: Boolean by mutableStateOf(false)
        private set

    /** Ao abrir a app: acaba o que ficou por enviar quando não havia internet. */
    fun resume() {
        if (sink.available && store.usedDatabase()) sink.resume()
    }

    /** Escolher "não" também apaga da base de dados o que este telemóvel já enviou. */
    fun choose(choice: Consent) {
        store.saveConsent(choice)
        consent = choice
        if (choice == Consent.NO) {
            store.samples().forEach { sink.delete(it.id) }
            store.saveSamples(emptyList())
            question = null
            thanked = false
        }
    }

    /** Chamado a cada análise em "Isto é burla?". */
    fun onAnalyzed(message: String, result: Analysis) {
        if (!sink.available || consent != Consent.YES) return
        val (alert, signals, notes) = when (result) {
            is Analysis.Alert -> Triple(true, result.signals, result.notes)
            is Analysis.NoAlert -> Triple(false, result.weakSignals, result.notes)
            // Vazia ou só emoji: não há nada para aprender.
            is Analysis.Unreadable -> return
        }
        val text = Redactor.redact(message)
        if (text.isEmpty()) return
        val samples = store.samples()
        val fingerprint = text.hashCode()
        if (samples.any { it.fingerprint == fingerprint }) return

        // Só identificadores de regras: os sinais de outro detetor podem ser palavras da mensagem,
        // que não passaram pela limpeza, e a base de dados recusava-os.
        val rules = signals.map { it.id }.filter { it in knownRules }
        val sample = Sample(text, alert, rules, InputNote.HAS_LINK in notes)
        val id = sink.send(sample)
        store.markDatabaseUsed()
        val sent = SentSample(id, fingerprint, clock(), snippetOf(text))
        store.saveSamples(samples + sent)
        thanked = false
    }

    /** Chamado quando o ecrã de início aparece: há alguma mensagem por que perguntar? */
    fun lookForQuestion() {
        if (!sink.available || consent != Consent.YES) return
        val now = clock()
        // Os excertos antigos deixam de fazer falta: não ficam no telemóvel.
        val samples = store.samples().map {
            if (now - it.sentAtMillis > QUESTION_EXPIRY) it.copy(snippet = null) else it
        }
        store.saveSamples(samples)
        // Depois de uma resposta, espera-se antes de perguntar outra vez, mesmo que a app tenha
        // sido fechada entretanto.
        val answered = store.answeredAtMillis()
        if (answered != null && now - answered < questionDelayMillis) return
        thanked = false
        question = samples.lastOrNull {
            it.snippet != null && now - it.sentAtMillis >= questionDelayMillis
        }
    }

    fun answer(feedback: Feedback) {
        val asked = question ?: return
        sink.answer(asked.id, feedback)
        store.saveSamples(
            store.samples().map { if (it.id == asked.id) it.copy(snippet = null) else it },
        )
        store.saveAnsweredAtMillis(clock())
        question = null
        thanked = true
    }

    private fun snippetOf(text: String): String =
        text.replace(whitespace, " ").take(SNIPPET_CHARS).trimEnd { it.isHighSurrogate() }
}

private var shared: Collector? = null

/** Um só para toda a app: duas janelas (por exemplo depois de partilhar) vêem o mesmo. */
fun collectorFor(context: Context): Collector = shared ?: run {
    val app = context.applicationContext
    val debuggable = app.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    Collector(
        store = PreferencesCollectionStore(app),
        sink = databaseSink(app),
        questionDelayMillis = if (debuggable) QUESTION_DELAY_DEBUG else QUESTION_DELAY,
    ).also { shared = it }
}
