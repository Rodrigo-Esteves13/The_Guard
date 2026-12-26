package com.theguard.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.theguard.R
import com.theguard.appearance.TextSize
import com.theguard.appearance.fontScaleFor
import com.theguard.navigation.Screen
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.theme.guardTypography
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val EXACT = 0.001f

/** O tamanho da letra escolhido nas Definições. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class TextSizeTest {
    @get:Rule
    val screen = ScreenRule()

    @Test
    fun `soma-se a do telemovel e nunca passa do dobro`() {
        assertEquals(1.0f, fontScaleFor(1.0f, TextSize.NORMAL), EXACT)
        assertEquals(1.5f, fontScaleFor(1.0f, TextSize.LARGER), EXACT)
        assertEquals(2.0f, fontScaleFor(1.0f, TextSize.LARGEST), EXACT)
        assertEquals(1.95f, fontScaleFor(1.3f, TextSize.LARGER), EXACT)
        assertEquals(2.0f, fontScaleFor(1.3f, TextSize.LARGEST), EXACT)
        // Um telemovel acima do dobro fica como esta.
        assertEquals(2.2f, fontScaleFor(2.2f, TextSize.LARGEST), EXACT)
    }

    @Test
    fun `o texto normal cresce mesmo, e nao so o fator`() {
        var size by mutableStateOf(TextSize.NORMAL)
        lateinit var density: Density
        screen.compose.setContent { GuardTheme(textSize = size) { density = LocalDensity.current } }
        fun pixels(chosen: TextSize): Float {
            size = chosen
            screen.compose.waitForIdle()
            return with(density) { guardTypography().bodyLarge.fontSize.toPx() }
        }

        val normal = pixels(TextSize.NORMAL)

        assertTrue(pixels(TextSize.LARGER) >= normal * 1.25f)
        assertTrue(pixels(TextSize.LARGEST) >= normal * 1.6f)
    }

    @Test
    fun `escolhe-se nas definicoes`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.SETTINGS)
        app.open()

        app.click(R.string.text_size_largest)

        assertEquals(TextSize.LARGEST, app.textSize)
    }
}
