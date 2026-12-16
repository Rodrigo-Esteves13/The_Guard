package com.theguard.arena

import android.content.Context
import com.theguard.core.bayes.ModelFile
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Arena
import com.theguard.core.rules.RuleDetector

/**
 * O ficheiro, em `assets/`, com o Naive Bayes já treinado: só contagens de palavras. Gera-se com
 * `./gradlew :core:exportModel`, a partir dos dados de desenvolvimento.
 */
const val MODEL_ASSET = "bayes-model.txt"

/**
 * As duas abordagens prontas a comparar, a partir do texto do ficheiro do modelo.
 *
 * @throws IllegalArgumentException se o ficheiro estiver mal formado.
 */
fun arenaFrom(modelText: String): Arena =
    Arena(rules = RuleDetector(), bayes = NaiveBayesDetector(ModelFile.read(modelText)))

/**
 * O texto do modelo que a app traz.
 *
 * @throws java.io.IOException se o ficheiro não existir.
 */
fun readBundledModel(context: Context): String =
    context.assets.open(MODEL_ASSET).use { it.readBytes().toString(Charsets.UTF_8) }

/**
 * Lê o modelo que a app traz.
 *
 * @throws java.io.IOException se o ficheiro não existir.
 * @throws IllegalArgumentException se o ficheiro estiver mal formado.
 */
fun loadBundledArena(context: Context): Arena = arenaFrom(readBundledModel(context))
