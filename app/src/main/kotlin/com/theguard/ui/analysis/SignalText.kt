package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.bayes.BayesTokenizer
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Signal

// O detetor (no core) não sabe em que língua está o telemóvel: dá o identificador de cada
// motivo, e é aqui que se escolhe o texto da app. Assim a deteção não muda com a língua.

/** Motivos sem palavras da mensagem: um texto para cada identificador. */
private val fixedReasons: Map<String, Int> = mapOf(
    "new-number" to R.string.reason_new_number,
    "mbway-receive" to R.string.reason_mbway_receive,
    "asks-for-code" to R.string.reason_asks_for_code,
    "remote-access" to R.string.reason_remote_access,
    "blackmail" to R.string.reason_blackmail,
    "phone-excuse" to R.string.reason_phone_excuse,
    "mentions-code" to R.string.reason_mentions_code,
    "prize-or-refund" to R.string.reason_prize_or_refund,
    "easy-money" to R.string.reason_easy_money,
    "upfront-fee" to R.string.reason_upfront_fee,
    "threat" to R.string.reason_threat,
    "asks-for-data" to R.string.reason_asks_for_data,
    "by-mistake" to R.string.reason_by_mistake,
    "has-link" to R.string.reason_has_link,
    "urgency" to R.string.reason_urgency,
    "money" to R.string.reason_money,
    NaiveBayesDetector.WORD_ID_PREFIX + BayesTokenizer.LINK to R.string.reason_bayes_link,
    NaiveBayesDetector.WORD_ID_PREFIX + BayesTokenizer.NUMBER to R.string.reason_bayes_number,
    NaiveBayesDetector.generalReason.id to R.string.reason_bayes_general,
    NaiveBayesDetector.noKnownWords.id to R.string.reason_bayes_unknown,
)

/**
 * A linha a mostrar (e a ler) para um motivo. Um identificador sem texto na app mostra o motivo
 * que o detetor trouxe, em português: nunca fica uma linha vazia.
 */
internal fun signalLine(signal: Signal): Line {
    val fixed = fixedReasons[signal.id]
    return when {
        fixed != null -> Line.Resource(fixed)
        signal.id.startsWith(NaiveBayesDetector.WORD_ID_PREFIX) -> Line.Resource(
            id = R.string.reason_bayes_word,
            args = listOf(signal.id.removePrefix(NaiveBayesDetector.WORD_ID_PREFIX)),
        )
        else -> Line.Plain(signal.reason)
    }
}
