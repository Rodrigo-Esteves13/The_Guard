package com.theguard.ui.screens

import android.app.Application
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.os.PersistableBundle
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.theguard.MainActivity
import com.theguard.R
import com.theguard.clipboard.AUTO_CHECK_COPIES
import com.theguard.clipboard.FRESH_COPY_MILLIS
import com.theguard.core.detect.Analysis
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.Screen
import com.theguard.ui.analysis.AnalysisViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

private const val SCAM = "Ola mae, mudei de numero. Preciso que faças um pagamento urgente por mim."
private const val OTHER = "Levas o pao para o jantar?"

/** Voltar à app com uma mensagem acabada de copiar dá logo a resposta, sem carregar em nada. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = NARROW_PORTUGUESE)
class FreshCopyFlowTest {
    private val clipboard = ApplicationProvider.getApplicationContext<Application>()
        .getSystemService(ClipboardManager::class.java)
    private var controller: ActivityController<MainActivity>? = null

    @get:Rule
    val compose = createEmptyComposeRule()

    private val models get() = ViewModelProvider(controller!!.get())
    private val analysis get() = models[AnalysisViewModel::class.java]
    private val navigation get() = models[NavigationViewModel::class.java]

    /** Com a verificação automática desligada numa linha, estes testes saltam em vez de falhar. */
    @Before
    fun onlyWhenAutomatic() = assumeTrue(AUTO_CHECK_COPIES)

    @After
    fun close() {
        controller?.close()
    }

    /** Copia noutra app, há [ago] milissegundos. */
    private fun copyClip(clip: ClipData, ago: Long = 0) {
        // A cópia tem de ser posterior à saída da app, que se mede em milissegundos.
        Thread.sleep(5)
        clipboard.setPrimaryClip(clip)
        ReflectionHelpers.callInstanceMethod<Unit>(
            ClipDescription::class.java,
            clipboard.primaryClipDescription,
            "setTimestamp",
            ClassParameter.from(Long::class.javaPrimitiveType, System.currentTimeMillis() - ago),
        )
    }

    private fun copyText(text: String, ago: Long = 0) =
        copyClip(ClipData.newPlainText("teste", text), ago)

    private fun open(intent: Intent = Intent(Intent.ACTION_MAIN)) {
        controller = Robolectric.buildActivity(MainActivity::class.java, intent)
            .setup().windowFocusChanged(true)
    }

    private fun leave() {
        controller!!.windowFocusChanged(false).pause().stop()
    }

    private fun comeBack() {
        controller!!.restart().start().resume().windowFocusChanged(true)
    }

    @Test
    fun `abrir a app com uma burla acabada de copiar mostra o aviso`() {
        copyText(SCAM)

        open()

        assertEquals(Screen.ANALYSIS, navigation.screen)
        assertTrue(analysis.state.result is Analysis.Alert)
    }

    @Test
    fun `voltar com outra mensagem copiada troca a resposta`() {
        copyText(SCAM)
        open()
        leave()
        copyText(OTHER)

        comeBack()

        assertEquals(OTHER, analysis.state.message)
        assertTrue(analysis.state.result is Analysis.NoAlert)
    }

    @Test
    fun `nada copiado, copia antiga ou texto que nao e mensagem deixam no inicio`() {
        open()
        assertEquals(Screen.HOME, navigation.screen)

        leave()
        copyText(SCAM, ago = FRESH_COPY_MILLIS + 1)
        comeBack()
        assertEquals(Screen.HOME, navigation.screen)

        leave()
        copyText("912 000 000")
        comeBack()
        assertEquals(Screen.HOME, navigation.screen)
        assertNull(analysis.state.result)
    }

    @Test
    fun `uma senha marcada como tal nunca e lida`() {
        val clip = ClipData.newPlainText("teste", SCAM)
        clip.description.extras = PersistableBundle().apply {
            putBoolean("android.content.extra.IS_SENSITIVE", true)
        }
        copyClip(clip)

        open()

        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `o exemplo so se oferece depois de se saber o que esta copiado`() {
        controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val offer = compose.onAllNodesWithText(string(R.string.tutorial_offer_title))
        offer.assertCountEquals(0)

        controller!!.windowFocusChanged(true)

        offer.assertCountEquals(1)
    }

    @Test
    fun `a mesma copia so se verifica uma vez, tambem depois de rodar`() {
        copyText(SCAM)
        open()
        val first = analysis.state.answerId
        assertTrue(first > 0)

        controller!!.recreate().windowFocusChanged(true)
        assertEquals(first, analysis.state.answerId)

        leave()
        comeBack()
        assertEquals(first, analysis.state.answerId)
    }

    @Test
    fun `quem esta noutro ecra ou a escrever nao e interrompido`() {
        open()
        navigation.open(Screen.SCAM_GUIDE)
        leave()
        copyText(SCAM)
        comeBack()
        assertEquals(Screen.SCAM_GUIDE, navigation.screen)

        navigation.open(Screen.HOME)
        navigation.open(Screen.ANALYSIS)
        analysis.onMessageChange(OTHER)
        leave()
        copyText(SCAM)
        comeBack()
        assertEquals(OTHER, analysis.state.message)
        assertNull(analysis.state.result)
    }

    @Test
    fun `copiar o pedido de ajuda da propria app nao troca a resposta`() {
        copyText(SCAM)
        open()
        leave()
        copyText(string(R.string.share_intro) + "\n\n" + OTHER)
        comeBack()

        assertEquals(SCAM, analysis.state.message)
        assertTrue(analysis.state.result is Analysis.Alert)
    }

    @Test
    fun `o que se partilha ganha ao que esta copiado`() {
        copyText(SCAM)

        open(
            Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, OTHER),
        )

        assertEquals(OTHER, analysis.state.message)
        assertNotNull(analysis.state.result)
    }
}
