package com.theguard.core.data

import com.theguard.core.model.Dataset
import com.theguard.core.model.Label
import java.io.File
import kotlin.system.exitProcess

/**
 * Programa de linha de comandos: valida os conjuntos que já existem em `data/` e mostra
 * contagens. Nunca mostra o texto das mensagens.
 */
fun main(args: Array<String>) {
    val root = File(args.firstOrNull() ?: "data")
    val present = Dataset.entries.filter { File(root, it.folderName).isDirectory }.toSet()
    if (present.isEmpty()) {
        val folders = Dataset.entries.joinToString(" ou ") { it.folderName }
        println("Sem dados: criar em ${root.path} a pasta $folders.")
        exitProcess(1)
    }

    when (val result = DatasetLoader.load(root, present)) {
        is LoadResult.Invalid -> {
            println("Dados com ${result.errors.size} erro(s):")
            result.errors.forEach { println("- $it") }
            exitProcess(1)
        }
        is LoadResult.Valid -> result.messages.forEach { (dataset, messages) ->
            val scams = messages.count { it.label == Label.SCAM }
            val hard = messages.count { it.hard }
            val authors = messages.map { it.author }.distinct().sorted()
            println(
                "${dataset.folderName}: ${messages.size} mensagens, $scams burlas, " +
                    "${messages.size - scams} legitimas, $hard dificeis, " +
                    "autores: ${authors.joinToString()}",
            )
        }
    }
}
