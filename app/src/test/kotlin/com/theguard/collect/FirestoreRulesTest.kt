package com.theguard.collect

import com.theguard.core.privacy.Redactor
import com.theguard.core.rules.RuleBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * A app e as regras da base de dados têm de falar dos mesmos campos: se divergirem, a base de
 * dados recusa tudo e ninguém dá por isso. Não substitui experimentar as regras no Firebase.
 */
class FirestoreRulesTest {
    // Os testes da app correm na pasta `app/`; as regras estão na raiz do repositório.
    private val rules = File("../firestore.rules").readText()

    private fun list(vararg names: String) = names.joinToString(", ", "[", "]") { "'$it'" }

    @Test
    fun `os campos de uma mensagem sao os que a app escreve`() {
        val fields = list(
            FIELD_TEXT, FIELD_VERDICT, FIELD_RULES, FIELD_HAS_LINK, FIELD_CREATED_AT,
        )

        assertTrue("hasOnly($fields)" in rules)
        assertTrue("hasAll($fields)" in rules)
        assertTrue("match /$COLLECTION/" in rules)
    }

    @Test
    fun `os valores aceites sao os que a app usa`() {
        assertTrue("data.verdict in ${list(VERDICT_ALERT, VERDICT_NO_ALERT)}" in rules)
        assertTrue("hasOnly(${list(FIELD_FEEDBACK)})" in rules)
        val answers = list(*Feedback.entries.map { it.code }.toTypedArray())
        assertTrue("data.feedback in $answers" in rules)
        assertTrue("data.text.size() <= ${Redactor.MAX_CHARS}" in rules)
    }

    @Test
    fun `a base de dados conhece exatamente as regras da app`() {
        val accepted = Regex("""data\.rules\.hasOnly\(\[([^\]]*)]\)""").find(rules)!!.groupValues[1]
        val ids = Regex("'([^']+)'").findAll(accepted).map { it.groupValues[1] }.toSet()

        assertEquals(RuleBook.rules.map { it.id }.toSet(), ids)
    }

    @Test
    fun `a recolha fecha depois do prazo e so aceita nomes gerados ao acaso`() {
        assertTrue("request.time < timestamp.date(2027, 4, 1)" in rules)
        assertTrue("message.matches('^[A-Za-z0-9]{20}$')" in rules)
    }

    @Test
    fun `a resposta so se junta uma vez`() {
        assertTrue("allow update: if !('$FIELD_FEEDBACK' in resource.data)" in rules)
    }

    @Test
    fun `ninguem pode ler as mensagens`() {
        val reads = Regex("""allow\s+(?:read|get|list)[^;]*;""").findAll(rules).map { it.value }

        assertEquals(listOf("allow read: if false;"), reads.toList())
    }
}
