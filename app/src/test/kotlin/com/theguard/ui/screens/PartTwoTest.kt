package com.theguard.ui.screens

import com.theguard.R
import com.theguard.navigation.Screen
import com.theguard.ui.analysis.checkedPreview
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class PartTwoTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int) = screen.compose
        .onAllNodes(androidx.compose.ui.test.hasText(string(text)))
        .fetchSemanticsNodes().size

    @Test
    fun `a mensagem verificada nao mostra invisiveis e nao parte emojis compostos`() {
        val family = "\uD83D\uDC68\u200D\uD83D\uDC69"

        assertEquals("abc $family", checkedPreview("\uFEFFa\u200Bb\u202Ec\u2066 $family"))
    }

    @Test
    fun `sem tocar, a ajuda do exemplo aparece ao fim de dez segundos`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TUTORIAL)
        app.open()
        app.click(R.string.tutorial_letters_yes)
        assertEquals(0, count(R.string.tutorial_show_me))

        screen.compose.mainClock.advanceTimeBy(10_500)

        assertEquals(1, count(R.string.tutorial_show_me))
        assertEquals(1, count(R.string.tutorial_hold))
    }

    @Test
    fun `ir a outra ajuda e voltar esquece o nada copiado`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_verify)
        assertEquals(1, count(R.string.home_nothing_copied))

        app.click(R.string.scams_title)
        app.pressBack()

        assertEquals(0, count(R.string.home_nothing_copied))
    }
}
