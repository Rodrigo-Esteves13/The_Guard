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

    /** Já se verificou uma mensagem a sério (não vazia nem só emoji) neste telemóvel. */
    var checkedMessage: Boolean by mutableStateOf(store.checkedMessage())
        private set

    /**
     * Se é altura de perguntar se se podem guardar mensagens: há base de dados, ainda não houve
     * resposta, e a pessoa já verificou uma mensagem, por isso já viu para que serve a app.
     */
    val asksConsent: Boolean get() = sink.available && consent == null && checkedMessage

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

    /**
     * Chamado a cada análise em "Isto é burla?". Devolve o identificador da mensagem na base de
     * dados, ou nulo se nada foi enviado (sem autorização, sem base de dados, vazia ou só emoji).
     * Quem analisou guarda-o e entrega-o a [answerNow]: o `Collector` é da app inteira e cada janela
     * tem a sua análise, por isso não há "mensagem atual" aqui.
     */
    fun onAnalyzed(message: String, result: Analysis): String? {
        val (alert, signals, notes) = when (result) {
            is Analysis.Alert -> Triple(true, result.signals, result.notes)
            is Analysis.NoAlert -> Triple(false, result.weakSignals, result.notes)
            // Vazia ou só emoji: não há nada para aprender.
            is Analysis.Unreadable -> return null
        }
        // Lembra-se da primeira verificação útil, para perguntar depois. Não guarda a mensagem.
        if (!checkedMessage) {
            store.markMessageChecked()
            checkedMessage = true
        }
        if (!sink.available || consent != Consent.YES) return null
        val text = Redactor.redact(message)
        if (text.isEmpty()) return null
        val samples = store.samples()
        val fingerprint = text.hashCode()
        val known = samples.firstOrNull { it.fingerprint == fingerprint }
        if (known != null) return known.id

        // Só identificadores de regras: os sinais de outro detetor podem ser palavras da mensagem,
        // que não passaram pela limpeza, e a base de dados recusava-os. O motivo geral do Naive
        // Bayes também fica de fora (não é uma regra): um alerta só com ele vai com a lista vazia.
        val rules = signals.map { it.id }.filter { it in knownRules }
        val sample = Sample(text, alert, rules, InputNote.HAS_LINK in notes)
        val id = sink.send(sample, onRejected = ::forget)
        store.markDatabaseUsed()
        val sent = SentSample(id, fingerprint, clock(), snippetOf(text))
        store.saveSamples(samples + sent)
        thanked = false
        return id
    }

    /**
     * A pessoa confirmou por outro canal e responde já, sobre a mensagem [id] que acabou de verificar
     * (o que [onAnalyzed] devolveu), sem esperar pela pergunta do dia seguinte. Não faz nada sem
     * autorização, sem base de dados, sem [id], se o [id] não é de uma mensagem guardada neste
     * telemóvel ou se essa mensagem já foi respondida (o excerto apaga-se ao responder). Depois de
     * responder, não se pergunta mais por ela.
     */
    fun answerNow(id: String?, feedback: Feedback) {
        if (id == null || !sink.available || consent != Consent.YES) return
        val sample = store.samples().firstOrNull { it.id == id && it.snippet != null } ?: return
        sink.answer(sample.id, feedback)
        store.saveSamples(
            store.samples().map { if (it.id == sample.id) it.copy(snippet = null) else it },
        )
        if (question?.id == sample.id) question = null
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

    /**
     * A base de dados recusou a mensagem: ela não ficou lá, por isso sai da lista do telemóvel e
     * não se pergunta por ela.
     */
    private fun forget(id: String) {
        store.saveSamples(store.samples().filterNot { it.id == id })
        if (question?.id == id) question = null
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
