package com.theguard.core.rules

import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.model.Dataset
import com.theguard.core.model.Label
import com.theguard.core.model.Message
import com.theguard.core.text.TextPreparer
import java.io.File
import kotlin.system.exitProcess

/** Limiares mostrados lado a lado, para ver o que se ganha e se perde com cada um. */
private val comparedThresholds = 2..5

/**
 * Programa de linha de comandos para afinar as regras: `./gradlew :core:ruleReport`.
 *
 * Lê SÓ o conjunto de desenvolvimento. Não tem forma de ler o teste: o teste corre uma única
 * vez, na Fase 9. Mostra identificadores, nunca o texto das mensagens.
 */
fun main(args: Array<String>) {
    val root = File(args.firstOrNull() ?: "data")
    val messages = when (val result = DatasetLoader.load(root, setOf(Dataset.DEVELOPMENT))) {
        is LoadResult.Invalid -> {
            println("Dados com ${result.errors.size} erro(s); corrigir com :core:validateData.")
            exitProcess(1)
        }
        is LoadResult.Valid -> result.messages.getValue(Dataset.DEVELOPMENT)
    }

    val samples = Samples(
        scams = messages.filter { it.label == Label.SCAM },
        legitimate = messages.filter { it.label == Label.LEGITIMATE },
    )

    printPerRule(samples)
    printPerThreshold(samples)
    printCurrent(samples)
}

private class Samples(val scams: List<Message>, val legitimate: List<Message>)

/** O que um detetor erra: burlas que deixa passar e legítimas que assinala. */
private class Outcome(val missed: List<Message>, val falseAlarms: List<Message>)

private fun evaluate(detector: RuleDetector, samples: Samples): Outcome {
    val analyzer = MessageAnalyzer(detector)
    fun alerts(message: Message) = analyzer.analyze(message.text) is Analysis.Alert
    return Outcome(samples.scams.filterNot(::alerts), samples.legitimate.filter(::alerts))
}

private fun summary(outcome: Outcome, samples: Samples): String =
    "${samples.scams.size - outcome.missed.size} burlas detetadas, " +
        "${outcome.falseAlarms.size} falsos alarmes"

/** Para cada regra: onde dispara e o que aconteceria se não existisse. */
private fun printPerRule(samples: Samples) {
    fun timesFired(rule: Rule, group: List<Message>) =
        group.count { rule.matcher.matches(TextPreparer.prepare(it.text)) }

    println(
        "Regra (peso): burlas ${samples.scams.size} | legitimas ${samples.legitimate.size}" +
            " | sem esta regra",
    )
    for (rule in RuleBook.rules) {
        val without = evaluate(RuleDetector(RuleBook.rules - rule), samples)
        println(
            "- ${rule.id} (${rule.weight}): ${timesFired(rule, samples.scams)} | " +
                "${timesFired(rule, samples.legitimate)} | ${summary(without, samples)}",
        )
    }
    println()
}

private fun printPerThreshold(samples: Samples) {
    for (threshold in comparedThresholds) {
        val outcome = evaluate(RuleDetector(threshold = threshold), samples)
        println("Com limiar $threshold: ${summary(outcome, samples)}")
    }
    println()
}

/** Resultado de todas as regras juntas, com o limiar atual. */
private fun printCurrent(samples: Samples) {
    val outcome = evaluate(RuleDetector(), samples)

    println("Limiar atual: ${RuleDetector.ALERT_THRESHOLD} pontos")
    println("Burlas detetadas: ${samples.scams.size - outcome.missed.size} de ${samples.scams.size}")
    println("Falsos alarmes: ${outcome.falseAlarms.size} de ${samples.legitimate.size}")
    println("Burlas que escapam: ${idList(outcome.missed)}")
    println("Legitimas com alarme: ${idList(outcome.falseAlarms)}")
    println("(* = caso dificil)")
}

private fun idList(messages: List<Message>): String =
    if (messages.isEmpty()) "nenhuma"
    else messages.joinToString { if (it.hard) "${it.id}*" else it.id }
