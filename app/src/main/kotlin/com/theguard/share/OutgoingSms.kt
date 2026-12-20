package com.theguard.share

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.theguard.family.SavedRelative

// "Enviar SMS a {nome}": abre a app de mensagens do telemóvel com o texto já escrito. Não envia
// nada sozinha e não precisa de permissão (nunca SEND_SMS): quem carrega em "enviar" é a pessoa.

/** A ação do Android para escrever uma mensagem a alguém (é `Intent.ACTION_SENDTO`). */
const val SMS_ACTION = "android.intent.action.SENDTO"

/** O que se pede à app de mensagens. Separado do `Intent` para se testar sem telemóvel. */
data class SmsDraft(val action: String, val address: String, val body: String)

// Além dos algarismos, um número pode ter estes separadores, que saem do endereço.
private const val NUMBER_SEPARATORS = " -()."

/**
 * Só algarismos e, no início, o "+": espaços, hífenes, pontos e parênteses saem. Qualquer outro
 * carácter (por exemplo "?", "&" ou letras) faz o número não servir, em vez de se juntar o que
 * sobra: nada que não seja número pode acrescentar partes ao endereço.
 */
private fun smsNumber(number: String): String? {
    val trimmed = number.trim()
    val body = trimmed.removePrefix("+")
    if (body.any { it !in '0'..'9' && it !in NUMBER_SEPARATORS }) return null
    val digits = body.filter { it in '0'..'9' }
    if (digits.isEmpty()) return null
    return if (trimmed.startsWith("+")) "+$digits" else digits
}

/**
 * O pedido de SMS para o familiar guardado, com o mesmo texto da partilha ([sharedText]: sem links
 * nem códigos). O número vem só do familiar guardado, nunca da mensagem analisada. Nulo se não há
 * familiar ou se o número guardado não serve.
 */
fun smsDraftFor(relative: SavedRelative?, text: String): SmsDraft? {
    val number = relative?.let { smsNumber(it.number) } ?: return null
    return SmsDraft(SMS_ACTION, "smsto:$number", text)
}

/** Abre a app de mensagens com [draft]. `false` se o telemóvel não tiver nenhuma. */
fun openSmsApp(context: Context, draft: SmsDraft): Boolean {
    val intent = Intent(draft.action, Uri.parse(draft.address))
        // "sms_body" é o que as apps de SMS leem; EXTRA_TEXT cobre as que preferem o habitual.
        .putExtra("sms_body", draft.body)
        .putExtra(Intent.EXTRA_TEXT, draft.body)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
