package com.theguard

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.theguard.appearance.AppAppearance
import com.theguard.appearance.AppearanceSetting
import com.theguard.appearance.TextSize
import com.theguard.appearance.TextSizeSetting
import com.theguard.arena.loadBundledArena
import com.theguard.clipboard.FreshCopy
import com.theguard.collect.collectorFor
import com.theguard.detect.chosenDetector
import com.theguard.family.PreferencesHelperPromptStore
import com.theguard.family.PreferencesRelativeStore
import com.theguard.guide.PreferencesProgressStore
import com.theguard.guide.ScamGuide
import com.theguard.incidents.incidentLogFor
import com.theguard.language.LanguageSetting
import com.theguard.navigation.NavigationViewModel
import com.theguard.navigation.checksCopies
import com.theguard.share.SharedInput
import com.theguard.share.isNewShare
import com.theguard.share.readSharedInput
import com.theguard.speech.AndroidSpeechEngine
import com.theguard.speech.Speaker
import com.theguard.speech.StoredVoicePreferences
import com.theguard.tutorial.PreferencesTutorialStore
import com.theguard.tutorial.TutorialViewModel
import com.theguard.ui.GuardApp
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.helper.HelperViewModel
import com.theguard.ui.theme.GuardTheme

private const val KEY_PATH = "path"
private const val KEY_RESULT = "result"

/** Ponto de entrada da app. Entrega o que foi partilhado e mostra os ecrãs. */
class MainActivity : ComponentActivity() {
    private val viewModel: AnalysisViewModel by viewModels {
        // A recolha é da app inteira e o detetor usa o contexto da app, por isso o ViewModel não
        // fica a segurar esta atividade.
        val app = applicationContext
        AnalysisViewModel.factory(
            loadDetector = { chosenDetector(app) },
            // O registo de avisos fica só com a hora e as regras; a recolha só com autorização.
            onAnalyzed = { message, result ->
                incidentLogFor(app).onAnalyzed(message, result)
                collectorFor(app).onAnalyzed(message, result)
            },
            onAnswered = collectorFor(app)::answerNow,
            // Verificada sem a pessoa carregar em nada: fica o aviso, mas nunca vai para a recolha.
            onAutoAnalyzed = { message, result -> incidentLogFor(app).onAnalyzed(message, result) },
        )
    }
    private val arenaViewModel: ArenaViewModel by viewModels {
        // Guarda-se o contexto da app: o ViewModel dura mais do que esta atividade.
        val app = applicationContext
        ArenaViewModel.factory { loadBundledArena(app) }
    }
    private val navigation: NavigationViewModel by viewModels()
    private val helperViewModel: HelperViewModel by viewModels {
        val app = applicationContext
        HelperViewModel.factory(PreferencesRelativeStore(app), PreferencesHelperPromptStore(app))
    }
    private val tutorialViewModel: TutorialViewModel by viewModels {
        TutorialViewModel.factory(PreferencesTutorialStore(applicationContext))
    }
    // Muda logo no ecrã, sem recriar a janela.
    private var textSize by mutableStateOf(TextSize.NORMAL)
    private lateinit var speaker: Speaker
    private lateinit var scamGuide: ScamGuide
    private val freshCopy by lazy { FreshCopy(applicationContext) }

