package com.theguard.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.guide.ScamGuide
import com.theguard.guide.ScamStep
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.Screen
import com.theguard.remote.AndroidInstalledApps
import com.theguard.remote.RemoteControlApps
import com.theguard.speech.Speaker
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.arena.ArenaScreen
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.common.Appear
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.family.FamilyCheckScreen
import com.theguard.ui.guide.ScamGuideScreen
import com.theguard.ui.home.HomeScreen

/**
 * As aplicações de controlo remoto instaladas, só quando o guia chega ao passo que as mostra.
 * Volta a perguntar ao Android sempre que a app regressa ao ecrã, por exemplo depois de a
 * pessoa desinstalar uma aplicação nas definições.
 */
@Composable
private fun remoteApps(step: ScamStep): List<String> {
    if (step != ScamStep.CHECK_DEVICE) return emptyList()
    val packageManager = LocalContext.current.packageManager
    var returns by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { returns++ }
    return remember(returns) { RemoteControlApps.installed(AndroidInstalledApps(packageManager)) }
}

/** O nome de cada ecrã, o mesmo que está escrito no cimo dele. */
@StringRes
private fun titleOf(screen: Screen): Int = when (screen) {
    Screen.HOME -> R.string.app_name
    Screen.ANALYSIS -> R.string.analysis_title
    Screen.FAMILY_CHECK -> R.string.family_check_title
    Screen.SCAM_GUIDE -> R.string.guide_title
    Screen.ARENA -> R.string.arena_title
}

/** Mostra o ecrã escolhido e liga cada um ao seu estado. */
@Composable
fun GuardApp(
    navigation: NavigationViewModel,
    analysis: AnalysisViewModel,
    arena: ArenaViewModel,
    guide: ScamGuide,
    speaker: Speaker,
) {
    fun goHome() {
        // Mudar de ecrã cala a leitura em voz alta.
        speaker.stop()
        // Ao voltar a "Isto é burla?" o ecrã está limpo: a mensagem anterior não fica à vista
        // nem o resultado antigo se confunde com o de outra mensagem. O mesmo na arena.
        analysis.clear()
        arena.clear()
        navigation.open(Screen.HOME)
    }

    // No início, voltar sai da app, como é habitual.
    BackHandler(enabled = navigation.screen != Screen.HOME, onBack = ::goHome)

    // A app muda de ecrã sem abrir janelas novas: sem este nome o TalkBack não o anunciava. Vai
    // em cada ecrã, e não no que os envolve, para o Android o tratar como um painel novo.
    val title = stringResource(titleOf(navigation.screen))
    val pane = Modifier.semantics { paneTitle = title }

    // O fundo fica por trás enquanto o ecrã novo aparece.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Appear(key = navigation.screen, modifier = Modifier.fillMaxSize()) {
            when (navigation.screen) {
                Screen.HOME -> HomeScreen(
                    resumeStep = if (guide.isFirst) null else guide.number,
                    totalSteps = guide.total,
                    onOpen = navigation::open,
                    modifier = pane,
                )

                Screen.ANALYSIS -> AnalysisScreen(
                    modifier = pane,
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
                    modifier = pane,
                    onBack = ::goHome,
                    onOpenGuide = {
                        speaker.stop()
                        navigation.open(Screen.SCAM_GUIDE)
                    },
                    speech = speaker.state,
                    onListen = speaker::speak,
                    onStopListening = speaker::stop,
                    familyCall = { CallFamilyButton() },
                )

                Screen.SCAM_GUIDE -> ScamGuideScreen(
                    modifier = pane,
                    step = guide.step,
                    remoteApps = remoteApps(guide.step),
                    onNext = guide::next,
                    onPrevious = guide::previous,
                    onRestart = guide::restart,
                    onFinish = {
                        guide.restart()
                        goHome()
                    },
                    onBack = ::goHome,
                    speech = speaker.state,
                    onListen = speaker::speak,
                    onStopListening = speaker::stop,
                    familyCall = { CallFamilyButton() },
                )

                Screen.ARENA -> ArenaScreen(
                    modifier = pane,
                    state = arena.state,
                    onMessageChange = arena::onMessageChange,
                    onCompare = arena::compare,
                    onPaste = arena::paste,
                    onClear = arena::clear,
                    onBack = ::goHome,
                )
            }
        }
    }
}
