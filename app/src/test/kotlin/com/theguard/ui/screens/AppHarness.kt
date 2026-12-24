package com.theguard.ui.screens

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.theguard.collect.Collector
import com.theguard.collect.NoDatabase
import com.theguard.detect.appDetector
import com.theguard.family.HelperPromptStore
import com.theguard.family.RelativeStore
import com.theguard.guide.ProgressStore
import com.theguard.guide.ScamGuide
import com.theguard.navigation.NavigationViewModel
import com.theguard.speech.SpeechEngine
import com.theguard.speech.Speaker
import com.theguard.ui.GuardApp
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.helper.HelperViewModel
import com.theguard.ui.theme.GuardTheme

/** Uma voz que não fala: guarda só o que lhe pediram para ler. */
internal class SilentEngine : SpeechEngine {
    val spoken = mutableListOf<String>()

    override fun prepare(onReady: (Boolean) -> Unit) = onReady(true)

    override fun speak(text: String, onFinished: (Boolean) -> Unit): Boolean {
        spoken += text
        return true
    }

    override fun setSlow(slow: Boolean) = Unit

    override fun stop() = Unit

    override fun shutdown() = Unit
}

/** A app inteira (`GuardApp`) com armazéns em memória, para provar percursos entre ecrãs. */
internal class AppUnderTest(
    private val compose: ComposeContentTestRule,
    progress: ProgressStore = MemoryProgress(),
    relatives: RelativeStore = MemoryRelatives(),
    answers: HelperPromptStore = AnsweredPrompt(),
    val collector: Collector = Collector(MemoryCollection(), NoDatabase),
) {
    val navigation = NavigationViewModel()
    val analysis = AnalysisViewModel(
        MessageAnalyzer(appDetector()),
        onAnalyzed = collector::onAnalyzed,
    )
    val voice = SilentEngine()
    val helper = HelperViewModel(relatives, answers)
    private val guide = ScamGuide(progress)
    private val speaker = Speaker(voice)
    private val arena = ArenaViewModel { error("a arena nao se abre nestes testes") }

    fun open() {
        compose.setContent {
            GuardTheme {
                GuardApp(
                    navigation = navigation,
                    analysis = analysis,
                    arena = arena,
                    guide = guide,
                    speaker = speaker,
                    collector = collector,
                    helper = helper,
                    onLanguage = {},
                )
            }
        }
    }

    /** Desloca até ao botão com este texto e carrega nele. */
    fun click(text: Int, vararg args: Any) {
        compose.onNodeWithText(string(text, *args)).performScrollTo().performClick()
        compose.waitForIdle()
    }
}

/** Põe um texto na área de transferência do telemóvel falso. */
internal fun copy(text: String) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    app.getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText("teste", text))
}
