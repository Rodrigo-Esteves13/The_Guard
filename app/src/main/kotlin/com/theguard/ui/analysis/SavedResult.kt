package com.theguard.ui.analysis

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.Signal
import com.theguard.core.rules.RuleBook

// Quando o Android fecha a app enquanto a pessoa está no marcador ou na app de SMS, o resultado
// tem de voltar com ela. Guarda-se só o veredito, os avisos, os identificadores dos motivos
// (as regras, o motivo geral do Naive Bayes e o aviso de palavras desconhecidas) e a hora da
// análise: nunca o texto da mensagem nem as palavras dela. Vai no estado que o Android guarda em memória (não em disco
// nem em preferências) e a explicação de cada motivo vem do livro de regras ou do Naive Bayes.

private const val ALERT = "A"
private const val NO_ALERT = "N"
private const val PART = "|"
private const val ITEM = ","

/** Os motivos que se podem guardar: todos têm texto fixo, sem nada da mensagem. */
private val reasonOf: Map<String, String> =
    RuleBook.rules.associate { it.id to it.reason } +
        listOf(NaiveBayesDetector.generalReason, NaiveBayesDetector.noKnownWords)
            .associate { it.id to it.reason }

private const val PARTS = 3

/** O resultado em texto curto, ou nulo se não há resposta para guardar. */
internal fun saveResult(result: Analysis?, analyzedAt: Long? = null): String? {
    val (kind, signals, notes) = when (result) {
        is Analysis.Alert -> Triple(ALERT, result.signals, result.notes)
        is Analysis.NoAlert -> Triple(NO_ALERT, result.weakSignals, result.notes)
        is Analysis.Unreadable, null -> return null
    }
    // Um sinal sem texto fixo (por exemplo uma palavra do Naive Bayes puro) não se guarda: podia
    // ser texto da mensagem. Sem poder guardar todos, não se guarda o resultado.
    if (signals.any { it.id !in reasonOf }) return null
    return listOfNotNull(
        kind,
        notes.joinToString(ITEM) { it.name },
        signals.joinToString(ITEM) { it.id },
        analyzedAt?.toString(),
    ).joinToString(PART)
}

/** A hora da análise guardada por [saveResult], ou nulo se faltar. */
internal fun savedAnalyzedAt(saved: String?): Long? = saved?.split(PART)?.getOrNull(PARTS)?.toLongOrNull()

/** O resultado guardado por [saveResult], ou nulo se faltar ou não se perceber. */
internal fun loadResult(saved: String?): Analysis? {
    val parts = saved?.split(PART) ?: return null
    if (parts.size !in PARTS..PARTS + 1) return null
    // Com a hora, tem de ser um número.
    if (parts.size > PARTS && parts[PARTS].toLongOrNull() == null) return null
    val notes = parts[1].split(ITEM).filter { it.isNotEmpty() }.map { name ->
        InputNote.entries.firstOrNull { it.name == name } ?: return null
    }.toSet()
    val signals = parts[2].split(ITEM).filter { it.isNotEmpty() }.map { id ->
        Signal(id, reasonOf[id] ?: return null)
    }
    return when (parts[0]) {
        ALERT -> Analysis.Alert(signals, notes)
        NO_ALERT -> Analysis.NoAlert(signals, notes)
        else -> null
    }
}
