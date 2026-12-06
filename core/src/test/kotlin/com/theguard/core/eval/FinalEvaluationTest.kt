package com.theguard.core.eval

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

/**
 * A execução no teste, ensaiada numa pasta temporária. Os textos são marcas sem sentido
 * ("alfa 1", "beta 2"): nada aqui vem do conjunto de teste verdadeiro nem o imita.
 */
class FinalEvaluationTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val version = CodeVersion(commit = "abc123", testDataCommit = "def456", clean = true)
    private val date = LocalDate.of(2026, 1, 31)

    private fun repository(
        scams: Int = FinalEvaluation.EXPECTED_SCAMS,
        hardCases: Int = FinalEvaluation.EXPECTED_HARD,
        authors: List<String> = listOf("A1", "A2", "A3"),
    ): File {
        val root = folder.newFolder()
        File(root, "data/desenvolvimento").mkdirs()
        File(root, "data/teste").mkdirs()
        File(root, "data/desenvolvimento/a0.txt").writeText(
            "### A0-1 burla\nalfa um\n### A0-2 burla\nalfa dois\n" +
                "### A0-3 legitima\nbeta um\n### A0-4 legitima\nbeta dois\n",
        )
        val total = scams + FinalEvaluation.EXPECTED_LEGITIMATE
        val content = (1..total).joinToString("") { number ->
            val author = authors[number % authors.size]
            val label = if (number <= scams) "burla" else "legitima"
            val hard = if (number <= hardCases) " dificil" else ""
            val word = if (number <= scams) "alfa" else "beta"
            "### $author-$number $label$hard\n$word $number\n"
        }
        File(root, "data/teste/todos.txt").writeText(content)
        return root
    }

    private fun resultFile(root: File) = File(root, FinalEvaluation.RESULT_PATH)

    private fun run(root: File, confirmation: String = "sim", code: CodeVersion? = version) =
        FinalEvaluation.run(root, confirmation, code, date)

    private fun reasons(run: FinalRun): List<String> = (run as FinalRun.Refused).reasons

    @Test
    fun `escreve o resultado com data, versao, medidas e decisao`() {
        val root = repository()

        val report = (run(root) as FinalRun.Done).report

        assertEquals(report, resultFile(root).readText())
        assertTrue(report, "Data: 2026-01-31" in report)
        assertTrue(report, "Versão do código: abc123" in report)
        assertTrue(report, "Último commit que alterou o teste: def456" in report)
        assertTrue(report, "autores A1, A2, A3" in report)
        // O detetor falso aqui são os dados: as regras não conhecem "alfa", o Naive Bayes sim.
        assertTrue(report, "burlas detetadas 0 de 50" in report)
        assertTrue(report, "burlas detetadas 50 de 50" in report)
        assertTrue(report, "Fica: Naive Bayes" in report)
    }

    @Test
    fun `o resultado nunca mostra o texto das mensagens`() {
        val report = (run(repository()) as FinalRun.Done).report

        assertFalse(report, "alfa" in report)
        assertFalse(report, "beta" in report)
    }

    // Nos três testes seguintes a pasta não tem dados: se fossem lidos antes do bloqueio,
    // apareceria um erro sobre eles e `single` falhava.

    @Test
    fun `nao corre segunda vez`() {
        val root = folder.newFolder()
        resultFile(root).parentFile.mkdirs()
        resultFile(root).writeText("primeiro resultado")

        val reason = reasons(run(root)).single()

        assertTrue(reason, "só se corre uma vez" in reason)
        assertEquals("primeiro resultado", resultFile(root).readText())
    }

    @Test
    fun `sem confirmacao nem chega a ler os dados`() {
        val empty = folder.newFolder()

        for (confirmation in listOf("", "nao", "SIM")) {
            val reason = reasons(run(empty, confirmation)).single()

            assertTrue(reason, "confirmação" in reason)
        }
    }

    @Test
    fun `recusa com alteracoes sem commit ou sem git`() {
        val empty = folder.newFolder()

        val dirty = reasons(run(empty, code = version.copy(clean = false))).single()
        val noGit = reasons(run(empty, code = null)).single()

        assertTrue(dirty, "sem commit" in dirty)
        assertTrue(noGit, "git" in noGit)
        assertFalse(resultFile(empty).exists())
    }

    @Test
    fun `recusa um teste com contagens diferentes das planeadas`() {
        val root = repository(scams = 49)

        val reason = reasons(run(root)).single()

        assertTrue(reason, "49 burlas" in reason)
        assertFalse(resultFile(root).exists())
    }

    @Test
    fun `recusa um numero de casos dificeis diferente do planeado`() {
        val root = repository(hardCases = 19)

        val reason = reasons(run(root)).single()

        assertTrue(reason, "19 casos difíceis" in reason)
        assertFalse(resultFile(root).exists())
    }

    @Test
    fun `recusa menos de tres autores`() {
        val root = repository(authors = listOf("A1", "A2"))

        val reason = reasons(run(root)).single()

        assertTrue(reason, "2 autores" in reason)
        assertFalse(resultFile(root).exists())
    }

    @Test
    fun `recusa mensagens de teste de um autor do desenvolvimento`() {
        val root = repository(authors = listOf("A0", "A1", "A2", "A3"))
        // Os números do teste começam em 1; evitar repetir os identificadores do desenvolvimento.
        File(root, "data/desenvolvimento/a0.txt").writeText(
            "### A0-901 burla\nalfa um\n### A0-902 legitima\nbeta um\n",
        )

        val reason = reasons(run(root)).single()

        assertTrue(reason, "A0" in reason)
        assertFalse(resultFile(root).exists())
    }

    @Test
    fun `recusa dados com erros`() {
        val root = repository()
        File(root, "data/teste/mau.txt").writeText("sem cabeçalho\n")

        val reason = reasons(run(root)).single()

        assertTrue(reason, "erro" in reason)
        assertFalse(resultFile(root).exists())
    }
}
