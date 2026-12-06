package com.theguard.core.eval

import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.bayes.NaiveBayesModel
import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.model.Dataset
import com.theguard.core.model.Label
import com.theguard.core.model.Message
import com.theguard.core.rules.RuleBook
import com.theguard.core.rules.RuleDetector
import java.io.File
import java.io.IOException
import java.time.LocalDate
import kotlin.system.exitProcess

/** O que identifica o código e os dados usados na execução. */
data class CodeVersion(
    val commit: String,
    val testDataCommit: String,
    /** Sem alterações por fazer commit: o [commit] descreve mesmo o que correu. */
    val clean: Boolean,
)

sealed interface FinalRun {
    data class Done(val report: String) : FinalRun

    data class Refused(val reasons: List<String>) : FinalRun
}

/**
 * A execução única no conjunto de teste.
 *
 * Os detetores vão como estão: as regras do [RuleBook] com o limiar da app, e o Naive Bayes
 * treinado só no desenvolvimento. O relatório nunca mostra o texto das mensagens.
 */
object FinalEvaluation {
    /** Onde fica o resultado, a partir da raiz do repositório. */
    const val RESULT_PATH = "resultados/teste.txt"

    /** O que é preciso escrever em `-Pconfirmar=` para a execução correr. */
    const val CONFIRMATION = "sim"

    const val EXPECTED_SCAMS = 50
    const val EXPECTED_LEGITIMATE = 50
    const val EXPECTED_HARD = 20
    const val MIN_AUTHORS = 3

    fun run(
        repository: File,
        confirmation: String,
        version: CodeVersion?,
        date: LocalDate,
    ): FinalRun {
        val resultFile = File(repository, RESULT_PATH)
        val blockers = buildList {
            if (confirmation != CONFIRMATION) {
                add("falta a confirmação: juntar -Pconfirmar=$CONFIRMATION ao comando")
            }
            if (resultFile.exists()) {
                add("já existe $RESULT_PATH: o teste só se corre uma vez")
            }
            if (version == null) {
                add("não foi possível ler no git a versão do código e do teste")
            } else if (!version.clean) {
                add("há alterações sem commit: fazer commit antes de correr o teste")
            }
        }
        // Com um bloqueio, o conjunto de teste nem chega a ser lido.
        if (version == null || blockers.isNotEmpty()) return FinalRun.Refused(blockers)

        val both = setOf(Dataset.DEVELOPMENT, Dataset.TEST)
        val messages = when (val loaded = DatasetLoader.load(File(repository, "data"), both)) {
            is LoadResult.Invalid -> return FinalRun.Refused(
                listOf("os dados têm ${loaded.errors.size} erro(s): ver :core:validateData"),
            )
            is LoadResult.Valid -> loaded.messages
        }
        val development = messages.getValue(Dataset.DEVELOPMENT)
        val test = messages.getValue(Dataset.TEST)

        val problems = testSetProblems(development, test)
        if (problems.isNotEmpty()) return FinalRun.Refused(problems)

        val report = report(development, test, version, date)
        resultFile.parentFile.mkdirs()
        resultFile.writeText(report)
        return FinalRun.Done(report)
    }

    /** O conjunto de teste tem de ser o que foi planeado, antes de se medir alguma coisa. */
    private fun testSetProblems(development: List<Message>, test: List<Message>): List<String> {
        val scams = test.count { it.label == Label.SCAM }
        val legitimate = test.size - scams
        val hard = test.count { it.hard }
        val authors = test.map { it.author }.toSet()
        val shared = authors intersect development.map { it.author }.toSet()

        return buildList {
            if (scams != EXPECTED_SCAMS || legitimate != EXPECTED_LEGITIMATE) {
                add(
                    "o teste tem $scams burlas e $legitimate legítimas, em vez de " +
                        "$EXPECTED_SCAMS e $EXPECTED_LEGITIMATE",
                )
            }
            if (hard != EXPECTED_HARD) {
                add("o teste tem $hard casos difíceis, em vez de $EXPECTED_HARD")
            }
            if (authors.size < MIN_AUTHORS) {
                add("o teste tem ${authors.size} autores, são precisos $MIN_AUTHORS")
            }
            if (shared.isNotEmpty()) {
                add("há autores do desenvolvimento no teste: ${shared.sorted().joinToString()}")
            }
        }
    }

