package com.theguard.detect

import android.content.Context
import com.theguard.arena.readBundledModel
import com.theguard.core.bayes.ModelFile
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Detector
import com.theguard.core.rules.RuleDetector

/** As duas abordagens que o projeto compara. */
enum class Approach { RULES, NAIVE_BAYES }

/**
 * A abordagem que o ecrã "Isto é burla?" usa. É o único sítio a mudar depois da execução final
 * no conjunto de teste (regra de decisão em `docs/decisoes/0009`). Daqui saem o detetor do ecrã
 * e o texto da arena que diz qual se usa.
 *
 * A recolha não depende desta escolha: guarda só identificadores de regras, porque os sinais do
 * Naive Bayes trazem palavras da mensagem. Com o Naive Bayes a lista vai vazia, a base de dados
 * aceita-a e as regras do Firestore ficam como estão.
 */
val CHOSEN_APPROACH: Approach = Approach.RULES

/**
 * O detetor de [approach]. [readModel] dá o texto do modelo treinado e só é chamado no Naive
 * Bayes: com as regras não se lê nenhum ficheiro.
 *
 * @throws IllegalArgumentException se o modelo estiver mal formado.
 */
fun detectorFor(approach: Approach, readModel: () -> String): Detector = when (approach) {
    Approach.RULES -> RuleDetector()
    Approach.NAIVE_BAYES -> NaiveBayesDetector(ModelFile.read(readModel()))
}

/**
 * O detetor escolhido em [CHOSEN_APPROACH], com o modelo que a app traz.
 *
 * @throws java.io.IOException no Naive Bayes, se o ficheiro do modelo não existir.
 */
fun chosenDetector(context: Context): Detector =
    detectorFor(CHOSEN_APPROACH) { readBundledModel(context) }
