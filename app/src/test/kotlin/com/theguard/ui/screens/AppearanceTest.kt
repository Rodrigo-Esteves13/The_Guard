package com.theguard.ui.screens

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.appearance.AppAppearance
import com.theguard.appearance.AppearanceSetting
import com.theguard.language.AppLanguage
import com.theguard.ui.settings.SettingsScreen
import com.theguard.ui.theme.DarkAlertColors
import com.theguard.ui.theme.DarkColors
import com.theguard.ui.theme.GuardTheme
import com.theguard.ui.theme.LightAlertColors
import com.theguard.ui.theme.LightColors
import com.theguard.ui.theme.alertColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Um telemóvel em modo escuro: a app abre clara e só escurece a pedido. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "pt-rPT-w320dp-h640dp-night-xhdpi")
class AppearanceTest {
    @get:Rule
    val screen = ScreenRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun `sem escolha nenhuma o aspeto e claro`() {
        assertEquals(AppAppearance.LIGHT, AppearanceSetting.read(context))
    }

    @Test
    fun `a janela do arranque e clara`() {
        val color = ContextCompat.getColor(context, R.color.window_background)

        assertEquals(0xFFFAF9FD.toInt(), color)
    }

    private fun colorsOf(appearance: AppAppearance?): Pair<Color, Color> {
        var background = Color.Unspecified
        var alert = Color.Unspecified
        val look = @androidx.compose.runtime.Composable {
            background = MaterialTheme.colorScheme.background
            alert = alertColors().body
        }
        screen.compose.setContent {
            if (appearance == null) GuardTheme { look() } else GuardTheme(appearance) { look() }
        }
        screen.compose.waitForIdle()
        return background to alert
    }

    @Test
    fun `o tema e claro por omissao`() {
        assertEquals(LightColors.background to LightAlertColors.body, colorsOf(null))
    }

    @Test
    fun `o tema escuro so quando se pede, tambem no cartao de alerta`() {
        assertEquals(DarkColors.background to DarkAlertColors.body, colorsOf(AppAppearance.DARK))
    }

    @Test
    fun `nas Definicoes ha Claro e Escuro e a escolha segue para a app`() {
        var chosen: AppAppearance? = null
        screen.compose.setContent {
            GuardTheme {
                SettingsScreen(
                    language = AppLanguage.PORTUGUESE,
                    onLanguage = {},
                    canCollect = false,
                    consent = null,
                    onConsent = {},
                    onBack = {},
                    onAppearance = { chosen = it },
                )
            }
        }

        screen.compose.onNodeWithText(string(R.string.appearance_light))
            .performScrollTo()
            .assertIsSelected()
        screen.compose.onNodeWithText(string(R.string.appearance_dark))
            .performScrollTo()
            .performClick()

        assertEquals(AppAppearance.DARK, chosen)
    }
}