    /** Antes do Android 13, a língua escolhida é aplicada aqui. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageSetting.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appearance = AppearanceSetting.read(this)
        applySystemBars(appearance)
        hideFromRecents()
        speaker = Speaker(AndroidSpeechEngine(this), StoredVoicePreferences(this))
        scamGuide = ScamGuide(PreferencesProgressStore(this))
        val collector = collectorFor(applicationContext)
        collector.resume()
        if (savedInstanceState != null) {
            navigation.restore(savedInstanceState.getStringArrayList(KEY_PATH))
            viewModel.restoreResult(savedInstanceState.getString(KEY_RESULT))
        }
        if (isNewShare(recreated = savedInstanceState != null, intentFlags = intent.flags)) {
            handleShare(intent)
        }
        setContent {
            GuardTheme(appearance, textSize) {
                GuardApp(
                    navigation = navigation,
                    analysis = viewModel,
                    arena = arenaViewModel,
                    guide = scamGuide,
                    speaker = speaker,
                    collector = collector,
                    helper = helperViewModel,
                    tutorial = tutorialViewModel,
                    incidents = incidentLogFor(applicationContext),
                    copies = freshCopy,
                    onLanguage = { LanguageSetting.choose(this, it) },
                    appearance = appearance,
                    onAppearance = { AppearanceSetting.choose(this, it) },
                    textSize = textSize,
                    onTextSize = {
                        textSize = it
                        TextSizeSetting.save(this, it)
                    },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Também outra janela da app pode ter mudado o tamanho da letra.
        textSize = TextSizeSetting.read(this)
        // Uma partilha abre outra janela da app, que pode ter avançado o guia.
        scamGuide.reload()
    }

    /**
     * Os ecrãs abertos e o resultado voltam depois de o Android fechar a app. A mensagem nunca é
     * guardada, nem aqui nem em disco: sem ela, o resultado volta sozinho (ver `saveResult`).
     */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(KEY_PATH, navigation.savedPath())
        viewModel.savedResult()?.let { outState.putString(KEY_RESULT, it) }
    }

    /**
     * A pessoa voltou com uma mensagem acabada de copiar: a resposta aparece sem carregar em nada.
     * É aqui, e não ao abrir, porque desde o Android 10 só a janela em foco vê o que está copiado.
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus || !checksCopies(navigation.screen, viewModel.isTyping)) return
        val message = freshCopy.take() ?: return
        // "Enviar a um familiar" também deixa copiar: o texto da própria app não é uma mensagem recebida.
        if (message.startsWith(getString(R.string.share_intro))) return
        speaker.stop()
        viewModel.onCopied(message)
        openAnalysis(SharedInput.Text(message))
    }

    /** O que se copiou até sair da app já não é novidade quando se voltar. */
    override fun onPause() {
        freshCopy.skip()
        super.onPause()
    }

    /** Fora do ecrã a app cala-se. */
    override fun onStop() {
        speaker.stop()
        super.onStop()
    }

    override fun onDestroy() {
        speaker.release()
        super.onDestroy()
    }

    /** Uma partilha que chega com a app já aberta (a atividade é `singleTop`). */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShare(intent)
    }

    /**
     * Os ícones do relógio e dos botões do telemóvel seguem o aspeto da app e não o do telemóvel:
     * escuros no claro, claros no escuro. No escuro muda-se também o fundo da janela, que o tema
     * deixa claro.
     */
    private fun applySystemBars(appearance: AppAppearance) {
        val bars = if (appearance == AppAppearance.DARK) {
            window.setBackgroundDrawableResource(R.color.window_background_dark)
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
    }

    // A miniatura dos recentes mostraria a mensagem. Em Android antigo não há forma de a
    // esconder sem também bloquear as capturas de ecrã.
    private fun hideFromRecents() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }
    }

    private fun handleShare(intent: Intent) {
        val input = sharedInputFrom(intent)
        if (input == SharedInput.None) return
        // O que se partilhou ganha ao que possa estar copiado.
        freshCopy.skip()
        viewModel.onShared(input)
        openAnalysis(input)
    }

    /** Uma mensagem trazida de outra app vai para a análise: o que estava na arena não fica em memória. */
    private fun openAnalysis(input: SharedInput) {
        tutorialViewModel.onShare()
        arenaViewModel.clear()
        navigation.onShared(input)
    }

    private fun sharedInputFrom(intent: Intent): SharedInput {
        // O intent vem de outra app: um extra mal formado não pode fechar a nossa.
        val text = try {
            intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
        } catch (e: RuntimeException) {
            null
        }
        return readSharedInput(intent.action, intent.type, text)
    }
}
