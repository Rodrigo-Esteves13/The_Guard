package com.theguard.clipboard

import org.junit.Assert.assertEquals
import org.junit.Test

private const val NOW = 1_000_000_000L

/** Quando é que o início mostra "Verificar agora", e com que título. */
class WaitingCopyTest {
    private fun waiting(
        isText: Boolean = true,
        sensitive: Boolean = false,
        copiedAt: Long = NOW - 1,
        checkedAt: Long = 0,
    ) = waitingCopy(isText, sensitive, copiedAt, checkedAt, NOW)

    @Test
    fun `texto copiado ha pouco e por verificar e a mensagem`() {
        assertEquals(WaitingCopy.JUST_COPIED, waiting())
        assertEquals(WaitingCopy.JUST_COPIED, waiting(copiedAt = NOW - FRESH_COPY_MILLIS))
    }

    @Test
    fun `antiga, sem hora, com a hora trocada ou marcada como senha pergunta primeiro`() {
        assertEquals(WaitingCopy.DOUBTFUL, waiting(copiedAt = NOW - FRESH_COPY_MILLIS - 1))
        assertEquals(WaitingCopy.DOUBTFUL, waiting(copiedAt = 0))
        assertEquals(WaitingCopy.DOUBTFUL, waiting(copiedAt = NOW + 1))
        assertEquals(WaitingCopy.DOUBTFUL, waiting(sensitive = true))
    }

    @Test
    fun `uma imagem ou uma copia ja verificada nao mostram o botao`() {
        assertEquals(WaitingCopy.NONE, waiting(isText = false))
        assertEquals(WaitingCopy.NONE, waiting(copiedAt = NOW - 1, checkedAt = NOW - 1))
        // Verificou-se outra antes desta: esta continua à espera.
        assertEquals(WaitingCopy.JUST_COPIED, waiting(copiedAt = NOW - 1, checkedAt = NOW - 2))
    }

    @Test
    fun `sem hora nunca se sabe se ja foi verificada`() {
        assertEquals(WaitingCopy.DOUBTFUL, waiting(copiedAt = 0, checkedAt = 0))
    }
}
