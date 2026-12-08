package com.theguard.collect

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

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

    override fun send(sample: Sample): String {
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
        )
        return document.id
    }

    override fun answer(id: String, feedback: Feedback) {
        database.collection(COLLECTION).document(id).update(FIELD_FEEDBACK, feedback.code)
    }

    override fun delete(id: String) {
        database.collection(COLLECTION).document(id).delete()
    }

    override fun resume() {
        database.enableNetwork()
    }
}
