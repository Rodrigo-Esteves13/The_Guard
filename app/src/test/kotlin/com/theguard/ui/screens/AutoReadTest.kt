package com.theguard.ui.screens

import android.app.Application
import android.view.accessibility.AccessibilityManager
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** "Sempre, em voz alta": o resultado lê-se sozinho, uma vez por análise. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class AutoReadTest {
    @get:Rule
    val screen = ScreenRule()

    private fun verify(app: AppUnderTest) {
        copy(SCAM)
        app.click(R.string.home_verify)
    }

    @Test
    fun `por omissao nao le sozinho`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        verify(app)

        assertTrue(app.voice.spoken.isEmpty())
    }

    @Test
    fun `escolhido nas definicoes le uma vez, sem a mensagem, e nao repete ao voltar`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.SETTINGS)
        app.open()
        app.click(R.string.settings_read_always)
        app.click(R.string.back_home)

        verify(app)

        assertEquals(1, app.voice.spoken.size)
        assertTrue(string(R.string.result_alert_title) in app.voice.spoken.single())
        assertFalse(SCAM in app.voice.spoken.single())

        app.click(R.string.result_more)
        app.click(R.string.family_check_title)
        app.pressBack()

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        assertEquals(1, app.voice.spoken.size)
    }

    @Test
    fun `com o TalkBack ligado nao le, para nao falarem duas vozes`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(context.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
        }
        val app = AppUnderTest(screen.compose)
        app.speaker.chooseAutoRead(true)
        app.open()

        verify(app)

        assertTrue(app.voice.spoken.isEmpty())
    }
}