    private fun report(
        development: List<Message>,
        test: List<Message>,
        version: CodeVersion,
        date: LocalDate,
    ): String {
        val rules = RuleDetector()
        val bayes = NaiveBayesDetector(NaiveBayesModel.train(development))
        val (rulesTime, bayesTime) = medianMicros(test, listOf(rules, bayes))
        val rulesResult =
            ApproachResult(Approach.RULES.displayName, evaluate(test, rules), rulesTime)
        val bayesResult =
            ApproachResult(Approach.BAYES.displayName, evaluate(test, bayes), bayesTime)
        val decision = DecisionRule.decide(
            rulesResult.predictions.confusionMatrix(),
            bayesResult.predictions.confusionMatrix(),
        )
        val authors = test.map { it.author }.distinct().sorted().joinToString()

        return buildString {
            appendLine("Execução única no conjunto de teste")
            appendLine("Data: $date")
            appendLine("Versão do código: ${version.commit}")
            appendLine("Último commit que alterou o teste: ${version.testDataCommit}")
            appendLine(
                "Regras: ${RuleBook.rules.size}, alerta a partir de " +
                    "${RuleDetector.ALERT_THRESHOLD} pontos",
            )
            appendLine(
                "Naive Bayes: treinado em ${development.size} mensagens de desenvolvimento, " +
                    "limiar ${NaiveBayesDetector.DECISION_THRESHOLD}",
            )
            appendLine(
                "Teste: ${test.size} mensagens, ${test.count { it.label == Label.SCAM }} " +
                    "burlas, ${test.count { it.hard }} difíceis, autores $authors",
            )
            appendLine("Os tempos são do computador, não do telemóvel.")
            appendLine()
            append(ReportText.build(listOf(rulesResult, bayesResult)))
            appendLine()
            appendLine("== Decisão, pela regra escrita antes do teste ==")
            appendLine("Fica: ${decision.choice.displayName}")
            appendLine("Passo ${decision.step}: ${decision.reason}.")
        }
    }
}

/** Corre um comando git que só lê; devolve nulo se falhar. Os erros do git aparecem. */
private fun git(repository: File, vararg arguments: String): String? =
    try {
        val process = ProcessBuilder(listOf("git") + arguments)
            .directory(repository)
            .redirectError(ProcessBuilder.Redirect.INHERIT)
            .start()
        val output = process.inputStream.bufferedReader().readText().trim()
        if (process.waitFor() == 0) output else null
    } catch (e: IOException) {
        null
    }

private fun readVersion(repository: File): CodeVersion? {
    val commit = git(repository, "rev-parse", "HEAD") ?: return null
    // Só o identificador do commit: não mostra nada do que está nos ficheiros. Vazio quer
    // dizer que o teste nunca foi para um commit, e sem isso não está congelado.
    val testDataCommit = git(repository, "log", "-1", "--format=%H", "--", "data/teste")
        ?.takeIf { it.isNotEmpty() } ?: return null
    val changes = git(repository, "status", "--porcelain") ?: return null
    return CodeVersion(commit, testDataCommit, clean = changes.isEmpty())
}

/**
 * `./gradlew :core:finalEvaluation -Pconfirmar=sim`: mede as duas abordagens no conjunto de
 * teste, aplica a regra de decisão e guarda o relatório. Corre uma única vez.
 */
fun main(args: Array<String>) {
    val repository = File(args.getOrElse(0) { "." })
    val confirmation = args.getOrElse(1) { "" }
    val version = readVersion(repository)

    when (val run = FinalEvaluation.run(repository, confirmation, version, LocalDate.now())) {
        is FinalRun.Done -> {
            print(run.report)
            println()
            println("Guardado em ${FinalEvaluation.RESULT_PATH}.")
        }
        is FinalRun.Refused -> {
            println("A execução no teste não correu:")
            run.reasons.forEach { println("- $it") }
            exitProcess(1)
        }
    }
}
