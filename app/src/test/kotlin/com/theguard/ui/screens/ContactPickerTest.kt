package com.theguard.ui.screens

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.SavedRelative
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.theme.GuardTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val LONGER_THAN_THE_LIMIT = 6_000L

/** Num telemóvel lento os contactos demoram a abrir: a app diz que ouviu o toque. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class ContactPickerTest {
    @get:Rule
    val screen = ScreenRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()

    private fun show() = screen.compose.setContent { GuardTheme { CallFamilyButton() } }

    private fun click(text: Int) = screen.compose.onNodeWithText(string(text)).performClick()

    private fun nextIntent(): Intent? = shadowOf(context).nextStartedActivity

    @Test
    fun `ao carregar diz que os contactos estao a abrir, e outro toque nao os abre duas vezes`() {
        screen.compose.mainClock.autoAdvance = false
        show()
        click(R.string.call_family)
        screen.compose.mainClock.advanceTimeByFrame()
        screen.compose.mainClock.advanceTimeByFrame()

        screen.compose.onNodeWithText(string(R.string.contacts_opening)).assertIsDisplayed()
        click(R.string.contacts_opening)

        assertEquals(Intent.ACTION_PICK, nextIntent()?.action)
        assertNull(nextIntent())
    }

    @Test
    fun `se os contactos nunca aparecerem, o botao volta ao normal`() {
        screen.compose.mainClock.autoAdvance = false
        show()
        click(R.string.call_family)
        screen.compose.mainClock.advanceTimeBy(LONGER_THAN_THE_LIMIT)

        screen.compose.onNodeWithText(string(R.string.call_family)).assertIsDisplayed()
    }

    @Test
    fun `com um familiar guardado e o botao da outra pessoa que o diz`() {
        PreferencesRelativeStore(context).save(SavedRelative("Ana", "910000001"))
        screen.compose.mainClock.autoAdvance = false
        show()
        click(R.string.call_other)
        screen.compose.mainClock.advanceTimeByFrame()
        screen.compose.mainClock.advanceTimeByFrame()

        screen.compose.onNodeWithText(string(R.string.contacts_opening)).assertExists()
        screen.compose.onNodeWithText(string(R.string.call_relative, "Ana")).assertIsDisplayed()
    }
}
