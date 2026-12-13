package com.theguard.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.theguard.core.text.Links

// Enviar o resultado a um familiar. A app não envia nada sozinha: abre a folha "Partilhar" do
// Android e é a pessoa que escolhe a quem e por onde.

/** Quanto da mensagem vai no texto enviado. Chega para o familiar perceber do que se trata. */
const val SHARED_MESSAGE_MAX_CHARS = 500

private const val CUT_MARK = "..."
private const val SHARE_TYPE = "text/plain"

/**
 * A mensagem pronta a enviar: cada link trocado por [linkRemoved], para o familiar não carregar
 * nele por engano, e cortada em [SHARED_MESSAGE_MAX_CHARS]. Os links saem primeiro, para o corte
 * não deixar metade de um endereço que já não se reconhecia.
 */
fun messageForSharing(message: String, linkRemoved: String): String {
    val withoutLinks = Links.pattern.replace(message.trim(), linkRemoved)
    if (withoutLinks.length <= SHARED_MESSAGE_MAX_CHARS) return withoutLinks
    var cut = withoutLinks.take(SHARED_MESSAGE_MAX_CHARS)
    // Não parte um emoji ao meio: ficava um carácter estragado no fim.
    if (cut.last().isHighSurrogate()) cut = cut.dropLast(1)
    return cut.trimEnd() + CUT_MARK
}

/**
 * O texto todo, um bloco por parágrafo: o pedido de ajuda, o que a app disse e a mensagem.
 * Recebe os textos já escritos na língua da app, para se testar sem telemóvel.
 */
fun sharedText(intro: String, verdict: String, message: String): String =
    listOf(intro, verdict, message).joinToString("\n\n")

/** Abre a folha "Partilhar" do Android com [text]. `false` se não houver por onde partilhar. */
fun openShareSheet(context: Context, text: String): Boolean {
    val send = Intent(Intent.ACTION_SEND)
        .setType(SHARE_TYPE)
        .putExtra(Intent.EXTRA_TEXT, text)
    return try {
        context.startActivity(Intent.createChooser(send, null))
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
