package com.theguard

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.theguard.share.SharedInput
import com.theguard.share.readSharedInput
import com.theguard.speech.AndroidSpeechEngine
import com.theguard.speech.Speaker
import com.theguard.ui.analysis.AnalysisScreen
import com.theguard.ui.analysis.AnalysisViewModel
import com.theguard.ui.family.CallFamilyButton
import com.theguard.ui.theme.GuardTheme

/** Ponto de entrada da app. Entrega o que foi partilhado ao ViewModel e mostra o ecrã. */
class MainActivity : ComponentActivity() {
    private val viewModel: AnalysisViewModel by viewModels()
    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideFromRecents()
        speaker = Speaker(AndroidSpeechEngine(this))
        // Só uma partilha nova conta. Quando a atividade é recriada (rotação, processo morto
        // ou regresso pelos recentes), o Android volta a entregar a partilha antiga.
        if (savedInstanceState == null && !openedFromRecents(intent)) {
            handleShare(intent)
        }
        setContent {
            GuardTheme {
                AnalysisScreen(
                    state = viewModel.state,
                    onMessageChange = viewModel::onMessageChange,
                    onAnalyze = viewModel::analyze,
                    onPaste = viewModel::paste,
                    onClear = viewModel::clear,
                    speech = speaker.state,
                    onListen = speaker::speak,
                    onStopListening = speaker::stop,
                    familyCall = { CallFamilyButton() },
                )
            }
        }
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

    private fun openedFromRecents(intent: Intent): Boolean =
        intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0

    private fun handleShare(intent: Intent) {
        viewModel.onShared(sharedInputFrom(intent))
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
