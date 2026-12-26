package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.bayes.BayesTokenizer
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Signal
import com.theguard.core.text.TextPreparer
import java.text.Normalizer
import java.util.Locale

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

// Os mesmos invisíveis que a preparação do texto tira, para não partirem palavras.
private val InvisibleChars = Regex("""\p{Cf}+""")
private val Marks = Regex("""\p{Mn}""")

// "nº" e "n.º" são uma palavra só; o resto são letras (com os acentos) e algarismos.
private val RawWord =
    Regex("""(?<![\p{L}\p{N}])[Nn]\.?[º°]|[\p{L}\p{M}\p{N}]+""")

/**
 * Como cada palavra está escrita em [message], em minúsculas, pela forma sem acentos com que o
 * detetor a conta. O Naive Bayes dá "numero" e a pessoa escreveu "número": mostra-se o que ela
 * escreveu. Se aparecer das duas formas, fica a acentuada. Só muda o que se mostra.
 */
internal fun originalForms(message: String): Map<String, String> {
    val forms = mutableMapOf<String, String>()
    val text = message.take(TextPreparer.MAX_RAW_CHARS).replace(InvisibleChars, "")
    RawWord.findAll(text).forEach { match ->
        val shown = Normalizer.normalize(match.value, Normalizer.Form.NFC).lowercase(Locale.ROOT)
        val key = TextPreparer.normalize(match.value)
        val known = forms[key]
        if (known == null || !hasAccent(known) && hasAccent(shown)) forms[key] = shown
    }
    return forms
}

private fun hasAccent(word: String): Boolean =
    Marks.containsMatchIn(Normalizer.normalize(word, Normalizer.Form.NFD))

/**
 * A linha a mostrar (e a ler) para um motivo. Um identificador sem texto na app mostra o motivo
 * que o detetor trouxe, em português: nunca fica uma linha vazia.
 */
internal fun signalLine(signal: Signal, forms: Map<String, String> = emptyMap()): Line {
    val fixed = fixedReasons[signal.id]
    return when {
        fixed != null -> Line.Resource(fixed)
        signal.id.startsWith(NaiveBayesDetector.WORD_ID_PREFIX) -> Line.Resource(
            id = R.string.reason_bayes_word,
            args = signal.id.removePrefix(NaiveBayesDetector.WORD_ID_PREFIX).let { word ->
                listOf(forms[word] ?: word)
            },
        )
        else -> Line.Plain(signal.reason)
    }
}
