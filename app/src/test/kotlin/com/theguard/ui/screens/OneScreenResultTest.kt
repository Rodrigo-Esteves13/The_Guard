package com.theguard.ui.screens

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.SavedRelative
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import com.theguard.ui.analysis.CHECKED_LINE_TAG
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val WITH_LINK = "O seu pacote esta retido. Pague a taxa em https://exemplo.example/x"
private const val ORDINARY = "Ola mae, ja sai do trabalho e vou a caminho."

/** Um telemóvel de 360 por 640 dp, já sem a barra do estado (24) e a dos três botões (48). */
private const val SMALL_PHONE = "pt-rPT-w360dp-h568dp-xhdpi"

/** A resposta e o que é preciso no início cabem num só ecrã: vê-se sem deslocar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OneScreenResultTest {
    @get:Rule
    val screen = ScreenRule()

    private fun open(message: String) {
        val app = AppUnderTest(screen.compose)
        app.analysis.onShared(SharedInput.Text(message))
        app.navigation.onShared(SharedInput.Text(message))
        app.open()
        screen.compose.waitForIdle()
    }

    /** Está todo à vista, por cima do que está preso em baixo. */
    private fun assertWhole(text: String) {
        val node = screen.compose.onNodeWithText(text)
        node.assertIsDisplayed()
        val shown = node.fetchSemanticsNode()
        val whole = shown.size.height
        assertTrue("$text: $whole px, à vista ${shown.boundsInRoot.height}", shown.boundsInRoot.height >= whole - 1)
    }

    private fun assertWhole(vararg texts: Int) = texts.forEach { assertWhole(string(it)) }

    private val buttons = intArrayOf(
        R.string.result_already_acted,
        R.string.speech_listen,
        R.string.result_more,
        R.string.call_family,
        R.string.back_home,
    )

    @Test
    @Config(qualifiers = SMALL_PHONE)
    fun `o alerta cabe sem deslocar num telemovel de 360 por 640`() {
        open(SCAM)

        screen.compose.onNodeWithTag(CHECKED_LINE_TAG).assertIsDisplayed()
        assertWhole(R.string.result_alert_title, R.string.result_alert_now, *buttons)
    }

    @Test
    @Config(qualifiers = SMALL_PHONE)
    fun `com um link a primeira ordem e nao o abrir, e tambem cabe`() {
        open(WITH_LINK)

        assertWhole(R.string.result_alert_title, R.string.result_alert_now_link, *buttons)
    }

    @Test
    @Config(qualifiers = SMALL_PHONE)
    fun `sem sinais cabe sem deslocar`() {
        open(ORDINARY)

        assertWhole(R.string.result_no_alert_title, R.string.result_no_alert_now, *buttons)
    }

    @Test
    @Config(qualifiers = SMALL_PHONE, fontScale = 2f)
    fun `com a letra no dobro veem-se o veredito, as ordens, ligar e sair`() {
        open(SCAM)

        assertWhole(
            R.string.result_alert_title,
            R.string.result_alert_now,
            R.string.call_family,
            R.string.back_home,
        )
    }

    @Test
    @Config(qualifiers = SMALL_PHONE)
    fun `no inicio veem-se os tres passos, a ajuda e Ja cai numa burla`() {
        AppUnderTest(screen.compose).open()
        screen.compose.waitForIdle()

        assertWhole(
            R.string.home_headline,
            R.string.home_step_hold,
            R.string.home_step_back,
            R.string.home_howto_open,
            R.string.guide_title,
        )
    }

    private fun openFamilyCheck() {
        PreferencesRelativeStore(ApplicationProvider.getApplicationContext<Application>())
            .save(SavedRelative("Ana", "910000001"))
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.FAMILY_CHECK)
        app.open()
        screen.compose.waitForIdle()
    }

    @Test
    @Config(qualifiers = SMALL_PHONE)
    fun `na familia o botao de ligar vem logo a seguir a frase, e tudo se ve sem deslocar`() {
        openFamilyCheck()

        assertWhole(R.string.family_check_title, R.string.family_check_call)
        assertWhole(string(R.string.call_relative, "Ana"))
        assertWhole(R.string.call_dial_hint, R.string.call_other, R.string.family_check_until, R.string.back_home)
    }

    @Test
    @Config(qualifiers = SMALL_PHONE, fontScale = 2f)
    fun `na familia com a letra no dobro ve-se o botao de ligar`() {
        openFamilyCheck()

        assertWhole(string(R.string.call_relative, "Ana"))
        assertWhole(R.string.back_home)
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h568dp-xhdpi")
    fun `em ingles tambem cabe`() {
        open(SCAM)

        assertWhole(R.string.result_alert_title, R.string.result_alert_now, *buttons)
    }
}
