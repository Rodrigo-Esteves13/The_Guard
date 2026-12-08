package com.theguard.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** O público inclui pessoas que vêem mal: o texto tem de se destacar bem do fundo. */
class GuardColorsTest {
    // O nível mais exigente das recomendações de acessibilidade para texto (WCAG AAA).
    private val minimumContrast = 7f

    // Para contornos e barras as recomendações pedem 3.
    private val minimumShapeContrast = 3f

    private fun contrast(first: Color, second: Color): Float {
        val (lighter, darker) = listOf(first.luminance(), second.luminance()).sortedDescending()
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /** Cada texto da app e o fundo onde aparece. */
    private fun textPairs(colors: ColorScheme): Map<String, Pair<Color, Color>> = mapOf(
        "texto no fundo" to (colors.onBackground to colors.background),
        "texto num cartão neutro" to (colors.onSurfaceVariant to colors.surfaceVariant),
        "texto no cartão de alerta" to (colors.onErrorContainer to colors.errorContainer),
        "botão principal" to (colors.onPrimary to colors.primary),
        "botão secundário" to (colors.onSecondaryContainer to colors.secondaryContainer),
        "desenho num círculo" to (colors.onPrimaryContainer to colors.primaryContainer),
        "botão só com texto" to (colors.primary to colors.background),
        "aviso de erro" to (colors.error to colors.background),
        "texto secundário no fundo" to (colors.onSurfaceVariant to colors.background),
        "título na faixa do alerta" to (colors.onError to colors.error),
        "texto no cartão de um guia" to (colors.onSurface to colors.surfaceContainer),
        "número do passo no cartão" to (colors.primary to colors.surfaceContainer),
        "aviso de link" to (colors.error to colors.surface),
        "explicação na caixa do link" to (colors.onSurface to colors.surface),
    )

    /** O que se tem de ver e não é texto. */
    private fun shapePairs(colors: ColorScheme): Map<String, Pair<Color, Color>> = mapOf(
        "barra do guia" to (colors.primary to colors.secondaryContainer),
        "desenho e barra nos botões do início" to (colors.primary to colors.surface),
        "contorno do campo da mensagem" to (colors.outline to colors.background),
    )

    private fun assertContrast(minimum: Float, pairs: (ColorScheme) -> Map<String, Pair<Color, Color>>) {
        for ((mode, colors) in listOf("claro" to LightColors, "escuro" to DarkColors)) {
            for ((name, pair) in pairs(colors)) {
                val value = contrast(pair.first, pair.second)
                assertTrue("$mode, $name: $value", value >= minimum)
            }
        }
    }

    @Test
    fun `o texto tem contraste alto no modo claro e no escuro`() {
        assertContrast(minimumContrast, ::textPairs)
    }

    @Test
    fun `a barra e o contorno distinguem-se do fundo`() {
        assertContrast(minimumShapeContrast, ::shapePairs)
    }

    @Test
    fun `o fundo da janela e o fundo da app`() {
        fun windowBackground(folder: String): Int {
            val xml = File("src/main/res/$folder/colors.xml").readText()
            val hex = Regex("""name="window_background">#([0-9A-Fa-f]{6})<""")
                .find(xml)!!.groupValues[1]
            return (0xFF000000 or hex.toLong(16)).toInt()
        }

        assertEquals(LightColors.background.toArgb(), windowBackground("values"))
        assertEquals(DarkColors.background.toArgb(), windowBackground("values-night"))
    }
}
