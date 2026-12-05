package com.theguard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.theguard.guide.ScamGuide
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.Screen
import com.theguard.speech.Speaker
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.family.FamilyCheckScreen
import com.theguard.ui.guide.ScamGuideScreen
import com.theguard.ui.home.HomeScreen

/** Mostra o ecrã escolhido e liga cada um ao seu estado. */
@Composable
fun GuardApp(
    navigation: NavigationViewModel,
    analysis: AnalysisViewModel,
    guide: ScamGuide,
    speaker: Speaker,
) {
    fun goHome() {
        // A leitura em voz alta é do ecrã de análise.
        speaker.stop()
        // Ao voltar a "Isto é burla?" o ecrã está limpo: a mensagem anterior não fica à vista
        // nem o resultado antigo se confunde com o de outra mensagem.
        analysis.clear()
        navigation.open(Screen.HOME)
    }

    // No início, voltar sai da app, como é habitual.
    BackHandler(enabled = navigation.screen != Screen.HOME, onBack = ::goHome)

    when (navigation.screen) {
        Screen.HOME -> HomeScreen(
            resumeStep = if (guide.isFirst) null else guide.number,
            totalSteps = guide.total,
            onOpen = navigation::open,
        )

        Screen.ANALYSIS -> AnalysisScreen(
            state = analysis.state,
            onMessageChange = analysis::onMessageChange,
            onAnalyze = analysis::analyze,
            onPaste = analysis::paste,
            onClear = analysis::clear,
            onBack = ::goHome,
            speech = speaker.state,
            onListen = speaker::speak,
            onStopListening = speaker::stop,
            familyCall = { CallFamilyButton() },
        )

        Screen.FAMILY_CHECK -> FamilyCheckScreen(
            onBack = ::goHome,
            onOpenGuide = { navigation.open(Screen.SCAM_GUIDE) },
            familyCall = { CallFamilyButton() },
        )

        Screen.SCAM_GUIDE -> ScamGuideScreen(
            step = guide.step,
            onNext = guide::next,
            onPrevious = guide::previous,
            onRestart = guide::restart,
            onFinish = {
                guide.restart()
                goHome()
            },
            onBack = ::goHome,
            familyCall = { CallFamilyButton() },
        )
    }
}
