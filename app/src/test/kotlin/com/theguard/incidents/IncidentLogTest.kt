package com.theguard.incidents

import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.detect.Signal
import com.theguard.detect.appDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

internal class MemoryIncidents(var text: String? = null) : IncidentStore {
    override fun load(): String? = text

    override fun save(text: String?) {
        this.text = text
    }
}

private const val SCAM = "Ola, mudei de numero. Guarda este contacto."

/** Uma burla com tudo o que nunca pode ficar no registo: nome, números, link, email e IBAN. */
private const val PRIVATE =
    "Ola avo Alberto, sou a Matilde, mudei de numero para 912 345 678. Envia ja 250 EUR por MB WAY " +
        "para 963000111 ou IBAN PT50 0002 0123 1234 5678 9015 4, codigo 482913, em " +
        "https://pagamentos.exemplo.pt/matilde ou matilde.silva@exemplo.pt"

private fun alert(vararg ids: String) =
    Analysis.Alert(ids.map { Signal(id = it, reason = "motivo") }, emptySet())

class IncidentLogTest {
    private var now = 1_000L
    private val store = MemoryIncidents()

    private fun log() = IncidentLog(store) { now }

    @Test
    fun `so um alerta fica registado, com a hora e ate tres regras`() {
        val log = log()

        log.onAnalyzed("ola", Analysis.NoAlert(emptyList(), emptySet()))
        log.onAnalyzed(SCAM, alert("new-number", "bayes-word:matilde", "urgency", "money", "threat"))

        val incident = log.incidents.single()
        assertEquals(1_000L, incident.atMillis)
        assertEquals(listOf("new-number", "urgency", "money"), incident.ruleIds)
        assertTrue(incident.pending)
        assertNull(incident.resolvedAtMillis)
    }

    @Test
    fun `nada da mensagem fica no registo`() {
        val log = log()

        log.onAnalyzed(PRIVATE, MessageAnalyzer(appDetector()).analyze(PRIVATE))
        log.resolve(1, Resolution.SCAM)

        val saved = checkNotNull(store.text)
        assertEquals(1, log.incidents.size)
        val words = PRIVATE.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length >= 3 }
        // Os identificadores das regras e o nome da resposta são da app, e as duas horas são do
        // relógio do teste: tiram-se antes de procurar.
        val rest = (log.incidents.single().ruleIds + Resolution.SCAM.name + "1000")
            .fold(saved) { text, own -> text.replace(own, "") }
        words.forEach { assertFalse("ficou «$it» em $saved", rest.contains(it, ignoreCase = true)) }
        // Sobram só separadores e os algarismos do id e da partilha.
        assertTrue("sobrou texto: $rest", rest.none { it.isLetter() })
    }

    @Test
    fun `guarda e volta a ler depois de fechar a app`() {
        val log = log()
        log.onAnalyzed(SCAM, alert("new-number"))
        now = 2_000
        log.resolve(1, Resolution.GENUINE)
        log.markShared(setOf(1))

        val reopened = log().incidents.single()

        assertEquals(log.incidents.single(), reopened)
        assertEquals(Resolution.GENUINE, reopened.resolution)
        assertEquals(2_000L, reopened.resolvedAtMillis)
        assertTrue(reopened.summaryShared)
    }

    @Test
    fun `mudar a resposta volta a por resolver e tira a partilha, mesmo depois de fechar`() {
        val log = log()
        log.onAnalyzed(SCAM, alert("new-number"))
        log.resolve(1, Resolution.ACTED)
        log.markShared(setOf(1))

        log.reopen(1)

        val reopened = log().incidents.single()
        assertEquals(log.incidents.single(), reopened)
        assertTrue(reopened.pending)
        assertNull(reopened.resolvedAtMillis)
        assertFalse(reopened.summaryShared)
    }

    @Test
    fun `mudar a resposta de um aviso por resolver nao faz nada`() {
        val log = log()
        log.onAnalyzed(SCAM, alert("new-number"))
        log.markShared(setOf(1))

        log.reopen(1)

        assertTrue(log.incidents.single().summaryShared)
    }

    @Test
    fun `uma linha estragada e ignorada e as outras leem-se`() {
        store.text = "1;100;urgency;;;0\nlixo\n2;abc;;;;0\n3;100;;SCAM;;0\n4;100;;NADA;5;0\n" +
            "5;100;;;;7\n6;200;money,Matilde 912;ACTED;300;1"

        val incidents = log().incidents

        assertEquals(listOf(1L, 6L), incidents.map { it.id })
        assertEquals(listOf("money"), incidents[1].ruleIds)
    }

    @Test
    fun `no maximo cinquenta, saem os mais antigos`() {
        val log = log()

        repeat(INCIDENT_LIMIT + 3) { log.onAnalyzed("$SCAM $it", alert("new-number")) }

        assertEquals(INCIDENT_LIMIT, log.incidents.size)
        assertEquals(53L, log.incidents.first().id)
        assertEquals(4L, log().incidents.last().id)
    }

    @Test
    fun `analisar outra vez a mesma mensagem nao regista dois avisos`() {
        val log = log()

        log.onAnalyzed(SCAM, alert("new-number"))
        log.onAnalyzed("$SCAM ", alert("new-number"))

        assertEquals(1, log.incidents.size)
    }

    @Test
    fun `apagar nao deixa nada e a mesma mensagem volta a contar`() {
        val log = log()
        log.onAnalyzed(SCAM, alert("new-number"))

        log.clear()

        assertNull(store.text)
        assertTrue(log().incidents.isEmpty())
        log.onAnalyzed(SCAM, alert("new-number"))
        assertEquals(1, log.incidents.size)
    }

    @Test
    fun `o resumo e numerado e diz o total e quantos faltam`() {
        val words = SummaryWords("total %1\$d por %2\$d", "%1\$d. %2\$s %3\$s", "fim %1\$d", "P", "B", "V", "A")
        val incidents = listOf(
            Incident(3, 30, emptyList()),
            Incident(2, 20, emptyList(), Resolution.SCAM, 25),
            Incident(1, 10, emptyList(), Resolution.ACTED, 15),
        )

        assertEquals(
            "total 3 por 1\n\n1. d30 P\n2. d20 B\n3. d10 A\n\nfim 3",
            incidentSummary(incidents, words) { "d$it" },
        )
    }
}
