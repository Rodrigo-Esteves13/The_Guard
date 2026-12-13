package com.theguard.family

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract

/**
 * Pede ao Android para a pessoa escolher um número na lista de contactos. Não é preciso a
 * permissão de ler contactos: o Android só dá acesso ao número escolhido.
 */
class PickPhoneNumber : ActivityResultContract<Unit, Uri?>() {
    override fun createIntent(context: Context, input: Unit): Intent =
        Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)

    /** Nulo se a pessoa voltou atrás sem escolher. */
    override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
        intent?.data?.takeIf { resultCode == Activity.RESULT_OK && it.scheme == "content" }
}

/** Abre a lista de contactos; `false` se o telemóvel não conseguiu. */
fun ActivityResultLauncher<Unit>.openContacts(): Boolean =
    try {
        launch(Unit)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        // Por exemplo, um perfil de trabalho que não deixa abrir os contactos.
        false
    }

/**
 * O nome e o número do contacto escolhido, para guardar o familiar nas Definições. Também não
 * precisa da permissão de ler contactos.
 */
fun readPickedContact(context: Context, contact: Uri): PickedContact? =
    try {
        context.contentResolver
            .query(contact, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    PickedContact(name = cursor.getString(0), number = cursor.getString(1))
                } else {
                    null
                }
            }
    } catch (e: RuntimeException) {
        // A resposta vem de outra aplicação: um erro dela não pode fechar a nossa.
        null
    }

/** O número do contacto escolhido. Não é guardado nem registado. */
fun readPhoneNumber(context: Context, contact: Uri): String? =
    try {
        context.contentResolver
            .query(contact, arrayOf(Phone.NUMBER), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    } catch (e: RuntimeException) {
        // A resposta vem de outra aplicação: um erro dela não pode fechar a nossa.
        null
    }

/** Abre o marcador (`ACTION_DIAL`, nunca faz a chamada). `false` se não houver telefone. */
fun openDialer(context: Context, number: String?): Boolean {
    val intent = Intent(Intent.ACTION_DIAL)
    if (number != null) intent.data = Uri.fromParts("tel", number, null)
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
}
