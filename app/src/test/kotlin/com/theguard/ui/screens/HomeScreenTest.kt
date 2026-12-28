package com.theguard.ui.screens

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.theguard.R
import com.theguard.clipboard.FRESH_COPY_MILLIS
import com.theguard.core.detect.Analysis
import com.theguard.guide.ScamStep
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import com.theguard.ui.analysis.CHECKED_LINE_TAG
import com.theguard.ui.analysis.CHECKED_PREVIEW_CHARS
import com.theguard.ui.analysis.checkedPreview
import com.theguard.ui.guide.textOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."
private const val PASSWORD = "Tr0ub4dor&3"

/** O início com um só botão, o ecrã de análise sem campo à vista e a mensagem verificada. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class HomeScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int, vararg args: Any) =
        screen.compose.onAllNodesWithText(string(text, *args)).fetchSemanticsNodes().size

    @Test
    fun `sem nada copiado ensina a copiar e nao tem botao de verificar`() {
        AppUnderTest(screen.compose).open()

        assertEquals(0, count(R.string.home_verify))
        listOf(R.string.home_headline, R.string.home_step_hold, R.string.home_howto_open, R.string.guide_title)
            .forEach { assertEquals(1, count(it)) }
        // Por extenso, e não com o sinal dos três pontos, que se percebia mal.
        screen.compose.onNodeWithText(string(R.string.home_step_whatsapp), substring = true).assertExists()
    }

    @Test
    @Config(qualifiers = NARROW_PORTUGUESE, fontScale = 2f)
    fun `com a letra no dobro a frase do WhatsApp continua la`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        assertEquals(0, count(R.string.home_verify))
        screen.compose.onNodeWithText(string(R.string.home_step_whatsapp), substring = true).assertExists()
        app.click(R.string.home_howto_open)
        screen.compose.onNodeWithText(string(R.string.howto_dots), substring = true).assertExists()
    }

    @Test
    fun `com a mensagem copiada um toque abre o resultado com o inicio dela`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.copyAndReturn(SCAM)
        assertEquals(1, count(R.string.home_copied))
        assertEquals(0, count(R.string.home_step_hold))

        app.click(R.string.home_verify)

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        assertTrue(app.analysis.state.result is Analysis.Alert)
        screen.compose.onNodeWithTag(CHECKED_LINE_TAG).assertIsDisplayed()
        screen.compose.onNodeWithText(string(R.string.result_alert_title)).assertExists()
    }

    @Test
    fun `com uma copia antiga pergunta se ja copiou e deixa ver como se copia`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.copyAndReturn("Rua das Flores", ago = FRESH_COPY_MILLIS + 1_000)

        assertEquals(1, count(R.string.home_copied_question))
        assertEquals(1, count(R.string.home_verify))
        app.click(R.string.home_not_copied)

        assertEquals(1, count(R.string.howto_whatsapp))
    }

    @Test
    fun `depois de verificada a mesma copia ja nao mostra o botao, e uma nova mostra`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.verify(SCAM)
        app.click(R.string.back_home)
        app.returnFocus()
        assertEquals(0, count(R.string.home_verify))
        assertEquals(1, count(R.string.home_headline))

        Thread.sleep(5)
        app.copyAndReturn("Levas o pao para o jantar?")

        assertEquals(1, count(R.string.home_verify))
    }

    @Test
    fun `uma copia que perdeu o texto diz o que fazer e mostra como se copia`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        app.verify("  ")

        assertEquals(Screen.HOME, app.navigation.screen)
        assertNull(app.analysis.state.result)
        screen.compose.onNodeWithText(string(R.string.home_nothing_copied))
            .performScrollTo()
            .assertIsDisplayed()
        assertEquals(1, count(R.string.howto_whatsapp))
        assertEquals(0, count(R.string.home_verify))
    }

    @Test
    @Config(qualifiers = PHONE_PORTUGUESE)
    fun `uma palavra-passe copiada nao se mostra, nao se analisa e nao fica nos avisos`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        app.verify(PASSWORD)

        assertEquals(Screen.HOME, app.navigation.screen)
        assertEquals("", app.analysis.state.message)
        assertNull(app.analysis.state.result)
        assertTrue(app.incidents.incidents.isEmpty())
        screen.compose.onAllNodesWithText(PASSWORD, substring = true).assertCountEquals(0)
        // Diz o que se passou, ensina a copiar e deixa escrever, sem deslocar o ecrã.
        listOf(R.string.home_not_a_message, R.string.home_step_hold, R.string.analysis_write)
            .forEach { screen.compose.onNodeWithText(string(it)).assertIsDisplayed() }
        assertEquals(0, count(R.string.home_verify))
    }

    @Test
    fun `o TalkBack diz que o que esta copiado nao parece uma mensagem`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        app.verify(PASSWORD)

        screen.compose.onNodeWithText(string(R.string.home_not_a_message))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun `duas palavras marcadas como senha tambem nao se mostram`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        copy("gato azul", sensitive = true)
        app.returnFocus()

        app.click(R.string.home_verify)

        assertEquals(Screen.HOME, app.navigation.screen)
        assertEquals(1, count(R.string.home_not_a_message))
    }

    @Test
    fun `uma mensagem de duas palavras continua a ser verificada`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        app.verify("Liga-me ja")

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        assertEquals("Liga-me ja", app.analysis.state.message)
    }

    @Test
    fun `depois de uma copia que nao e mensagem pode escrever-se, ou ir copiar a certa`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.verify(PASSWORD)
        app.click(R.string.analysis_write)
        screen.compose.onNodeWithText(string(R.string.analysis_message_label)).assertIsFocused()
        app.click(R.string.back_home)
        app.returnFocus()
        // Já se viu o que era: o início volta a ensinar a copiar.
        assertEquals(0, count(R.string.home_not_a_message))
        assertEquals(0, count(R.string.home_verify))

        Thread.sleep(5)
        app.verify(SCAM)

        assertTrue(app.analysis.state.result is Analysis.Alert)
    }

    @Test
    fun `nao consigo copiar abre e fecha a ajuda`() {
        val app = AppUnderTest(screen.compose).apply { open() }

        app.click(R.string.home_howto_open)
        assertEquals(1, count(R.string.howto_whatsapp))
        assertEquals(1, count(R.string.howto_sms))
        app.click(R.string.howto_close)
        assertEquals(0, count(R.string.howto_whatsapp))
    }

    @Test
    fun `outras ajudas abre e fecha, e Ja cai esta sempre a vista`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        val others = listOf(R.string.family_check_title, R.string.scams_title, R.string.settings_open)
        others.forEach { assertEquals(0, count(it)) }
        assertEquals(1, count(R.string.guide_title))

        app.click(R.string.home_other)
        others.forEach { assertEquals(1, count(it)) }
        app.click(R.string.home_other)
        others.forEach { assertEquals(0, count(it)) }
    }

    @Test
    fun `voltar de uma ajuda mostra o principio do inicio, com a lista fechada`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        app.openOther(R.string.settings_open)

        app.click(R.string.back_home)

        assertEquals(0, count(R.string.settings_open))
        assertEquals(0, count(R.string.howto_whatsapp))
        screen.compose.onNodeWithText(string(R.string.home_headline)).assertIsDisplayed()
    }

    @Test
    fun `a ajuda aberta fecha tambem quando a app abre sozinha o resultado`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        assertEquals(1, count(R.string.howto_whatsapp))

        // Como quando se volta com uma mensagem acabada de copiar: ninguém carregou no início.
        screen.compose.runOnUiThread { app.navigation.open(Screen.ANALYSIS) }
        app.click(R.string.back_home)

        assertEquals(0, count(R.string.howto_whatsapp))
        screen.compose.onNodeWithText(string(R.string.home_headline)).assertIsDisplayed()
    }

    @Test
    fun `quem volta com uma copia ve o botao, mesmo com o ecra no fundo`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        screen.compose.onNodeWithText(string(R.string.home_other)).performScrollTo()

        app.copyAndReturn("Ola avo")

        screen.compose.onNodeWithText(string(R.string.home_verify)).assertIsDisplayed()
    }

    @Test
    fun `o guia a meio mostra o passo no inicio e retoma nele`() {
        val progress = MemoryProgress().apply { save(ScamStep.entries[2].name) }
        val app = AppUnderTest(screen.compose, progress = progress).apply { open() }
        val resume = string(R.string.home_guide_resume, 3, ScamStep.entries.size)

        screen.compose.onNodeWithText(resume, substring = true).assertExists()
        app.click(R.string.guide_title)

        assertEquals(Screen.SCAM_GUIDE, app.navigation.screen)
        assertEquals(1, count(textOf(ScamStep.entries[2]).title))
    }

    @Test
    fun `isto e burla abre sem campo nem Analisar e Prefiro escrever mostra-os`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.ANALYSIS)
        app.open()

        assertEquals(1, count(R.string.analysis_paste))
        assertEquals(0, count(R.string.analysis_message_label))
        assertEquals(0, count(R.string.analysis_analyze))

        app.click(R.string.analysis_write)

        screen.compose.onNodeWithText(string(R.string.analysis_message_label)).assertIsFocused()
        assertEquals(1, count(R.string.analysis_analyze))
        assertEquals(0, count(R.string.analysis_write))
    }

    @Test
    fun `na ajuda para copiar tambem se pode escrever`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        assertEquals(0, count(R.string.analysis_write))

        app.click(R.string.home_howto_open)
        app.click(R.string.analysis_write)

        assertEquals(Screen.ANALYSIS, app.navigation.screen)
        screen.compose.onNodeWithText(string(R.string.analysis_message_label)).assertIsFocused()
    }

    @Test
    fun `colar sem nada copiado mostra o aviso e o campo`() {
        val app = AppUnderTest(screen.compose)
        app.navigation.open(Screen.ANALYSIS)
        app.open()

        app.click(R.string.analysis_paste)

        assertEquals(1, count(R.string.analysis_message_label))
    }

    @Test
    fun `uma partilha vai direta ao resultado e Voltar ao inicio limpa a mensagem`() {
        val app = AppUnderTest(screen.compose)
        app.analysis.onShared(SharedInput.Text(SCAM))
        app.navigation.onShared(SharedInput.Text(SCAM))
        app.open()

        screen.compose.onNodeWithTag(CHECKED_LINE_TAG).assertExists()
        app.click(R.string.back_home)

        assertEquals(Screen.HOME, app.navigation.screen)
        assertEquals("", app.analysis.state.message)
    }

    @Test
    fun `o inicio da mensagem e uma linha cortada no tamanho certo`() {
        assertEquals("Ola mae", checkedPreview("  Ola\n\nmae \t"))
        val long = "a".repeat(CHECKED_PREVIEW_CHARS + 1)
        assertEquals("a".repeat(CHECKED_PREVIEW_CHARS) + "...", checkedPreview(long))
        // Um emoji no corte não fica partido ao meio.
        val emoji = "a".repeat(CHECKED_PREVIEW_CHARS - 1) + "\uD83D\uDE00 fim"
        assertEquals("a".repeat(CHECKED_PREVIEW_CHARS - 1) + "...", checkedPreview(emoji))
    }
}
