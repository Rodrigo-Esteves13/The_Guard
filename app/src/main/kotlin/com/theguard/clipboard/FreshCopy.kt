package com.theguard.clipboard

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import com.theguard.core.text.Links
import com.theguard.ui.common.limitInput
import com.theguard.ui.common.readClipboardText

/**
 * A app verifica sozinha a mensagem acabada de copiar, quando se volta a ela. Com `false` nada se lê
 * sem um toque: o início mostra "Já copiou. Agora verifique." e o botão "Verificar agora".
 */
internal const val AUTO_CHECK_COPIES = true

/** Uma cópia mais velha do que isto já não se verifica sozinha: pode ser de outro assunto. */
internal const val FRESH_COPY_MILLIS = 10 * 60 * 1000L

/** Menos palavras do que isto pode ser uma senha, um número, um nome ou uma morada curta. */
internal const val MESSAGE_MIN_WORDS = 5

/** O mesmo, quando é a pessoa a carregar em "Verificar agora": "Liga-me já" é uma mensagem. */
internal const val ASKED_MIN_WORDS = 2

private const val FILE_NAME = "fresh_copy"
private const val KEY_HANDLED_UP_TO = "handled_up_to"
private const val KEY_CHECKED_AT = "checked_at"
private const val ANY_TEXT = "text/*"
// O mesmo que ClipDescription.EXTRA_IS_SENSITIVE, que só tem nome desde o Android 13.
private const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
// Entre espaços e com alguma letra: uma senha comprida conta como uma palavra só.
private val Word = Regex("""(?<!\S)\S*?\p{L}\S*""")

/**
 * Esta cópia é nova e pode ser verificada sem a pessoa carregar em nada? Decide só com a descrição:
 * nesta altura ainda não se leu o que está copiado.
 *
 * @param copiedAt quando se copiou, em milissegundos; zero se o telemóvel não o disser.
 * @param sensitive a app de onde veio marcou a cópia como senha ou parecido.
 * @param handledUpTo tudo o que foi copiado até esta hora já foi visto.
 */
internal fun isFreshCopy(
    isText: Boolean,
    sensitive: Boolean,
    copiedAt: Long,
    handledUpTo: Long,
    now: Long,
): Boolean =
    isText && !sensitive && copiedAt > handledUpTo && now - copiedAt in 0..FRESH_COPY_MILLIS

/** Tem palavras que cheguem para ser uma mensagem, ou um endereço (há burlas só com o link). */
internal fun looksLikeMessage(text: String): Boolean =
    hasWords(text, MESSAGE_MIN_WORDS) || Links.present(text)

/**
 * A pessoa carregou em "Verificar agora": isto pode ser a mensagem? Uma só palavra, ou um número, pode
 * ser uma senha, que não se mostra no ecrã. Se a cópia vem marcada como senha, a exigência é a mesma de
 * quando a app verifica sozinha.
 */
internal fun canBeMessage(text: String, sensitive: Boolean): Boolean =
    looksLikeMessage(text) || (!sensitive && hasWords(text, ASKED_MIN_WORDS))

private fun hasWords(text: String, atLeast: Int): Boolean =
    Word.findAll(text).take(atLeast).count() == atLeast

/**
 * A mensagem que a pessoa copiou noutra app. Guarda só horas, nunca o texto.
 *
 * @param clock a hora atual em milissegundos, a mesma que o Android usa para a hora de uma cópia.
 */
class FreshCopy(
    private val context: Context,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    /**
     * A mensagem copiada de novo, ou nulo. Cada cópia só sai uma vez. Só se chama com a janela em
     * foco: desde o Android 10, sem foco não há acesso ao que está copiado.
     */
    fun take(): String? {
        val clip = description() ?: return null
        val fresh = isFreshCopy(
            isText = clip.hasMimeType(ANY_TEXT),
            sensitive = clip.isSensitive(),
            copiedAt = clip.timestamp,
            handledUpTo = preferences.getLong(KEY_HANDLED_UP_TO, 0),
            now = clock(),
        )
        if (!fresh) return null
        handledUpTo(clip.timestamp)
        // Só aqui se lê o conteúdo. No Android 12 ou superior aparece o aviso do sistema.
        return readClipboardText(context)?.let(::limitInput)?.takeIf(::looksLikeMessage)
            ?.also { checked() }
    }

    /** O que está copiado à espera de ser verificado. Não lê o conteúdo e também precisa do foco. */
    fun waiting(): WaitingCopy {
        val clip = description() ?: return WaitingCopy.NONE
        return waitingCopy(
            isText = clip.hasMimeType(ANY_TEXT),
            sensitive = clip.isSensitive(),
            copiedAt = clip.timestamp,
            checkedAt = preferences.getLong(KEY_CHECKED_AT, 0),
            now = clock(),
        )
    }

    /** O texto copiado, que a pessoa pediu para verificar, tem forma de mensagem (ver [canBeMessage]). */
    fun canCheck(text: String): Boolean =
        canBeMessage(limitInput(text), sensitive = description()?.isSensitive() == true)

    /** O que está copiado foi verificado agora: já não está à espera. */
    fun checked() {
        val copiedAt = description()?.timestamp ?: return
        preferences.edit().putLong(KEY_CHECKED_AT, copiedAt).apply()
    }

    /**
     * O que está copiado até agora já não conta: a pessoa saiu da app (viu o que havia para ver) ou
     * trouxe outra mensagem por "Partilhar".
     */
    fun skip() = handledUpTo(clock())

    private fun description(): ClipDescription? =
        context.getSystemService(ClipboardManager::class.java)?.primaryClipDescription

    private fun handledUpTo(time: Long) {
        preferences.edit().putLong(KEY_HANDLED_UP_TO, time).apply()
    }
}

private fun ClipDescription.isSensitive(): Boolean =
    extras?.getBoolean(EXTRA_IS_SENSITIVE) == true
