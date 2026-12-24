package com.theguard.share

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.theguard.MainActivity
import com.theguard.core.privacy.Redactor
import com.theguard.core.text.Links

// Enviar o resultado a um familiar. A app não envia nada sozinha: abre a folha "Partilhar" do
// Android e é a pessoa que escolhe a quem e por onde.

/** Quanto da mensagem vai no texto enviado. Chega para o familiar perceber do que se trata. */
const val SHARED_MESSAGE_MAX_CHARS = 500

private const val CUT_MARK = "..."
private const val SHARE_TYPE = "text/plain"

// Qualquer coisa com a forma "nome.xx", incluindo emails e os endereços que [Links] deixa passar
// ("correios.eu"). É mais larga de propósito: o WhatsApp e as SMS tornam-nos clicáveis, e numa
// mensagem que vai para outra pessoa tirar a mais não faz mal.
// O "(?<!\S)" só a deixa começar no início de uma palavra: sem ele, uma palavra enorme sem
// espaços era percorrida outra vez a partir de cada letra e bloqueava a partilha.
private val addressLike = Regex("""(?<!\S)\S*[\p{L}\p{N}]\.\p{L}{2,}(?:\S*[\p{L}\p{N}/])?""")

/**
 * A mensagem pronta a enviar: cada link ou email trocado por [linkRemoved], para o familiar não
 * carregar nele por engano, cada código ou palavra-passe por [codeRemoved], e cortada em
 * [SHARED_MESSAGE_MAX_CHARS]. Limpa-se antes de cortar, para o corte não deixar metade de um
 * endereço ou de um código que já não se reconhecia.
 */
fun messageForSharing(message: String, linkRemoved: String, codeRemoved: String): String {
    val withoutLinks = Links.pattern.replace(message.trim(), linkRemoved)
    val withoutAddresses = addressLike.replace(withoutLinks, linkRemoved)
    val clean = Redactor.maskSecrets(withoutAddresses, codeRemoved)
    if (clean.length <= SHARED_MESSAGE_MAX_CHARS) return clean
    var cut = clean.take(SHARED_MESSAGE_MAX_CHARS)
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
    // A própria app fica de fora da lista: partilhar para ela só substituía a análise no ecrã.
    val chooser = Intent.createChooser(send, null).putExtra(
        Intent.EXTRA_EXCLUDE_COMPONENTS,
        arrayOf(ComponentName(context, MainActivity::class.java)),
    )
    return try {
        context.startActivity(chooser)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
