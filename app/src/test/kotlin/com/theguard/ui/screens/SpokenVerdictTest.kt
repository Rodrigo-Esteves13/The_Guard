package com.theguard.ui.screens

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithText
import com.theguard.R
import com.theguard.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** O veredito e os passos vão no nome de um painel, que o TalkBack diz quando aparece. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class SpokenVerdictTest {
    @get:Rule
    val screen = ScreenRule()

    private fun panes(vararg texts: Int): Int {
        val title = texts.joinToString("\n") { string(it) }
        // O nome do painel chega um pouco depois do ecrã.
        screen.compose.mainClock.advanceTimeBy(2_000)
        return screen.compose
            .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, title))
            .fetchSemanticsNodes().size
    }

    @Test
    fun `o alerta diz o veredito e o que nao fazer`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        copy(SCAM)

        app.click(R.string.home_verify)

        assertEquals(1, panes(R.string.result_alert_title, R.string.result_alert_now))
    }

    @Test
    fun `sem sinais diz o titulo e a frase seguinte`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        copy("Levas o pao para o jantar?")

        app.click(R.string.home_verify)

        assertEquals(1, panes(R.string.result_no_alert_title, R.string.result_no_alert_now))
    }

    @Test
    fun `o ultimo passo do exemplo diz o alerta`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.TUTORIAL)
        app.open()
        app.click(R.string.tutorial_letters_yes)
        assertEquals(1, panes(R.string.tutorial_press))
        app.click(R.string.scam_family_example)
        app.click(R.string.scam_family_example)
        app.click(R.string.tutorial_show_me)
        app.click(R.string.tutorial_copy)

        app.click(R.string.home_verify)

        assertEquals(
            1,
            panes(
                R.string.tutorial_warned,
                R.string.result_alert_title,
                R.string.result_alert_now,
                R.string.tutorial_done,
            ),
        )
    }
}
