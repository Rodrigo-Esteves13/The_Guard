package com.theguard.ui.screens

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.theguard.R
import com.theguard.scams.KnownScams
import com.theguard.ui.scams.KnownScamsScreen
import com.theguard.ui.theme.GuardTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** "Burlas que andam por aí": o que o TalkBack lê em cada cartão. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class KnownScamsScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private fun states() = screen.compose.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription),
    )

    private fun hasState(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, text)

    @Test
    fun `abrir um cartao muda o estado dito ao TalkBack`() {
        screen.compose.setContent {
            GuardTheme { KnownScamsScreen(onBack = {}, onOpenGuide = {}) }
        }
        val closed = string(R.string.scams_state_closed)
        val open = string(R.string.scams_state_open)

        states()[0].assert(hasState(closed))
        states()[0].performClick()
        screen.compose.waitForIdle()

        states()[0].assert(hasState(open))
        // Só um cartão fica aberto de cada vez.
        states()[1].assert(hasState(closed))
        states()[1].performClick()
        screen.compose.waitForIdle()
        states()[0].assert(hasState(closed))
        states()[1].assert(hasState(open))
        screen.compose.onNodeWithText(string(KnownScams.all[1].name)).assertExists()
    }
}
