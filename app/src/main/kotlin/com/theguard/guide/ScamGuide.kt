package com.theguard.guide

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Passos do guia "Já caí numa burla", pela ordem em que se mostram. */
enum class ScamStep {
    STOP,
    CALL_BANK,
    ASK_FOR_HELP,
    // Antes das palavras-passe: num aparelho com a aplicação do burlão não se escrevem novas.
    CHECK_DEVICE,
    CHANGE_PASSWORDS,
    KEEP_EVIDENCE,
    REPORT,
    SECOND_SCAM,
}

/**
 * Em que passo vai o guia. Cada mudança é logo guardada, para a pessoa voltar ao mesmo passo
 * mesmo que feche a app a meio.
 */
class ScamGuide(private val store: ProgressStore) {
    var step: ScamStep by mutableStateOf(savedStep())
        private set

    /** Número do passo, a contar de 1. */
    val number: Int get() = step.ordinal + 1

    val total: Int get() = ScamStep.entries.size

    val isFirst: Boolean get() = step == ScamStep.entries.first()

    val isLast: Boolean get() = step == ScamStep.entries.last()

    fun next() = moveTo(step.ordinal + 1)

    fun previous() = moveTo(step.ordinal - 1)

    /** Volta ao primeiro passo e apaga o que estava guardado. */
    fun restart() {
        step = ScamStep.entries.first()
        store.save(null)
    }

    /** Lê outra vez o que está guardado: outra janela da app pode ter mudado o passo. */
    fun reload() {
        step = savedStep()
    }

    private fun moveTo(index: Int) {
        step = ScamStep.entries[index.coerceIn(0, ScamStep.entries.lastIndex)]
        store.save(step.name)
    }

    /** Um nome desconhecido (por exemplo, de uma versão antiga) leva ao primeiro passo. */
    private fun savedStep(): ScamStep {
        val saved = store.load()
        return ScamStep.entries.firstOrNull { it.name == saved } ?: ScamStep.entries.first()
    }
}
