package com.theguard.core.text

import com.theguard.core.detect.Analysis
import com.theguard.core.detect.InputNote
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.rules.RuleDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Endereços inventados. */
class LinksTest {

    @Test
    fun `reconhece as formas habituais de um endereco`() {
        val links = listOf(
            "veja http://exemplo.pt", "veja HTTPS://EXEMPLO.PT/X", "www.exemplo.com",
            "exemplo.com", "pague em exemplo-ctt.xyz.", "(exemplo.info/pagar)", "exemplo.zz/a",
            "exemplo-pagamento.vip", "exemplo.br", "exemplo.eu/pagar",
        )

        for (text in links) assertTrue(text, Links.present(text))
    }

    @Test
    fun `frases normais e emails nao sao enderecos`() {
        val others = listOf(
            "Chego as 14.30.", "O sr. Silva ligou.", "ana@exemplo.pt", "ana.me@exemplo.org",
            "Custa 2,50 euros.", "Fim.Depois falamos",
            // Escrito sem espaço depois do ponto, ou com reticências.
            "Olá.Eu sou a tua neta", "Liga-me.De manhã", "ola...eu vou", "olha...top",
        )

        assertEquals(emptyList<String>(), others.filter(Links::present))
    }

    @Test
    fun `a analise avisa que ha um link mesmo sem alerta`() {
        val result = MessageAnalyzer(RuleDetector()).analyze("As fotos estão em exemplo.com")

        assertTrue(result is Analysis.NoAlert)
        assertEquals(setOf(InputNote.HAS_LINK), (result as Analysis.NoAlert).notes)
    }
}
