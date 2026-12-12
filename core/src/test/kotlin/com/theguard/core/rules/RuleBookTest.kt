package com.theguard.core.rules

import com.theguard.core.text.TextPreparer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testes de cada regra do [RuleBook]. Toda a regra precisa de exemplos aqui: um teste falha
 * se houver uma regra sem eles.
 *
 * Os exemplos são frases curtas inventadas, nunca mensagens do conjunto de teste.
 */
class RuleBookTest {

    /**
     * @property fires frase que deve ativar a regra.
     * @property doesNotFire frase parecida que não a deve ativar (mostra o limite da regra).
     */
    private data class Example(val fires: String, val doesNotFire: String)

    private val examples: Map<String, Example> = mapOf(
        "has-link" to Example(
            fires = "A sua encomenda está retida: https://entregas.example/pagar",
            doesNotFire = "A encomenda chegou.Obrigado pela preferência",
        ),
        "new-number" to Example(
            fires = "Avó, tenho um número novo, aponte aí.",
            doesNotFire = "O seu novo número de cliente é o 4521.",
        ),
        "prize-or-refund" to Example(
            fires = "Boas notícias: ganhou uma televisão no nosso passatempo.",
            doesNotFire = "Parabéns pelo teu aniversário, um grande beijinho.",
        ),
        "mbway-receive" to Example(
            fires = "Para aceitar e receber o valor, carregue no botão.",
            doesNotFire = "Aceita o convite para o jantar de sábado?",
        ),
        "asks-for-code" to Example(
            fires = "Pode reenviar-me o código que lhe chegou?",
            doesNotFire = "O seu código é 123456. Não o partilhe.",
        ),
        "mentions-code" to Example(
            fires = "Escreva aqui o código recebido.",
            doesNotFire = "O código postal mudou.",
        ),
        "remote-access" to Example(
            fires = "Instale o AnyDesk para o técnico ajudar.",
            doesNotFire = "O técnico passa aí amanhã à tarde.",
        ),
        "blackmail" to Example(
            fires = "Tenho fotos privadas suas, responda.",
            doesNotFire = "Envio as fotos do passeio logo à noite.",
        ),
        "phone-excuse" to Example(
            fires = "O meu telemóvel avariou, escrevo do da vizinha.",
            doesNotFire = "Leva o telemóvel carregado.",
        ),
        "easy-money" to Example(
            fires = "Ganhos garantidos todas as semanas, inscreva-se.",
            doesNotFire = "Ganhámos o jogo ontem!",
        ),
        "upfront-fee" to Example(
            fires = "Tem de deixar uma caução antes de ver a casa.",
            doesNotFire = "A taxa de juro mantém-se este mês.",
        ),
        "threat" to Example(
            fires = "A sua conta vai ficar bloqueada.",
            doesNotFire = "Pode desbloquear o ecrã com o dedo.",
        ),
        "asks-for-data" to Example(
            fires = "Confirme os seus dados para continuar.",
            doesNotFire = "Os seus exames já estão disponíveis.",
        ),
        "by-mistake" to Example(
            fires = "Mandei por engano uma coisa para si.",
            doesNotFire = "Enganaste-me bem com essa surpresa!",
        ),
        "urgency" to Example(
            fires = "É urgente, responda.",
            doesNotFire = "Quando tiveres tempo, liga.",
        ),
        "money" to Example(
            fires = "São 20 euros.",
            doesNotFire = "Chego às 20 horas.",
        ),
    )

    private fun fires(rule: Rule, raw: String) = rule.matcher.matches(TextPreparer.prepare(raw))

    @Test
    fun `toda a regra tem exemplos`() {
        val withoutExamples = RuleBook.rules.map { it.id }.filterNot { it in examples }

        assertEquals("regras sem exemplos neste ficheiro", emptyList<String>(), withoutExamples)
    }

    @Test
    fun `nao ha exemplos de regras que ja nao existem`() {
        val ids = RuleBook.rules.map { it.id }.toSet()

        assertEquals(emptySet<String>(), examples.keys - ids)
    }

