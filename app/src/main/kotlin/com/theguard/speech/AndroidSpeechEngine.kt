package com.theguard.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.theguard.R
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val PREPARE_TIMEOUT_MILLIS = 8_000L

// Para o Android, 1 é a velocidade normal da voz e menos do que 1 é mais devagar. Nas definições
// do telemóvel a mesma velocidade é guardada em percentagem.
private const val PHONE_RATE_PERCENT = 100
private const val SLOW_FACTOR = 0.7f

/** [SpeechEngine] feito com a voz do próprio telemóvel. Responde sempre na linha principal. */
class AndroidSpeechEngine(context: Context) : SpeechEngine {
    private val appContext = context.applicationContext

    // A língua da voz é a dos textos que se leem: pt-PT, ou inglês com a app em inglês. Vem do
    // contexto da atividade, que já tem a língua escolhida para a app.
    private val voiceLocale: Locale =
        Locale.forLanguageTag(context.getString(R.string.speech_language))
    private val mainThread = Handler(Looper.getMainLooper())

    // O Android avisa noutra linha de execução, por isso o mapa tem de a aguentar.
    private val waitingForEnd = ConcurrentHashMap<String, (Boolean) -> Unit>()
    private var textToSpeech: TextToSpeech? = null
    private var readings = 0

    // A velocidade escolhida nas definições de voz do telemóvel: "normal" na app é essa, para
    // não ficar mais depressa do que a pessoa já tinha escolhido.
    private val phoneRate: Float = Settings.Secure.getInt(
        appContext.contentResolver,
        Settings.Secure.TTS_DEFAULT_RATE,
        PHONE_RATE_PERCENT,
    ) / PHONE_RATE_PERCENT.toFloat()
    private var speechRate = phoneRate

    private val listener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String) = Unit

        override fun onDone(utteranceId: String) = finish(utteranceId, true)

        override fun onStop(utteranceId: String, interrupted: Boolean) = finish(utteranceId, true)

        @Deprecated("O Android ainda obriga a implementar")
        override fun onError(utteranceId: String) = finish(utteranceId, false)

        override fun onError(utteranceId: String, errorCode: Int) = finish(utteranceId, false)
    }

    override fun prepare(onReady: (Boolean) -> Unit) {
        var answered = false
        fun answer(ready: () -> Boolean) {
            if (answered) return
            answered = true
            onReady(ready())
        }
        textToSpeech = TextToSpeech(appContext) { status ->
            // Sem voz instalada o Android responde antes de o construtor acabar: adiar a
            // resposta garante que o textToSpeech já está guardado.
            mainThread.post { answer { status == TextToSpeech.SUCCESS && useAppLanguage() } }
        }
        // Há motores de voz que nunca respondem (desativados ou a atualizar): sem este prazo
        // o ecrã ficava para sempre a dizer que está a ler.
        mainThread.postDelayed({ answer { false } }, PREPARE_TIMEOUT_MILLIS)
    }

    override fun speak(text: String, onFinished: (Boolean) -> Unit): Boolean {
        val voice = textToSpeech ?: return false
        val id = "reading-${++readings}"
        waitingForEnd[id] = onFinished
        // Aqui, e não na preparação: assim vale também uma escolha feita depois.
        voice.setSpeechRate(speechRate)
        val started = voice.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS
        if (!started) waitingForEnd.remove(id)
        return started
    }

    override fun setSlow(slow: Boolean) {
        speechRate = if (slow) phoneRate * SLOW_FACTOR else phoneRate
    }

    override fun stop() {
        textToSpeech?.stop()
    }

    override fun shutdown() {
        // O prazo e as respostas por entregar já não interessam a ninguém.
        mainThread.removeCallbacksAndMessages(null)
        waitingForEnd.clear()
        textToSpeech?.shutdown()
        textToSpeech = null
    }

    private fun useAppLanguage(): Boolean {
        val voice = textToSpeech ?: return false
        // Valores negativos: falta a voz ou a língua não é suportada.
        if (voice.setLanguage(voiceLocale) < TextToSpeech.LANG_AVAILABLE) return false
        voice.setOnUtteranceProgressListener(listener)
        return true
    }

    private fun finish(id: String, finishedWell: Boolean) {
        val onFinished = waitingForEnd.remove(id) ?: return
        mainThread.post { onFinished(finishedWell) }
    }
}
