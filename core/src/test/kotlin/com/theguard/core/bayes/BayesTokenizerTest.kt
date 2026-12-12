package com.theguard.core.bayes

import com.theguard.core.bayes.BayesTokenizer.LINK
import com.theguard.core.bayes.BayesTokenizer.NUMBER
import com.theguard.core.rules.RuleBook
import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Test

class BayesTokenizerTest {
    private fun tokens(raw: String) = BayesTokenizer.tokens(TextPreparer.prepare(raw))

    @Test
    fun `palavras limpas como nas regras`() {
        assertEquals(listOf("pague", "ja", "obrigado"), tokens("Pague JÁ! Obrigado."))
    }

    @Test
    fun `uma ligacao inteira vira uma marca e o endereco nao entra`() {
        assertEquals(listOf("veja", LINK, "hoje"), tokens("Veja https://banco.example/pagar hoje"))
    }

    @Test
    fun `ligacao sem http tambem vira marca`() {
        assertEquals(listOf("pague", "em", LINK), tokens("Pague em entregas.example/taxa"))
    }

    @Test
    fun `endereco sem http nem barra tambem vira marca`() {
        for (address in listOf("ctt-entregas.com", "(banco.pt)", "banco.pt?id=1", "a.pt")) {
            assertEquals(address, listOf("veja", LINK, "hoje"), tokens("veja $address hoje"))
        }
    }

    @Test
    fun `enderecos de correio ou que nao sao link nao entram no modelo`() {
        val addresses = listOf("apoio@banco.pt", "nome@sitio.example", "sitio.example")

        for (address in addresses) {
            assertEquals(address, listOf("veja", "hoje"), tokens("veja $address hoje"))
        }
    }

    @Test
    fun `ponto sem espaco entre frases nao e endereco`() {
        assertEquals(listOf("ola", "adeus"), tokens("ola.adeus"))
    }

    @Test
    fun `numeros viram uma marca e palavras com algarismos ficam`() {
        assertEquals(
            listOf("pague", NUMBER, "ref", NUMBER, "em", "24h"),
            tokens("Pague 150€ ref 123 em 24h"),
        )
    }

    @Test
    fun `mensagem sem palavras nao da nada`() {
        assertEquals(emptyList<String>(), tokens("!!! 😀"))
    }

    @Test
    fun `ligacao quer dizer o mesmo que na regra has-link`() {
        val hasLink = RuleBook.rules.single { it.id == "has-link" }
        val samples = listOf(
            "http://a.example", "www.a.example", "a.pt/b", "a.pt", "ola. adeus", "20.30/21.00",
        )

        for (sample in samples) {
            val ruleSeesLink = hasLink.matcher.matches(TextPreparer.prepare(sample))

            assertEquals(sample, ruleSeesLink, LINK in tokens(sample))
        }
    }
}