    @Test
    fun `cada regra dispara no seu exemplo`() {
        for (rule in RuleBook.rules) {
            val example = examples.getValue(rule.id)
            assertTrue("${rule.id} devia disparar", fires(rule, example.fires))
        }
    }

    @Test
    fun `cada regra nao dispara no exemplo parecido`() {
        for (rule in RuleBook.rules) {
            val example = examples.getValue(rule.id)
            assertFalse("${rule.id} não devia disparar", fires(rule, example.doesNotFire))
        }
    }

    private fun fires(id: String, raw: String) =
        fires(RuleBook.rules.single { it.id == id }, raw)

    @Test
    fun `numero abreviado conta como numero`() {
        assertTrue(fires("new-number", "Olá mãe, este é o meu novo nº. Preciso de ajuda."))
        assertTrue(fires("new-number", "Pai, mudei de n.º, guarda."))
        assertTrue(fires("new-number", "Este é o meu nr novo"))
        assertFalse(fires("new-number", "O seu novo nº de cliente está na fatura."))
    }

    @Test
    fun `pedir o codigo de outras formas tambem conta`() {
        assertTrue(fires("asks-for-code", "Enviei-te um código por engano. Podes reenviar-mo?"))
        assertTrue(fires("asks-for-code", "Avó, podes dizer-me o código que te mandaram?"))
        assertFalse(fires("asks-for-code", "A fotografia está bonita, envia-mo depois."))
    }

    @Test
    fun `avisos do dia a dia nao sao ameaca nem dinheiro facil`() {
        assertFalse(fires("easy-money", "Hoje estou a trabalhar a partir de casa, liga-me."))
        assertFalse(fires("threat", "Aviso: suspensão do abastecimento de água das 9h às 13h."))
        assertTrue(fires("easy-money", "Trabalhe a partir de casa e ganhe muito."))
        assertTrue(fires("easy-money", "Pode fazer a partir de casa, com pagamento por tarefa."))
        assertTrue(fires("threat", "Evite a suspensão da sua conta."))
    }

    @Test
    fun `ligacao sem http tambem conta`() {
        val hasLink = RuleBook.rules.single { it.id == "has-link" }

        assertTrue(fires(hasLink, "Veja em exemplo.pt/pagina"))
        // Sem "http" e sem barra: é o que o aviso "Tem um link" do ecrã já mostrava.
        assertTrue(fires(hasLink, "Veja em ctt-entregas.com"))
        assertFalse(fires(hasLink, "Chego às 20.30/21.00"))
        assertFalse(fires(hasLink, "Escreva para apoio@banco.pt"))
    }

    @Test
    fun `expressoes de conta so contam com MB WAY`() {
        val mbway = RuleBook.rules.single { it.id == "mbway-receive" }

        assertTrue(fires(mbway, "Tenho MB WAY de conta comercial"))
        assertFalse(fires(mbway, "Abra a sua conta comercial"))
    }

    @Test
    fun `identificadores sao unicos e em ingles com hifens`() {
        val ids = RuleBook.rules.map { it.id }

        assertEquals("identificador repetido", ids.size, ids.toSet().size)
        ids.forEach { assertTrue("formato: palavras-com-hifens ($it)", idFormat.matches(it)) }
    }

    @Test
    fun `motivos preenchidos e nunca dizem seguro`() {
        for (rule in RuleBook.rules) {
            assertTrue("${rule.id} sem motivo", rule.reason.isNotBlank())
            // Palavras inteiras: "Segurança Social" pode aparecer num motivo.
            val words = TextPreparer.prepare(rule.reason).words
            assertTrue(
                "${rule.id}: o motivo não pode dizer \"seguro\"",
                words.none { it in forbiddenWords },
            )
        }
    }

    private companion object {
        val idFormat = Regex("[a-z]+(-[a-z]+)*")
        val forbiddenWords = setOf("seguro", "segura", "seguros", "seguras")
    }
}
