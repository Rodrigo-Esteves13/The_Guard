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
    fun `nome eu com hifen ou algarismo e um link, em bruto e normalizado`() {
        val links = listOf(
            "Pague em ctt-entregas.eu", "pague em ctt-entregas.eu", "CTT-ENTREGAS.EU",
            "veja exemplo24.de", "exemplo-pagar.es/x", "exemplo-app.me.",
        )

        for (text in links) assertTrue(text, Links.present(text))
    }

    @Test
    fun `frases escritas sem espaco depois do ponto continuam a nao ser links`() {
        val others = listOf(
            "Olá.Eu sou a tua neta", "ola.eu sou a tua neta", "Liga-me.De manhã",
            "liga-me.de manha", "ola...eu vou", "ana@exemplo.pt", "Fim.Depois falamos",
            "Chego as 14.30.", "Chego às 14h.De manhã", "Diz-lhe.Eu ligo", "Avisa-o.De tarde",
            "Vem.Cá", "vem.ca", "ana@ctt-entregas.eu",
        )

        assertEquals(emptyList<String>(), others.filter(Links::present))
    }

    @Test
    fun `terminacoes novas sao reconhecidas`() {
        val links = listOf("exemplo.tk", "exemplo-loja.store", "Pague em exemplo.ws hoje")

        for (text in links) assertTrue(text, Links.present(text))
    }

    @Test
    fun `a analise avisa do link mesmo depois de normalizar o texto`() {
        val result = MessageAnalyzer(RuleDetector()).analyze("Pague em ctt-entregas.eu")

        assertTrue(InputNote.HAS_LINK in result.notesOrEmpty())
    }

    @Test(timeout = 5_000)
    fun `texto feito para empatar os links acaba depressa`() {
        for (nasty in listOf("a-", "a1.", "a-b.", "liga-me.", "x.eu", "-a.de", "ab1")) {
            Links.present(nasty.repeat(10_000))
        }
    }

    private fun Analysis.notesOrEmpty(): Set<InputNote> = when (this) {
        is Analysis.Alert -> notes
        is Analysis.NoAlert -> notes
        else -> emptySet()
    }

    @Test
    fun `a analise avisa que ha um link mesmo sem alerta`() {
        val result = MessageAnalyzer(RuleDetector()).analyze("As fotos estão em exemplo.com")

        assertTrue(result is Analysis.NoAlert)
        assertEquals(setOf(InputNote.HAS_LINK), (result as Analysis.NoAlert).notes)
    }
}
