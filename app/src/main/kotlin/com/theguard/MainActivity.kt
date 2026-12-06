package com.theguard

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.theguard.arena.loadBundledArena
import com.theguard.guide.PreferencesProgressStore
import com.theguard.guide.ScamGuide
import com.theguard.navigation.NavigationViewModel
import com.theguard.share.SharedInput
import com.theguard.share.isNewShare
import com.theguard.share.readSharedInput
import com.theguard.speech.AndroidSpeechEngine
import com.theguard.speech.Speaker
import com.theguard.ui.GuardApp
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.arena.ArenaViewModel
import com.theguard.ui.theme.GuardTheme

private const val KEY_SCREEN = "screen"

/** Ponto de entrada da app. Entrega o que foi partilhado e mostra os ecrãs. */
class MainActivity : ComponentActivity() {
    private val viewModel: AnalysisViewModel by viewModels()
    private val arenaViewModel: ArenaViewModel by viewModels {
        ArenaViewModel.factory { loadBundledArena(applicationContext) }
    }
    private val navigation: NavigationViewModel by viewModels()
    private lateinit var speaker: Speaker
    private lateinit var scamGuide: ScamGuide

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideFromRecents()
        speaker = Speaker(AndroidSpeechEngine(this))
        scamGuide = ScamGuide(PreferencesProgressStore(this))
        if (savedInstanceState != null) {
            navigation.restore(savedInstanceState.getString(KEY_SCREEN))
        }
        if (isNewShare(recreated = savedInstanceState != null, intentFlags = intent.flags)) {
            handleShare(intent)
        }
        setContent {
            GuardTheme {
                GuardApp(navigation, viewModel, arenaViewModel, scamGuide, speaker)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Uma partilha abre outra janela da app, que pode ter avançado o guia.
        scamGuide.reload()
    }

    /** O ecrã aberto volta depois de o Android fechar a app. A mensagem não é guardada. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SCREEN, navigation.screen.name)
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

    // A miniatura dos recentes mostraria a mensagem. Em Android antigo não há forma de a
    // esconder sem também bloquear as capturas de ecrã.
    private fun hideFromRecents() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }
    }

    private fun handleShare(intent: Intent) {
        val input = sharedInputFrom(intent)
        viewModel.onShared(input)
        // Uma partilha vai para a análise: o que estava na arena não fica em memória.
        if (input != SharedInput.None) arenaViewModel.clear()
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
