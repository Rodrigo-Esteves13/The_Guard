package com.theguard.core.data

import com.theguard.core.model.Dataset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Usa uma pasta temporária: nunca lê a pasta `data/` do repositório. */
class DatasetLoaderTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun write(dataset: Dataset, name: String, content: String): File {
        val folder = File(temp.root, dataset.folderName).apply { mkdirs() }
        return File(folder, name).apply { writeText(content) }
    }

    private fun writeValidTestSet() = write(Dataset.TEST, "A2.txt", "### A2-01 burla\nzeta")

    private fun errors(): List<DataError> {
        val result = DatasetLoader.load(temp.root)
        assertTrue(result.toString(), result is LoadResult.Invalid)
        return (result as LoadResult.Invalid).errors
    }

    private fun assertSingleError(fragment: String) {
        val errors = errors()
        assertEquals(errors.toString(), 1, errors.size)
        assertTrue(errors.single().problem, fragment in errors.single().problem)
    }

    @Test
    fun `le os dois conjuntos separados`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nalfa")
        write(Dataset.DEVELOPMENT, ".gitkeep", "")
        writeValidTestSet()

        val result = DatasetLoader.load(temp.root) as LoadResult.Valid

        assertEquals(listOf("A1-01"), result.messages[Dataset.DEVELOPMENT]?.map { it.id })
        assertEquals(listOf("A2-01"), result.messages[Dataset.TEST]?.map { it.id })
    }

    @Test
    fun `pedir so o desenvolvimento nao le o teste`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nalfa")
        write(Dataset.TEST, "A2.txt", "isto estaria errado")

        val result = DatasetLoader.load(temp.root, setOf(Dataset.DEVELOPMENT))

        assertEquals(setOf(Dataset.DEVELOPMENT), (result as LoadResult.Valid).messages.keys)
    }

    @Test
    fun `identificador repetido entre ficheiros do mesmo conjunto`() {
        write(Dataset.DEVELOPMENT, "a.txt", "### A1-01 burla\nalfa")
        write(Dataset.DEVELOPMENT, "b.txt", "### a1-01 burla\nbeta")
        writeValidTestSet()

        assertSingleError("identificador repetido")
    }

    @Test
    fun `identificador repetido entre conjuntos`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A2-01 burla\nalfa")
        writeValidTestSet()

        assertSingleError("identificador repetido")
    }

    @Test
    fun `texto repetido no mesmo ficheiro`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nalfa\n### A1-02 burla\nalfa")
        writeValidTestSet()

        assertSingleError("texto repetido")
    }

    @Test
    fun `texto repetido entre conjuntos, ignorando maiusculas e espacos`() {
        val first = write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nGama   delta")
        write(Dataset.TEST, "A2.txt", "### A2-01 legitima\ngama\nDELTA")

        val error = errors().single()

        assertTrue(error.source.endsWith("A2.txt"))
        assertTrue(error.problem, "A2-01 repete A1-01" in error.problem)
        assertTrue(error.problem, first.path in error.problem)
        assertTrue("o erro não mostra o texto", "delta" !in error.toString().lowercase())
    }

    @Test
    fun `texto igual com acentos codificados de formas diferentes e repetido`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nnão")
        write(Dataset.TEST, "A2.txt", "### A2-01 burla\nnão")

        assertSingleError("texto repetido")
    }

    @Test
    fun `um erro num ficheiro invalida tudo`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "### A1-01 burla\nalfa")
        write(Dataset.DEVELOPMENT, "A3.txt", "")
        writeValidTestSet()

        assertSingleError("ficheiro vazio")
    }

    @Test
    fun `pasta em falta e erro`() {
        writeValidTestSet()

        assertSingleError("não existe")
    }

    @Test
    fun `pasta sem ficheiros e erro`() {
        File(temp.root, Dataset.DEVELOPMENT.folderName).mkdirs()
        writeValidTestSet()

        assertSingleError("não tem ficheiros")
    }

    @Test
    fun `ficheiro com outra extensao e erro`() {
        write(Dataset.DEVELOPMENT, "A1.docx", "### A1-01 burla\nalfa")
        writeValidTestSet()

        assertSingleError("só são aceites")
    }

    @Test
    fun `ficheiro que nao esta em UTF-8 e erro`() {
        write(Dataset.DEVELOPMENT, "A1.txt", "")
            .writeBytes("### A1-01 burla\nnão".toByteArray(Charsets.ISO_8859_1))
        writeValidTestSet()

        assertSingleError("UTF-8")
    }
}
