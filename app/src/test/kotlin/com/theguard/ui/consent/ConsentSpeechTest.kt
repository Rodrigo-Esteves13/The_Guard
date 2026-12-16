package com.theguard.ui.consent

import com.theguard.R
import org.junit.Assert.assertEquals
import org.junit.Test

/** A leitura em voz alta da pergunta sobre guardar mensagens. */
class ConsentSpeechTest {
    @Test
    fun `le a pergunta, o essencial e as duas respostas antes das explicacoes`() {
        assertEquals(
            listOf(
                R.string.consent_question,
                R.string.consent_short,
                R.string.consent_yes,
                R.string.consent_no,
                R.string.consent_why,
                R.string.consent_removed,
                R.string.consent_where,
            ),
            ConsentSpeech,
        )
    }
}
