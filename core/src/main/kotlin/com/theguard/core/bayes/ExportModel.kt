package com.theguard.core.bayes

import com.theguard.core.data.DatasetLoader
import com.theguard.core.data.LoadResult
import com.theguard.core.model.Dataset
import java.io.File
import kotlin.system.exitProcess

private const val WRITE = "write"
private const val CHECK = "check"

/**
 * `./gradlew :core:exportModel` treina o Naive Bayes com as mensagens de desenvolvimento e
 * grava o modelo no ficheiro que a app traz. `./gradlew :core:checkModel` só confirma que esse
 * ficheiro está em dia.
 *
 * Lê SÓ o desenvolvimento. O conjunto de teste nunca entra no treino.
 */
fun main(args: Array<String>) {
    val (dataRoot, target, mode) = args.toList().also {
        require(it.size == 3) { "uso: <pasta data> <ficheiro do modelo> <$WRITE ou $CHECK>" }
    }
    val loaded = DatasetLoader.load(File(dataRoot), setOf(Dataset.DEVELOPMENT))
    val messages = when (val result = loaded) {
        is LoadResult.Invalid -> {
            println("Dados com ${result.errors.size} erro(s); corrigir com :core:validateData.")
            exitProcess(1)
        }
        is LoadResult.Valid -> result.messages.getValue(Dataset.DEVELOPMENT)
    }
    val expected = ModelFile.write(NaiveBayesModel.train(messages))
    val file = File(target)

    when (mode) {
        WRITE -> {
            file.parentFile?.mkdirs()
            file.writeText(expected, Charsets.UTF_8)
            println("Modelo gravado em ${file.path} (${messages.size} mensagens).")
        }
        CHECK -> {
            // O git no Windows pode trocar o fim de linha: não é uma diferença do modelo.
            val current = file.takeIf { it.isFile }?.readText(Charsets.UTF_8)?.replace("\r\n", "\n")
            if (current == expected) {
                println("O modelo da app está em dia.")
            } else {
                println("O modelo da app está desatualizado: correr :core:exportModel.")
                exitProcess(1)
            }
        }
        else -> {
            println("Modo desconhecido: $mode (use $WRITE ou $CHECK).")
            exitProcess(1)
        }
    }
}
