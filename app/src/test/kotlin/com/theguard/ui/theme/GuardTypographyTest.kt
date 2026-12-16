package com.theguard.ui.theme

import org.junit.Assert.assertTrue
import org.junit.Test

private const val SMALLEST_SP = 18f

/** Nenhum estilo de letra que a app use pode ficar pequeno. */
class GuardTypographyTest {
    @Test
    fun `todos os estilos usados tem pelo menos 18 sp`() {
        val typography = guardTypography()
        val used = mapOf(
            // A etiqueta do campo da mensagem quando há texto: o Material usa este.
            "bodySmall" to typography.bodySmall,
            "bodyMedium" to typography.bodyMedium,
            "bodyLarge" to typography.bodyLarge,
            "titleMedium" to typography.titleMedium,
            "titleLarge" to typography.titleLarge,
            "headlineSmall" to typography.headlineSmall,
            "headlineMedium" to typography.headlineMedium,
        )
        for ((name, style) in used) {
            assertTrue("$name: ${style.fontSize}", style.fontSize.value >= SMALLEST_SP)
        }
    }
}
