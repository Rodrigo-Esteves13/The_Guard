package com.theguard.core.eval

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.bayes.NaiveBayesModel
import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.model.Dataset
import com.theguard.core.rules.RuleDetector
import java.io.File
import kotlin.system.exitProcess

/**
 * `./gradlew :core:compare`: compara as duas abordagens nas mensagens de desenvolvimento.
 *
 * Lê SÓ o desenvolvimento. O conjunto de teste tem um comando próprio, que corre uma vez.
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

    val rules = RuleDetector()
    val trainedOnAll = NaiveBayesDetector(NaiveBayesModel.train(messages))
    val (rulesTime, bayesTime) = medianMicros(messages, listOf(rules, trainedOnAll))
    val results = listOf(
        ApproachResult("Regras", evaluate(messages, rules), rulesTime),
        ApproachResult("Naive Bayes", crossValidate(messages), bayesTime),
    )

    println("Desenvolvimento: ${messages.size} mensagens")
    println(warnings(messages.map { it.author }.distinct().size))
    println()
    print(ReportText.build(results))
}

/** O que quem lê os números tem de saber antes de os comparar. */
private fun warnings(authors: Int): String = """
    |ATENÇÃO: os números das duas abordagens não são comparáveis entre si.
    |- Regras: afinadas a olhar para estas mensagens, por isso o resultado é otimista.
    |- Naive Bayes: validação cruzada em $DEFAULT_FOLDS grupos (nunca testa o que viu).
    |- Autores destas mensagens: $authors. O estilo de quem escreveu ajuda o Naive Bayes.
    |- A decisão sai só da execução única no conjunto de teste.
    |- Os tempos são do computador, não do telemóvel.
""".trimMargin()
