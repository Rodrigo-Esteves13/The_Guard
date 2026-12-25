package com.theguard.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

// Abaixo disto, uma cor é escura: com letra branca por cima, lê-se bem.
private const val DARK_BAND = 0.1f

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
        "pergunta na caixa de confirmação" to (colors.onSurface to colors.surfaceContainerHigh),
    )

    /** O que se tem de ver e não é texto. */
    private fun shapePairs(colors: ColorScheme): Map<String, Pair<Color, Color>> = mapOf(
        "barra do guia" to (colors.primary to colors.secondaryContainer),
        "desenho e barra nos botões do início" to (colors.primary to colors.surface),
        "contorno do campo da mensagem" to (colors.outline to colors.background),
        // Os botões secundários têm contorno: sem ele confundiam-se com os cartões.
        "contorno de um botão secundário no fundo" to (colors.outline to colors.background),
        "contorno de um botão secundário num cartão" to (colors.outline to colors.surfaceContainer),
        "contorno de um botão secundário no cartão neutro" to (colors.outline to colors.surfaceVariant),
        "contorno de um botão secundário no seu fundo" to (colors.outline to colors.secondaryContainer),
        "opção escolhida nas definições" to (colors.primary to colors.surfaceContainer),
        // "É mesmo da família?" e "Já caí numa burla": em tom claro, só o contorno os separa.
        "contorno de um percurso no início" to (colors.outline to colors.background),
        "contorno de um botão na caixa de confirmação" to
            (colors.outline to colors.surfaceContainerHigh),
    )

    /** O cartão de alerta, com as suas cores próprias. */
    private fun alertTextPairs(alert: AlertColors): Map<String, Pair<Color, Color>> = mapOf(
        "título na faixa do alerta" to (alert.onBand to alert.band),
        "texto no corpo do alerta" to (alert.onBody to alert.body),
        "aviso de link" to (alert.linkAccent to alert.linkBox),
        "explicação na caixa do link" to (alert.onLinkBox to alert.linkBox),
    )

    private fun alertShapePairs(alert: AlertColors): Map<String, Pair<Color, Color>> = mapOf(
        "contorno da caixa do link" to (alert.linkAccent to alert.body),
    )

    private val alertModes = listOf("claro" to LightAlertColors, "escuro" to DarkAlertColors)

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
    fun `o alerta le-se bem no modo claro e no escuro`() {
        for ((mode, alert) in alertModes) {
            for ((name, pair) in alertTextPairs(alert)) {
                val value = contrast(pair.first, pair.second)
                assertTrue("$mode, $name: $value", value >= minimumContrast)
            }
            for ((name, pair) in alertShapePairs(alert)) {
                val value = contrast(pair.first, pair.second)
                assertTrue("$mode, $name: $value", value >= minimumShapeContrast)
            }
        }
    }

    @Test
    fun `o alerta tem o mesmo desenho nos dois modos`() {
        for ((mode, alert) in alertModes) {
            // Faixa vermelha forte com letra branca.
            assertEquals(mode, Color.White, alert.onBand)
            assertTrue("$mode: faixa vermelha", alert.band.red > 2 * alert.band.green)
            assertTrue("$mode: faixa forte", alert.band.luminance() < DARK_BAND)
            // O corpo também é vermelho, e a caixa do link não é mais escura do que ele.
            assertTrue("$mode: corpo vermelho", alert.body.red > alert.body.green)
            assertTrue("$mode: caixa do link", alert.linkBox.luminance() >= alert.body.luminance())
        }
    }

    @Test
    fun `o fundo da janela e o fundo da app`() {
        fun windowBackground(name: String): Int {
            val xml = File("src/main/res/values/colors.xml").readText()
            val hex = Regex("""name="$name">#([0-9A-Fa-f]{6})<""")
                .find(xml)!!.groupValues[1]
            return (0xFF000000 or hex.toLong(16)).toInt()
        }

        assertEquals(LightColors.background.toArgb(), windowBackground("window_background"))
        assertEquals(DarkColors.background.toArgb(), windowBackground("window_background_dark"))
        // Sem pasta "night": no arranque a janela é clara mesmo com o telemóvel em modo escuro.
        assertFalse(File("src/main/res/values-night").exists())
    }
}
