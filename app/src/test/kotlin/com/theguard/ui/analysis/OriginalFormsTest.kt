package com.theguard.ui.analysis

import com.theguard.R
import com.theguard.core.bayes.NaiveBayesDetector
import com.theguard.core.detect.Signal
import org.junit.Assert.assertEquals
import org.junit.Test

private fun shown(message: String, word: String): String? = originalForms(message)[word]

class OriginalFormsTest {
    @Test
    fun `mostra a palavra com acento e em minusculas`() {
        assertEquals("número", shown("Mudei de NÚMERO.", "numero"))
    }

    @Test
    fun `com as duas formas fica a acentuada, em qualquer ordem`() {
        assertEquals("código", shown("o codigo, o código", "codigo"))
        assertEquals("código", shown("o código, o codigo", "codigo"))
    }

    @Test
    fun `sem acento fica como foi escrita`() {
        assertEquals("codigo", shown("Manda o codigo", "codigo"))
    }

    @Test
    fun `invisiveis no meio nao partem a palavra`() {
        assertEquals("número", shown("nú\u200Bme\u00ADro", "numero"))
    }

    @Test
    fun `um acento escrito a parte junta-se a letra`() {
        assertEquals("código", shown("co\u0301digo", "codigo"))
    }

    @Test
    fun `n com o sinal de ordinal e a palavra numero`() {
        assertEquals("nº", shown("Este é o meu nº", "numero"))
        assertEquals("n.º", shown("novo n.º", "numero"))
        assertEquals("número", shown("nº novo, número novo", "numero"))
    }

    @Test
    fun `so muda o que se mostra, e o que nao se encontra fica como esta`() {
        val signal = Signal(NaiveBayesDetector.WORD_ID_PREFIX + "numero", "A palavra \"numero\" é mais comum em burlas.")
        val forms = originalForms("Outro texto com número")

        assertEquals(
            Line.Resource(R.string.reason_bayes_word, listOf("número")),
            signalLine(signal, forms),
        )
        assertEquals(
            Line.Resource(R.string.reason_bayes_word, listOf("numero")),
            signalLine(signal, originalForms("nada")),
        )
        assertEquals(NaiveBayesDetector.WORD_ID_PREFIX + "numero", signal.id)
    }
}
