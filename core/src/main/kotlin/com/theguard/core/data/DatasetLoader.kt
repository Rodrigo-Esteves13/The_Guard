package com.theguard.core.data

import com.theguard.core.model.Dataset
import com.theguard.core.model.Message
import java.io.File
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.text.Normalizer

/** Ou os dados estão todos corretos, ou há erros e não se usa nenhum. */
sealed interface LoadResult {
    data class Valid(val messages: Map<Dataset, List<Message>>) : LoadResult

    data class Invalid(val errors: List<DataError>) : LoadResult
}

/**
 * Lê as pastas de dados e verifica o que só se vê olhando para todos os ficheiros juntos:
 * identificadores e textos repetidos, também entre conjuntos diferentes.
 */
object DatasetLoader {
    private const val FILE_EXTENSION = "txt"

    private val whitespace = Regex("""\s+""")

    /**
     * @param root pasta `data/`, com uma subpasta por conjunto.
     * @param datasets conjuntos a ler. A comparação entre conjuntos só existe se forem
     * pedidos os dois.
     */
    fun load(root: File, datasets: Set<Dataset> = Dataset.entries.toSet()): LoadResult {
        val parsed = mutableMapOf<Dataset, List<ParsedMessage>>()
        val errors = mutableListOf<DataError>()

        // Ordem fixa (desenvolvimento primeiro), para os erros saírem sempre iguais.
        for (dataset in datasets.sorted()) {
            val files = readFolder(File(root, dataset.folderName))
            parsed[dataset] = files.flatMap { it.messages }
            errors += files.flatMap { it.errors }
        }

        val all = parsed.values.flatten()
        errors += findRepeated(all, "identificador repetido") { it.id }
        errors += findRepeated(all, "texto repetido") { comparableText(it.text) }

        return if (errors.isEmpty()) {
            LoadResult.Valid(parsed.mapValues { (_, list) -> list.map { it.message } })
        } else {
            LoadResult.Invalid(errors)
        }
    }

    private fun readFolder(folder: File): List<ParsedFile> {
        fun failure(problem: String) =
            listOf(ParsedFile(emptyList(), listOf(DataError(folder.path, null, problem))))

        val entries = folder.listFiles() ?: return failure("a pasta não existe")
        // Ficheiros começados por ponto (por exemplo .gitkeep) não são dados.
        val files = entries.filterNot { it.name.startsWith(".") }.sortedBy { it.name }
        if (files.isEmpty()) return failure("a pasta não tem ficheiros .$FILE_EXTENSION")
        return files.map(::readFile)
    }

    private fun readFile(file: File): ParsedFile {
        fun failure(problem: String) =
            ParsedFile(emptyList(), listOf(DataError(file.path, null, problem)))

        // Um ficheiro ignorado em silêncio seriam mensagens perdidas.
        if (!file.isFile || !file.extension.equals(FILE_EXTENSION, ignoreCase = true)) {
            return failure("só são aceites ficheiros .$FILE_EXTENSION")
        }
        val content = try {
            // Ao contrário de readText(), este descodificador falha se o ficheiro não for UTF-8.
            Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file.readBytes())).toString()
        } catch (e: CharacterCodingException) {
            return failure("o ficheiro não está em UTF-8: guardar de novo com a codificação UTF-8")
        }
        return MessageFileParser.parse(file.path, content)
    }

    /** Duas mensagens que só diferem em maiúsculas ou espaços contam como a mesma. */
    private fun comparableText(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFC)
            .lowercase()
            .replace(whitespace, " ")
            .trim()

    private fun findRepeated(
        messages: List<ParsedMessage>,
        problem: String,
        key: (Message) -> String,
    ): List<DataError> =
        messages.groupBy { key(it.message) }
            .values
            .flatMap { group ->
                // A primeira ocorrência é aceite; cada uma das seguintes é um erro.
                val first = group.first()
                group.drop(1).map { repeated ->
                    DataError(
                        repeated.source,
                        repeated.line,
                        "$problem: ${repeated.message.id} repete ${first.message.id} " +
                            "(${first.source}, linha ${first.line})",
                    )
                }
            }
}
