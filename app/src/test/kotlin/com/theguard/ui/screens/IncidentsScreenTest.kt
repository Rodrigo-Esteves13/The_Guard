package com.theguard.ui.screens

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.theguard.R
import com.theguard.incidents.IncidentLog
import com.theguard.incidents.MemoryIncidents
import com.theguard.incidents.Resolution
import com.theguard.navigation.Screen
import com.theguard.share.SharedInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** O registo de avisos visto pela app inteira. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class IncidentsScreenTest {
    @get:Rule
    val screen = ScreenRule()

    private fun count(text: Int) =
        screen.compose.onAllNodesWithText(string(text)).fetchSemanticsNodes().size

    private fun AppUnderTest.verifyAndReturn(text: String) {
        verify(text)
        click(R.string.back_home)
    }

    @Test
    fun `o inicio so mostra os avisos depois do primeiro`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_other)
        assertEquals(0, count(R.string.incidents_title))

        app.verifyAndReturn("Levas o pao para o jantar?")
        assertEquals(0, count(R.string.incidents_title))
        app.verifyAndReturn(SCAM)
        if (count(R.string.incidents_title) == 0) app.click(R.string.home_other)

        assertEquals(1, count(R.string.incidents_title))
        screen.compose.onNodeWithText(string(R.string.home_incidents_pending, 1)).assertExists()
    }

    @Test
    fun `uma partilha regista uma vez, mesmo a rodar o ecra e a voltar atras`() {
        val restoration = androidx.compose.ui.test.junit4.StateRestorationTester(screen.compose)
        val app = AppUnderTest(screen.compose)
        app.analysis.onShared(SharedInput.Text(SCAM))
        app.navigation.onShared(SharedInput.Text(SCAM))
        app.open(restoration)

        restoration.emulateSavedInstanceStateRestore()
        app.pressBack()
        app.click(R.string.analysis_analyze)

        assertEquals(1, app.incidents.incidents.size)
    }

    @Test
    fun `resolver, partilhar o resumo e apagar ate ao ecra vazio`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.verifyAndReturn(SCAM)
        app.openOther(R.string.incidents_title)

        app.click(R.string.incidents_answer_genuine)
        assertEquals(Resolution.GENUINE, app.incidents.incidents.single().resolution)
        assertEquals(1, count(R.string.incidents_genuine))
        assertEquals(0, count(R.string.incidents_answer_scam))

        app.click(R.string.incidents_share)
        val chooser = shadowOf(ApplicationProvider.getApplicationContext<Application>())
            .nextStartedActivity
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        val text = send.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue(text, string(R.string.summary_end, 1) in text)
        assertEquals(1, count(R.string.incidents_shared))

        app.click(R.string.incidents_clear)
        app.click(R.string.incidents_clear_yes)

        assertEquals(1, count(R.string.incidents_empty))
        assertTrue(app.incidents.incidents.isEmpty())
    }

    @Test
    fun `um engano emenda-se com mudar resposta, e a partilha deixa de contar`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.verifyAndReturn(SCAM)
        app.openOther(R.string.incidents_title)
        assertEquals(0, count(R.string.incidents_change))
        app.click(R.string.incidents_answer_genuine)
        app.click(R.string.incidents_share)

        app.click(R.string.incidents_change)

        assertTrue(app.incidents.incidents.single().pending)
        assertEquals(1, count(R.string.incidents_pending))
        assertEquals(1, count(R.string.incidents_answer_scam))
        assertEquals(1, count(R.string.incidents_answer_genuine))
        assertEquals(1, count(R.string.incidents_answer_acted))
        assertEquals(0, count(R.string.incidents_shared))
        assertEquals(0, count(R.string.incidents_change))
    }

    @Test
    fun `ja paguei resolve e abre o guia, e voltar regressa aos avisos`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.verifyAndReturn(SCAM)
        app.openOther(R.string.incidents_title)

        app.click(R.string.incidents_answer_acted)
        assertEquals(Screen.SCAM_GUIDE, app.navigation.screen)
        app.pressBack()

        assertEquals(Screen.INCIDENTS, app.navigation.screen)
        assertEquals(1, count(R.string.incidents_acted))
    }

    @Test
    fun `os avisos continuam depois de fechar a app`() {
        val store = MemoryIncidents()
        IncidentLog(store).onAnalyzed(SCAM, alertFor(SCAM))
        val app = AppUnderTest(screen.compose, incidents = IncidentLog(store)).apply { open() }

        app.openOther(R.string.incidents_title)

        assertEquals(1, count(R.string.incidents_pending))
    }

    @Test
    fun `o exemplo e o treino nao registam nada`() {
        val app = AppUnderTest(screen.compose).apply { open() }
        app.click(R.string.home_howto_open)
        app.click(R.string.tutorial_open)
        app.click(R.string.tutorial_letters_yes)
        screen.compose.onNodeWithText(string(R.string.scam_family_example))
            .performScrollTo()
            .performTouchInput { longClick(durationMillis = 1_500) }
        screen.compose.waitForIdle()
        app.click(R.string.tutorial_copy)
        app.click(R.string.tutorial_open_app)
        app.click(R.string.tutorial_start)
        app.openOther(R.string.scams_title)
        app.click(R.string.scams_train)
        app.click(R.string.training_suspect)

        assertTrue(app.incidents.incidents.isEmpty())
    }

    private fun alertFor(text: String) =
        com.theguard.core.detect.MessageAnalyzer(com.theguard.detect.appDetector()).analyze(text)
}
