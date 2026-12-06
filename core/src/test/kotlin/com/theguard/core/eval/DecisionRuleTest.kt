package com.theguard.core.eval

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DecisionRuleTest {
    /** Resultado com 50 burlas e 50 legítimas. */
    private fun result(detected: Int, falseAlarms: Int) =
        ConfusionMatrix(detected, 50 - detected, falseAlarms, 50 - falseAlarms)

    private fun decide(rules: ConfusionMatrix, bayes: ConfusionMatrix): Pair<Approach, Int> {
        val decision = DecisionRule.decide(rules, bayes)
        return decision.choice to decision.step
    }

    @Test
    fun `passo 1 no limite - mais 3 burlas e mais 5 falsos alarmes`() {
        assertEquals(Approach.BAYES to 1, decide(result(40, 5), result(43, 10)))
        assertEquals(Approach.RULES to 1, decide(result(43, 10), result(40, 5)))
    }

    @Test
    fun `mais 6 falsos alarmes ja nao ganha por detetar mais`() {
        assertEquals(Approach.RULES to 3, decide(result(40, 5), result(45, 11)))
        assertEquals(Approach.BAYES to 3, decide(result(45, 11), result(40, 5)))
    }

    @Test
    fun `mais 2 burlas nao chega - com falsos alarmes parecidos ficam as regras`() {
        assertEquals(Approach.RULES to 2, decide(result(40, 7), result(42, 5)))
        assertEquals(Approach.RULES to 2, decide(result(40, 5), result(40, 7)))
    }

    @Test
    fun `sem diferenca nas burlas ganha quem tem menos falsos alarmes`() {
        assertEquals(Approach.BAYES to 3, decide(result(40, 8), result(40, 5)))
        assertEquals(Approach.RULES to 3, decide(result(40, 5), result(41, 8)))
    }

    @Test
    fun `detetar mais e ter menos falsos alarmes decide no passo 1`() {
        assertEquals(Approach.BAYES to 1, decide(result(30, 15), result(45, 2)))
    }

    @Test
    fun `nao compara resultados de conjuntos diferentes`() {
        assertThrows(IllegalArgumentException::class.java) {
            DecisionRule.decide(result(40, 5), ConfusionMatrix(8, 2, 1, 9))
        }
    }
}
