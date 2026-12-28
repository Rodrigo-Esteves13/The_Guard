package com.theguard.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.appearance.AppAppearance
import com.theguard.appearance.TextSize
import com.theguard.clipboard.FreshCopy
import com.theguard.clipboard.WaitingCopy
import com.theguard.clipboard.rememberWaitingCopy
import com.theguard.collect.Collector
import com.theguard.collect.Consent
import com.theguard.core.detect.Analysis
import com.theguard.guide.ScamGuide
import com.theguard.guide.ScamStep
import com.theguard.incidents.IncidentLog
import com.theguard.incidents.Resolution
import com.theguard.language.AppLanguage
import com.theguard.navigation.BackAction
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.Screen
import com.theguard.navigation.backAction
import com.theguard.remote.AndroidInstalledApps
import com.theguard.remote.RemoteControlApps
import com.theguard.speech.Speaker
import com.theguard.tutorial.TutorialViewModel
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.arena.ArenaScreen
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.common.Appear
import com.theguard.ui.common.LocalStepBack
import com.theguard.ui.common.RemoteAppsWarning
import com.theguard.ui.consent.ConsentScreen
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.family.CallParts
import com.theguard.ui.family.FamilyCheckScreen
import com.theguard.ui.guide.ScamGuideScreen
import com.theguard.ui.helper.HelperScreen
import com.theguard.ui.helper.HelperViewModel
import com.theguard.ui.home.FeedbackCard
import com.theguard.ui.home.HomeScreen
import com.theguard.ui.incidents.IncidentsScreen
import com.theguard.ui.scams.KnownScamsScreen
import com.theguard.ui.settings.SettingsScreen
import com.theguard.ui.training.TrainingScreen
import com.theguard.ui.tutorial.TutorialOffer
import com.theguard.ui.tutorial.TutorialScreen

/**
 * As aplicações de controlo remoto instaladas, para o início, o resultado da análise e o guia.
 * Volta a perguntar ao Android sempre que a app regressa ao ecrã, por exemplo depois de a
 * pessoa desinstalar uma aplicação nas definições.
 */
@Composable
private fun remoteApps(): List<String> {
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
    Screen.KNOWN_SCAMS -> R.string.scams_title
    Screen.TRAINING -> R.string.training_title
    Screen.TUTORIAL -> R.string.tutorial_title
    Screen.SETTINGS -> R.string.settings_title
    Screen.INCIDENTS -> R.string.incidents_title
}

/** A frase do fim do ecrã de início, que tem de ser verdade em cada caso. */
@StringRes
private fun privacyText(collector: Collector): Int = when {
    !collector.available -> R.string.home_privacy
    collector.consent == Consent.YES -> R.string.home_privacy_sharing
    else -> R.string.home_privacy_local
}

/** O que deu ocasião às perguntas do início. Abrir a app não é nenhuma destas. */
private enum class AskMoment { NONE, AFTER_RESULT, AFTER_EXAMPLE }

