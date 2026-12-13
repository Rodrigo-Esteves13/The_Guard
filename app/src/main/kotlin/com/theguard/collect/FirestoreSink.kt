package com.theguard.collect

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

// Os mesmos nomes que em firestore.rules (há um teste).
internal const val COLLECTION = "messages"
internal const val FIELD_TEXT = "text"
internal const val FIELD_VERDICT = "verdict"
internal const val FIELD_RULES = "rules"
internal const val FIELD_HAS_LINK = "hasLink"
internal const val FIELD_CREATED_AT = "createdAt"
internal const val FIELD_FEEDBACK = "feedback"
internal const val VERDICT_ALERT = "alert"
internal const val VERDICT_NO_ALERT = "no_alert"

/** A base de dados, se a app foi compilada com `google-services.json`. */
fun databaseSink(context: Context): SampleSink =
    if (FirebaseApp.getApps(context).isEmpty()) NoDatabase else FirestoreSink()

/**
 * Cloud Firestore. A biblioteca guarda no telemóvel o que se escreve e envia quando há internet,
 * mesmo que a app seja fechada e aberta outra vez entretanto. Por isso nada aqui espera por
 * resposta.
 *
 * A app só escreve: as regras da base de dados não deixam ler.
 */
class FirestoreSink : SampleSink {
    override val available = true

    // Só se liga à base de dados quando é preciso: quem disse "não" nunca chega aqui.
    private val database by lazy { FirebaseFirestore.getInstance() }

    override fun send(sample: Sample, onRejected: (String) -> Unit): String {
        // O nome é criado no telemóvel, ao acaso: funciona sem internet.
        val document = database.collection(COLLECTION).document()
        document.set(
            mapOf(
                FIELD_TEXT to sample.text,
                FIELD_VERDICT to if (sample.alert) VERDICT_ALERT else VERDICT_NO_ALERT,
                FIELD_RULES to sample.rules,
                FIELD_HAS_LINK to sample.hasLink,
                // A hora é a do servidor: a do telemóvel pode estar errada.
                FIELD_CREATED_AT to FieldValue.serverTimestamp(),
            ),
        ).addOnFailureListener { error ->
            // Recusada pelo servidor (por exemplo, pelas regras): não ficou lá. Só se a app
            // estiver aberta quando a recusa chega; se não, fica na lista e ninguém a lê.
            logFailure(OPERATION_SEND, error)
            onRejected(document.id)
        }
        return document.id
    }

    override fun answer(id: String, feedback: Feedback) {
        database.collection(COLLECTION).document(id).update(FIELD_FEEDBACK, feedback.code)
            .addOnFailureListener { logFailure(OPERATION_ANSWER, it) }
    }

    override fun delete(id: String) {
        database.collection(COLLECTION).document(id).delete()
            .addOnFailureListener { logFailure(OPERATION_DELETE, it) }
    }

    override fun resume() {
        // A biblioteca guarda o que ficou por enviar, mas só volta a tentar quando a app faz a
        // primeira operação na base de dados. Ligar a rede é essa operação: sem ela, quem abre
        // a app só para ler o início nunca acabava os envios (nem os apagamentos) pendentes.
        database.enableNetwork()
    }
}

private const val LOG_TAG = "TheGuard"
private const val OPERATION_SEND = "send"
private const val OPERATION_ANSWER = "answer"
private const val OPERATION_DELETE = "delete"

/**
 * Regista que uma operação falhou: só o nome da operação e o código do erro. Nunca o texto da
 * mensagem, nem a descrição do erro, que pode trazer dados.
 */
private fun logFailure(operation: String, error: Exception) {
    val code = (error as? FirebaseFirestoreException)?.code?.name ?: error.javaClass.simpleName
    Log.w(LOG_TAG, "$operation failed: $code")
}
