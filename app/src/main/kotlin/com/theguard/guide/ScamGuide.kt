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

/** Resposta à pergunta "O que aconteceu?", que escolhe os passos que fazem falta. */
enum class Situation(val steps: List<ScamStep>) {
    PAID(
        listOf(
            ScamStep.STOP,
            ScamStep.CALL_BANK,
            ScamStep.ASK_FOR_HELP,
            ScamStep.KEEP_EVIDENCE,
            ScamStep.REPORT,
            ScamStep.SECOND_SCAM,
        ),
    ),
    GAVE_DATA(
        listOf(
            ScamStep.STOP,
            ScamStep.CALL_BANK,
            ScamStep.ASK_FOR_HELP,
            ScamStep.CHANGE_PASSWORDS,
            ScamStep.KEEP_EVIDENCE,
            ScamStep.REPORT,
            ScamStep.SECOND_SCAM,
        ),
    ),
    ONLY_REPLIED(
        listOf(
            ScamStep.STOP,
            ScamStep.ASK_FOR_HELP,
            ScamStep.KEEP_EVIDENCE,
            ScamStep.REPORT,
            ScamStep.SECOND_SCAM,
        ),
    ),

    // Instalou uma aplicação, fez várias coisas ou não sabe: todos os passos.
    OTHER(ScamStep.entries.toList()),
}

// Separa a situação do passo no valor guardado, por exemplo "PAID:CALL_BANK".
private const val SEPARATOR = ":"

/**
 * Em que ponto vai o guia: primeiro a pergunta "O que aconteceu?", depois só os passos dessa
 * situação. Cada mudança é logo guardada, para a pessoa voltar ao mesmo passo mesmo que feche a
 * app a meio.
 */
class ScamGuide(private val store: ProgressStore) {
    // Nulo enquanto falta responder à pergunta.
    private var situation by mutableStateOf<Situation?>(null)

    var step: ScamStep by mutableStateOf(ScamStep.entries.first())
        private set

    init {
        reload()
    }

    /** Verdadeiro enquanto falta responder a "O que aconteceu?". */
    val asksSituation: Boolean get() = situation == null

    // Na pergunta ainda não se sabe a situação: conta como a que tem todos os passos.
    private val steps: List<ScamStep> get() = (situation ?: Situation.OTHER).steps

    /** Número do passo dentro dos passos desta situação, a contar de 1. Na pergunta é 0. */
    val number: Int get() = if (asksSituation) 0 else steps.indexOf(step) + 1

    /** Quantos passos tem esta situação. */
    val total: Int get() = steps.size

    /** Verdadeiro só na pergunta "O que aconteceu?", que é o início do guia. */
    val isFirst: Boolean get() = asksSituation

    val isLast: Boolean get() = !asksSituation && step == steps.last()

    /** Responde à pergunta e mostra o primeiro passo dessa situação. */
    fun choose(situation: Situation) {
        this.situation = situation
        step = situation.steps.first()
        save()
    }

    fun next() {
        if (asksSituation) return
        step = steps[(steps.indexOf(step) + 1).coerceAtMost(steps.lastIndex)]
        save()
    }

    /** Recua um passo. No primeiro passo volta à pergunta, para se poder escolher outra. */
    fun previous() {
        if (asksSituation) return
        val index = steps.indexOf(step)
        if (index <= 0) {
            restart()
        } else {
            step = steps[index - 1]
            save()
        }
    }

    /** Volta à pergunta e apaga o que estava guardado. */
    fun restart() {
        situation = null
        step = ScamStep.entries.first()
        store.save(null)
    }

    /** Lê outra vez o que está guardado: outra janela da app pode ter mudado o passo. */
    fun reload() {
        val saved = parse(store.load())
        situation = saved?.first
        step = saved?.second ?: ScamStep.entries.first()
    }

    private fun save() {
        store.save("${situation?.name}$SEPARATOR${step.name}")
    }

    /**
     * Situação e passo de um valor guardado. Um valor antigo, só com o nome do passo, vale como
     * [Situation.OTHER] nesse passo. Um valor desconhecido dá nulo: o guia mostra a pergunta.
     */
    private fun parse(saved: String?): Pair<Situation, ScamStep>? {
        if (saved == null) return null
        val parts = saved.split(SEPARATOR)
        val situation = when (parts.size) {
            1 -> Situation.OTHER
            2 -> Situation.entries.firstOrNull { it.name == parts[0] }
            else -> null
        }
        val step = ScamStep.entries.firstOrNull { it.name == parts.last() }
        if (situation == null || step == null || step !in situation.steps) return null
        return situation to step
    }
}
