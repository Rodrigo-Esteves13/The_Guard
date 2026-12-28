package com.theguard.ui.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.theguard.R
import com.theguard.clipboard.WaitingCopy
import com.theguard.ui.home.HomeScreen
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class TestOwner : LifecycleOwner {
    val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry
}

/** O aviso "nada copiado" sai quando a pessoa deixa a app para ir copiar. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class NothingCopiedTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int) =
        screen.compose.onAllNodesWithText(string(text)).fetchSemanticsNodes().size

    @Test
    fun `sair da app apaga o aviso e deixa a ajuda aberta`() {
        val owner = TestOwner()
        owner.registry.currentState = Lifecycle.State.RESUMED
        // Havia uma cópia, mas o Android apagou-a entretanto.
        var copy by mutableStateOf(WaitingCopy.JUST_COPIED)
        screen.compose.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                GuardTheme {
                    HomeScreen(
                        resumeStep = null,
                        totalSteps = 8,
                        onOpen = {},
                        onVerify = { error("nao ha texto para verificar") },
                        copy = copy,
                        onNothingToCheck = { copy = WaitingCopy.NONE },
                    )
                }
            }
        }
        screen.compose.onNodeWithText(string(R.string.home_verify)).performScrollTo().performClick()
        screen.compose.waitForIdle()
        assertEquals(1, count(R.string.home_nothing_copied))

        screen.compose.runOnUiThread {
            owner.registry.currentState = Lifecycle.State.CREATED
            owner.registry.currentState = Lifecycle.State.RESUMED
        }
        screen.compose.waitForIdle()

        assertEquals(0, count(R.string.home_nothing_copied))
        assertEquals(1, count(R.string.howto_whatsapp))
    }
}
