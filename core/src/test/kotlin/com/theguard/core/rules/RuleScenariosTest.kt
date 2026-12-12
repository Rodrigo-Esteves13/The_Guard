package com.theguard.core.rules

import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Casos a documentar, com o livro de regras verdadeiro: normal, falha e limite.
 * Os casos de mensagem vazia, só emoji, longa e noutra língua estão em `MessageAnalyzerTest`.
 *
 * As frases são inventadas para estes testes; não vêm dos conjuntos de dados.
 */
class RuleScenariosTest {
    private val analyzer = MessageAnalyzer(RuleDetector())

    private inline fun <reified T : Analysis> analyze(raw: String): T {
        val result = analyzer.analyze(raw)
        check(result is T) { "esperado ${T::class.simpleName}, veio $result" }
        return result
    }

    @Test
    fun `normal - burla tipica da alerta com os motivos`() {
        val result = analyze<Analysis.Alert>(
            "Banco: a sua conta vai ficar bloqueada hoje. Confirme os seus dados em " +
                "https://banco.example",
        )

        assertEquals(
            listOf("threat", "asks-for-data", "has-link", "urgency"),
            result.signals.map { it.id },
        )
    }

    @Test
    fun `falha - burla calma sem sinais conhecidos escapa`() {
        // Seria uma burla ao telefone: a pessoa liga de volta e é enganada na chamada.
        val result = analyze<Analysis.NoAlert>(
            "Boa tarde, fala do apoio ao cliente. Quando puder, ligue-nos de volta para " +
                "tratarmos de um assunto seu.",
        )

        assertEquals(emptyList<String>(), result.weakSignals.map { it.id })
    }

    @Test
    fun `falha - pedido MB WAY dito de outra forma escapa`() {
        // A regra "mbway-receive" procura "carregar em aceitar", e não "aceitar o pedido".
        val result = analyze<Analysis.NoAlert>(
            "Já enviei o dinheiro por MB WAY, só tem de aceitar o pedido na aplicação para " +
                "receber.",
        )

        assertEquals(listOf("money"), result.weakSignals.map { it.id })
    }

    @Test
    fun `limite - avisos sobre codigos nao sao um pedido`() {
        val notices = listOf(
            "Introduza o código recebido por SMS para entrar.",
            "Se recebeu um código que não pediu, não o partilhe.",
            "Reenvia-me a foto do jantar.",
        )

        for (notice in notices) {
            val result = analyze<Analysis.NoAlert>(notice)

            assertEquals(notice, false, result.weakSignals.any { it.id == "asks-for-code" })
        }
    }

    @Test
    fun `limite - palavras de ameaca em contexto comum nao dao alerta`() {
        analyze<Analysis.NoAlert>("A farmácia está encerrada hoje.")
        analyze<Analysis.NoAlert>("A estrada está bloqueada agora.")
    }

    @Test
    fun `limite - um sinal fraco sozinho nao da alerta mas fica registado`() {
        val result = analyze<Analysis.NoAlert>("Vê as fotografias em https://album.example")

        assertEquals(listOf("has-link"), result.weakSignals.map { it.id })
    }

    @Test
    fun `limite - aviso verdadeiro e urgente com ligacao da falso alarme`() {
        // Limitação conhecida: três sinais fracos chegam ao limiar.
        val result = analyze<Analysis.Alert>(
            "A mensalidade do ginásio termina hoje. Pague em https://ginasio.example",
        )

        assertEquals(listOf("has-link", "urgency", "money"), result.signals.map { it.id })
    }
}
