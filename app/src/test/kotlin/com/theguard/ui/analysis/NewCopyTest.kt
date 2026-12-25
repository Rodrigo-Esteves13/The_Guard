package com.theguard.ui.analysis

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val ANALYZED = 1_000L

class NewCopyTest {
    @Test
    fun `copiado antes da analise nao conta`() {
        assertFalse(copiedSince(isText = true, copiedAt = ANALYZED - 1, analyzedAt = ANALYZED))
        assertFalse(copiedSince(isText = true, copiedAt = ANALYZED, analyzedAt = ANALYZED))
    }

    @Test
    fun `texto copiado depois da analise conta`() {
        assertTrue(copiedSince(isText = true, copiedAt = ANALYZED + 1, analyzedAt = ANALYZED))
    }

    @Test
    fun `sem hora da analise ou da copia nao conta`() {
        assertFalse(copiedSince(isText = true, copiedAt = ANALYZED, analyzedAt = null))
        assertFalse(copiedSince(isText = true, copiedAt = 0, analyzedAt = ANALYZED))
    }

    @Test
    fun `uma imagem copiada depois nao conta`() {
        assertFalse(copiedSince(isText = false, copiedAt = ANALYZED + 1, analyzedAt = ANALYZED))
    }
}
