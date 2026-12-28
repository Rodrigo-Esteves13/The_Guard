package com.theguard.clipboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val NOW = 1_000_000_000L

class FreshCopyTest {
    private fun fresh(
        isText: Boolean = true,
        sensitive: Boolean = false,
        copiedAt: Long = NOW - 1,
        handledUpTo: Long = 0,
    ) = isFreshCopy(isText, sensitive, copiedAt, handledUpTo, NOW)

    @Test
    fun `texto acabado de copiar e novo`() {
        assertTrue(fresh())
        assertTrue(fresh(copiedAt = NOW - FRESH_COPY_MILLIS))
    }

    @Test
    fun `copia antiga, do futuro ou sem hora nao e nova`() {
        assertFalse(fresh(copiedAt = NOW - FRESH_COPY_MILLIS - 1))
        assertFalse(fresh(copiedAt = NOW + 1))
        assertFalse(fresh(copiedAt = 0))
    }

    @Test
    fun `a mesma copia nao conta duas vezes`() {
        assertFalse(fresh(copiedAt = NOW - 1, handledUpTo = NOW - 1))
        assertTrue(fresh(copiedAt = NOW, handledUpTo = NOW - 1))
    }

    @Test
    fun `imagem ou senha marcada nao se le`() {
        assertFalse(fresh(isText = false))
        assertFalse(fresh(sensitive = true))
    }

    @Test
    fun `senha, numero, nome ou morada curta nao parecem mensagem`() {
        listOf("", "   ", "Tr0ub4dor&3", "a1b2c3d4e5f6g7", "912 000 000", "Rua das Flores 12 Porto", "654321", "Maria Silva")
            .forEach { assertFalse(it, looksLikeMessage(it)) }
    }

    @Test
    fun `uma frase ou so um endereco parecem mensagem`() {
        assertTrue(looksLikeMessage("Ola mae, mudei de numero"))
        assertTrue(looksLikeMessage("Levas o pao para o jantar?"))
        assertTrue(looksLikeMessage("http://exemplo-entregas.top/x"))
    }

    @Test
    fun `a pedido, uma mensagem curta ou so um endereco podem verificar-se`() {
        listOf("Liga-me ja", "Ola avo", "Ola mae, mudei de numero", "http://exemplo-entregas.top/x")
            .forEach { assertTrue(it, canBeMessage(it, sensitive = false)) }
    }

    @Test
    fun `a pedido, uma palavra sozinha, um codigo ou um numero nao se verificam`() {
        listOf("Tr0ub4dor&3", "a1b2c3d4e5f6g7", "482 913", "912 000 000", "!?", "\uD83D\uDE00 \uD83D\uDE00")
            .forEach { assertFalse(it, canBeMessage(it, sensitive = false)) }
    }

    @Test
    fun `marcada como senha so se verifica se for mesmo uma mensagem`() {
        assertFalse(canBeMessage("gato azul", sensitive = true))
        assertTrue(canBeMessage("Ola mae, mudei de numero", sensitive = true))
    }
}
