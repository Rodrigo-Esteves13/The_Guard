package com.theguard.ui.screens

import com.theguard.R
import com.theguard.navigation.Screen
import com.theguard.speech.SpeechState
import com.theguard.speech.Speaker
import com.theguard.ui.common.HowToCard
import com.theguard.ui.theme.GuardTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A ajuda para copiar pode ouvir-se, no início e em "Isto é burla?". */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class HowToListenTest {
    @get:Rule
    val screen = ScreenRule()

    @Test
    fun `no inicio le os passos do WhatsApp e das SMS e acaba em voltar`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)

        app.click(R.string.speech_listen)

        val spoken = app.voice.spoken.last()
        listOf(R.string.howto_whatsapp, R.string.howto_dots, R.string.howto_sms, R.string.home_step_back)
            .forEach { assertTrue(string(it) in spoken) }
        // Nas SMS também: nas Mensagens da Google "Copiar" é só o desenho dos dois quadrados.
        assertTrue(string(R.string.howto_squares) in spoken.substringAfter(string(R.string.howto_sms)))
    }

    @Test
    fun `em Isto e burla le os passos desse ecra`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.ANALYSIS)
        app.open()
        app.click(R.string.howto_open)

        app.click(R.string.speech_listen)

        assertTrue(string(R.string.howto_back_paste) in app.voice.spoken.last())
    }

    @Test
    fun `fechar a ajuda cala a leitura`() {
        val speaker = Speaker(SilentEngine())
        var shown by mutableStateOf(true)
        screen.compose.setContent {
            GuardTheme {
                if (shown) {
                    HowToCard(R.string.howto_back_paste, speaker.state, speaker::speak, speaker::stop)
                }
            }
        }
        screen.compose.onNodeWithText(string(R.string.speech_listen)).performClick()
        screen.compose.waitForIdle()
        assertEquals(SpeechState.SPEAKING, speaker.state)

        screen.compose.runOnUiThread { shown = false }
        screen.compose.waitForIdle()

        assertEquals(SpeechState.IDLE, speaker.state)
    }
}