/** Mostra o ecrã escolhido e liga cada um ao seu estado. */
@Composable
fun GuardApp(
    navigation: NavigationViewModel,
    analysis: AnalysisViewModel,
    arena: ArenaViewModel,
    guide: ScamGuide,
    speaker: Speaker,
    collector: Collector,
    helper: HelperViewModel,
    tutorial: TutorialViewModel,
    incidents: IncidentLog,
    copies: FreshCopy,
    onLanguage: (AppLanguage) -> Unit,
    appearance: AppAppearance = AppAppearance.LIGHT,
    onAppearance: (AppAppearance) -> Unit = {},
    textSize: TextSize = TextSize.NORMAL,
    onTextSize: (TextSize) -> Unit = {},
) {
    // As perguntas do início ("Quem o ajuda?" e guardar mensagens) só aparecem a quem acabou de
    // voltar de um resultado ou de acabar o exemplo, na mesma utilização. Quem abre a app pode ter
    // uma burla na mão: tem de ver logo como se copia, ou "Verificar agora".
    var askMoment by rememberSaveable { mutableStateOf(AskMoment.NONE) }
    var sawResult by rememberSaveable { mutableStateOf(false) }
    var pickingContact by rememberSaveable { mutableStateOf(false) }
    val result = analysis.state.result
    LaunchedEffect(result) {
        // Vazia ou só emoji não é um resultado.
        if (result is Analysis.Alert || result is Analysis.NoAlert) sawResult = true
    }
    // Ir para o fundo acaba a utilização: ao voltar vê-se o início e pergunta-se noutra ocasião.
    // Rodar o ecrã e escolher o contacto (que abre outra janela) não contam.
    val activity = LocalActivity.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (!pickingContact && activity?.isChangingConfigurations != true) {
            askMoment = AskMoment.NONE
            sawResult = false
            helper.dismissSaved()
        }
    }
    fun arriveHome() {
        if (sawResult) askMoment = AskMoment.AFTER_RESULT
        sawResult = false
    }

    fun goHome() {
        arriveHome()
        // Mudar de ecrã cala a leitura em voz alta.
        speaker.stop()
        // Ao voltar a "Isto é burla?" o ecrã está limpo: a mensagem anterior não fica à vista
        // nem o resultado antigo se confunde com o de outra mensagem. O mesmo na arena.
        analysis.clear()
        arena.clear()
        navigation.open(Screen.HOME)
    }

    // Recua um ecrã pelo caminho por onde se veio. Ao chegar ao início, limpa como o goHome.
    fun stepBack() {
        speaker.stop()
        val leaving = navigation.screen
        navigation.back()
        if (navigation.screen == Screen.HOME) {
            arriveHome()
            analysis.clear()
            arena.clear()
        } else if (leaving == Screen.ARENA) {
            arena.clear()
        }
    }

    // O voltar do telemóvel recua um passo sem deitar fora o trabalho (ver backAction). O botão
    // "Voltar" recua um ecrã e o "Voltar ao início" de cada ecrã vai ao início, esquecendo o caminho.
    fun goBack() {
        val hasAnswer = analysis.state.result.let { it is Analysis.Alert || it is Analysis.NoAlert }
        when (backAction(navigation.screen, hasAnswer, guide.isFirst)) {
            BackAction.EDIT_MESSAGE -> {
                speaker.stop()
                analysis.edit()
            }
            BackAction.PREVIOUS_STEP -> guide.previous()
            BackAction.PREVIOUS_SCREEN -> stepBack()
        }
    }

    // No início, voltar sai da app, como é habitual.
    BackHandler(enabled = navigation.screen != Screen.HOME, onBack = ::goBack)

    // Primeiro "Quem o ajuda?", uma só vez e só a quem não tem familiar guardado; depois a de
    // guardar mensagens, que nunca vem junto do exemplo e até ter resposta não guarda nada.
    // Antes delas, uma só vez, o exemplo. Com o guia a meio ou com um texto acabado de copiar não: a
    // pessoa pode estar aflita, e traz uma mensagem. Uma cópia antiga não conta: quase todos os
    // telemóveis têm uma, e quem instala a app ficava sem ver o exemplo.
    val waiting = if (navigation.screen == Screen.HOME) rememberWaitingCopy(copies) else null
    val brings = waiting == WaitingCopy.JUST_COPIED
    val offersTutorial = waiting != null && !brings && tutorial.asks && guide.isFirst
    val asksHelper = navigation.screen == Screen.HOME && !offersTutorial && !brings &&
        askMoment != AskMoment.NONE && (helper.asks || helper.savedName != null)
    val asksConsent = navigation.screen == Screen.HOME && !offersTutorial && !asksHelper && !brings &&
        askMoment == AskMoment.AFTER_RESULT && collector.asksConsent

    // A app muda de ecrã sem abrir janelas novas: sem este nome o TalkBack não o anunciava. Vai
    // em cada ecrã, e não no que os envolve, para o Android o tratar como um painel novo.
    val title = stringResource(
        when {
            offersTutorial -> R.string.tutorial_offer_title
            asksHelper -> R.string.helper_title
            asksConsent -> R.string.consent_title
            else -> titleOf(navigation.screen)
        },
    )
    val pane = Modifier.semantics { paneTitle = title }

    // O fundo fica por trás enquanto o ecrã novo aparece.
    // O que cada ecrã tem escolhido (por exemplo a pergunta de "É mesmo da família?") fica guardado
    // enquanto o ecrã está no caminho, para voltar a ele e o encontrar como estava.
    val stateHolder = rememberSaveableStateHolder()
    val path = navigation.savedPath()
    val kept = remember { mutableSetOf<String>() }
    LaunchedEffect(path) {
        // Um ecrã que saiu do caminho (voltar, início, partilha) esquece o que tinha escolhido.
        (kept - path.toSet()).forEach(stateHolder::removeState)
        // O início está sempre no caminho, mas "Voltar ao início" mostra-o de novo desde o princípio:
        // sem a ajuda nem a lista abertas, e sem o "nada copiado" de há pouco.
        if (navigation.screen != Screen.HOME) stateHolder.removeState(Screen.HOME.name)
        kept.clear()
        kept.addAll(path)
    }

    // Um só lambda enquanto os objetos são os mesmos: uma referência nova a cada recomposição
    // refazia os botões "Voltar" de todos os ecrãs sem necessidade.
    val onStepBack = remember(navigation, analysis, arena, speaker) { { stepBack() } }
    CompositionLocalProvider(LocalStepBack provides if (navigation.canStepBack) onStepBack else null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Appear(key = listOf(navigation.screen, offersTutorial, asksHelper, asksConsent), modifier = Modifier.fillMaxSize()) {
                stateHolder.SaveableStateProvider(navigation.screen.name) {
                    when (navigation.screen) {
                        Screen.HOME -> if (offersTutorial) {
                            TutorialOffer(
                                onTry = {
                                    speaker.stop()
                                    tutorial.answer()
                                    navigation.open(Screen.TUTORIAL)
                                },
                                onSkip = {
                                    speaker.stop()
                                    tutorial.answer()
                                },
                                modifier = pane,
                                speech = speaker.state,
                                onListen = speaker::speak,
                                onStopListening = speaker::stop,
                            )
                        } else if (asksHelper) {
                            HelperScreen(
                                helper = helper,
                                modifier = pane,
                                speech = speaker.state,
                                onListen = speaker::speak,
                                onStopListening = speaker::stop,
                                onPicking = { pickingContact = it },
                            )
                        } else if (asksConsent) {
                            ConsentScreen(
                                onChoose = collector::choose,
                                onBack = {
                                    speaker.stop()
                                    askMoment = AskMoment.NONE
                                },
                                modifier = pane,
                                speech = speaker.state,
                                onListen = speaker::speak,
                                onStopListening = speaker::stop,
                            )
                        } else {
                            // Também quando a app volta ao ecrã, por exemplo no dia seguinte.
                            LifecycleEventEffect(Lifecycle.Event.ON_START) { collector.lookForQuestion() }
                            val apps = remoteApps()
                            HomeScreen(
                                resumeStep = if (guide.isFirst) null else guide.number,
                                totalSteps = guide.total,
                                onOpen = navigation::open,
                                copy = waiting ?: WaitingCopy.NONE,
                                canCheck = copies::canCheck,
                                onNothingToCheck = copies::checked,
                                // Só com texto copiado: cola, analisa e abre o resultado.
                                onVerify = { text ->
                                    copies.checked()
                                    analysis.paste(text)
                                    navigation.open(Screen.ANALYSIS)
                                },
                                onType = {
                                    analysis.write()
                                    navigation.open(Screen.ANALYSIS)
                                },
                                modifier = pane,
                                speech = speaker.state,
                                onListen = speaker::speak,
                                onStopListening = speaker::stop,
                                privacy = privacyText(collector),
                                remoteWarning = { RemoteAppsWarning(apps) },
                                // Só aparece depois do primeiro aviso.
                                pendingIncidents = if (incidents.incidents.isEmpty()) {
                                    null
                                } else {
                                    incidents.pendingCount
                                },
                                question = {
                                    FeedbackCard(
                                        snippet = collector.question?.snippet,
                                        thanked = collector.thanked,
                                        onAnswer = collector::answer,
                                    )
                                },
                            )
                        }

                        Screen.SETTINGS -> SettingsScreen(
                            modifier = pane,
                            language = AppLanguage.ofTag(stringResource(R.string.speech_language)),
                            onLanguage = onLanguage,
                            appearance = appearance,
                            onAppearance = onAppearance,
                            textSize = textSize,
                            onTextSize = onTextSize,
                            canCollect = collector.available,
                            consent = collector.consent,
                            onConsent = collector::choose,
                            onBack = ::goHome,
                            voiceSlow = speaker.slow,
                            voiceAuto = speaker.autoRead,
                            onVoiceAuto = speaker::chooseAutoRead,
                            onVoiceSlow = speaker::chooseSlow,
                            onTryVoice = speaker::speak,
                            speech = speaker.state,
                            onOpenArena = {
                                speaker.stop()
                                navigation.open(Screen.ARENA)
                            },
                        )

                        Screen.ANALYSIS -> {
                            val apps = remoteApps()
                            AnalysisScreen(
                                modifier = pane,
                                state = analysis.state,
                                onMessageChange = analysis::onMessageChange,
                                onAnalyze = analysis::analyze,
                                onPaste = { text ->
                                    copies.checked()
                                    analysis.paste(text)
                                },
                                onClear = analysis::clear,
                                onBack = ::goHome,
                                speech = speaker.state,
                                onListen = speaker::speak,
                                onStopListening = speaker::stop,
                                familyCall = { CallFamilyButton() },
                                otherCall = { CallFamilyButton(parts = CallParts.REST) },
                                onFamilyCheck = {
                                    speaker.stop()
                                    navigation.open(Screen.FAMILY_CHECK)
                                },
                                quickCall = { problem ->
                                    CallFamilyButton(
                                        parts = CallParts.MAIN,
                                        primary = true,
                                        problemState = problem,
                                    )
                                },
                                onAlreadyActed = {
                                    speaker.stop()
                                    navigation.open(Screen.SCAM_GUIDE)
                                },
                                onThinksReal = analysis::thinksReal,
                                onConfirmedReal = analysis::confirmedReal,
                                remoteApps = apps,
                                autoRead = speaker.autoRead,
                                onReadHandled = analysis::readHandled,
                            )
                        }

                        Screen.FAMILY_CHECK -> FamilyCheckScreen(
                            modifier = pane,
                            onBack = ::goHome,
                            onOpenGuide = {
                                speaker.stop()
                                // Voltar do guia regressa a "É mesmo da família?".
                                navigation.open(Screen.SCAM_GUIDE)
                            },
                            speech = speaker.state,
                            onListen = speaker::speak,
                            onStopListening = speaker::stop,
                            startCall = { CallFamilyButton(primary = true, explains = false) },
                            familyCall = { CallFamilyButton() },
                        )

                        Screen.SCAM_GUIDE -> ScamGuideScreen(
                            modifier = pane,
                            // Nulo: falta responder "O que aconteceu?".
                            step = if (guide.asksSituation) null else guide.step,
                            number = guide.number,
                            total = guide.total,
                            remoteApps = if (guide.step == ScamStep.CHECK_DEVICE) remoteApps() else emptyList(),
                            onSituation = guide::choose,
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

                        Screen.KNOWN_SCAMS -> KnownScamsScreen(
                            modifier = pane,
                            onBack = ::goHome,
                            // Voltar do guia ou do treino regressa a "Aprender e treinar".
                            onOpenGuide = { navigation.open(Screen.SCAM_GUIDE) },
                            onTrain = { navigation.open(Screen.TRAINING) },
                            onTutorial = { navigation.open(Screen.TUTORIAL) },
                        )

                        Screen.INCIDENTS -> IncidentsScreen(
                            modifier = pane,
                            incidents = incidents.incidents,
                            onResolve = { id, resolution ->
                                speaker.stop()
                                incidents.resolve(id, resolution)
                                // Voltar do guia regressa aos avisos.
                                if (resolution == Resolution.ACTED) {
                                    navigation.open(Screen.SCAM_GUIDE)
                                }
                            },
                            onShared = incidents::markShared,
                            onReopen = { id ->
                                speaker.stop()
                                incidents.reopen(id)
                            },
                            onClear = incidents::clear,
                            onBack = ::goHome,
                            speech = speaker.state,
                            onListen = speaker::speak,
                            onStopListening = speaker::stop,
                        )

                        Screen.TUTORIAL -> TutorialScreen(
                            modifier = pane,
                            textSize = textSize,
                            onTextSize = onTextSize,
                            onHome = ::goHome,
                            onStart = {
                                goHome()
                                askMoment = AskMoment.AFTER_EXAMPLE
                            },
                            speech = speaker.state,
                            onListen = speaker::speak,
                            onStopListening = speaker::stop,
                        )

                        Screen.TRAINING -> TrainingScreen(
                            modifier = pane,
                            onBack = ::goHome,
                            speech = speaker.state,
                            onListen = speaker::speak,
                            onStopListening = speaker::stop,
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
    }
}
