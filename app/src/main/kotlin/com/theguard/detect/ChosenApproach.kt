package com.theguard.detect

import android.content.Context
import com.theguard.arena.readBundledModel
import com.theguard.core.bayes.ModelFile
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Detector
import com.theguard.core.detect.ExplainedDetector
import com.theguard.core.rules.RuleDetector

/** As duas abordagens que o projeto compara. */
enum class Approach { RULES, NAIVE_BAYES }

/**
 * A abordagem que decide no ecrã "Isto é burla?". Escolhida pela execução única no conjunto de
 * teste, a 21/12/2026, com a regra de decisão escrita antes (`docs/decisoes/0009`, passo 1): o
 * Naive Bayes detetou 38 de 50 burlas e as regras 23 de 50 (`resultados/teste.txt`). Daqui saem o
 * detetor do ecrã e o texto da arena que diz qual se usa.
 *
 * Com o Naive Bayes, os motivos mostrados vêm das regras ([ExplainedDetector]): o veredito é o do
 * Naive Bayes, igual ao medido no teste, e a pessoa nunca vê palavras da mensagem como motivo
 * (`docs/decisoes/0026`).
 *
 * A recolha não depende desta escolha: guarda só identificadores de regras, que são os motivos
 * que a app mostra. O motivo geral do Naive Bayes não é uma regra e não vai: num alerta sem
 * nenhuma regra a lista vai vazia, a base de dados aceita-a e as regras do Firestore ficam como
 * estão.
 */
val CHOSEN_APPROACH: Approach = Approach.NAIVE_BAYES

/**
 * O detetor de [approach]. [readModel] dá o texto do modelo treinado e só é chamado no Naive
 * Bayes: com as regras não se lê nenhum ficheiro.
 *
 * Com o Naive Bayes, é ele que decide e as regras que explicam ([ExplainedDetector]).
 *
 * @throws IllegalArgumentException se o modelo estiver mal formado.
 */
fun detectorFor(approach: Approach, readModel: () -> String): Detector = when (approach) {
    Approach.RULES -> RuleDetector()
    Approach.NAIVE_BAYES -> ExplainedDetector(
        decider = NaiveBayesDetector(ModelFile.read(readModel())),
        explainer = RuleDetector(),
    )
}

/**
 * O detetor escolhido em [CHOSEN_APPROACH], com o modelo que a app traz.
 *
 * @throws java.io.IOException no Naive Bayes, se o ficheiro do modelo não existir.
 */
fun chosenDetector(context: Context): Detector =
    detectorFor(CHOSEN_APPROACH) { readBundledModel(context) }
