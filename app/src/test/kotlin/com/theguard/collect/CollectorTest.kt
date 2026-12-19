package com.theguard.collect

import com.theguard.core.detect.Analysis
import com.theguard.core.detect.MessageAnalyzer
import com.theguard.core.detect.Signal
import com.theguard.core.rules.RuleDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

private val DELAY = TimeUnit.HOURS.toMillis(24)

/** Guarda em memória, no lugar das preferências do telemóvel. */
private class FakeStore : CollectionStore {
    var consent: Consent? = null
    var saved: List<SentSample> = emptyList()
    var used = false

    override fun consent(): Consent? = consent
    override fun saveConsent(consent: Consent) {
        this.consent = consent
    }
    override fun samples(): List<SentSample> = saved
    override fun saveSamples(samples: List<SentSample>) {
        saved = samples
    }
    override fun usedDatabase(): Boolean = used
    override fun markDatabaseUsed() {
        used = true
    }
    var answeredAt: Long? = null
    override fun answeredAtMillis(): Long? = answeredAt
    override fun saveAnsweredAtMillis(millis: Long) {
        answeredAt = millis
    }
    var checked = false
    override fun checkedMessage(): Boolean = checked
    override fun markMessageChecked() {
        checked = true
    }
}

/** Regista o que seria enviado. */
private class FakeSink(override val available: Boolean = true) : SampleSink {
    val sent = mutableListOf<Sample>()
    val answers = mutableListOf<Pair<String, Feedback>>()
    val deleted = mutableListOf<String>()
    var resumed = 0
    private val rejections = mutableMapOf<String, (String) -> Unit>()

    override fun send(sample: Sample, onRejected: (String) -> Unit): String {
        sent += sample
        val id = "doc${sent.size}"
        rejections[id] = onRejected
        return id
    }

    /** Como se o servidor recusasse a mensagem com este nome. */
    fun reject(id: String) = rejections.getValue(id)(id)
    override fun answer(id: String, feedback: Feedback) {
        answers += id to feedback
    }
    override fun delete(id: String) {
        deleted += id
    }
    override fun resume() {
        resumed++
    }
}

/** Mensagens inventadas. */
class CollectorTest {
    private val analyzer = MessageAnalyzer(RuleDetector())
    private val store = FakeStore()
    private val sink = FakeSink()
    private var now = 1_000_000L

    private fun collector(sink: SampleSink = this.sink) = Collector(store, sink, DELAY) { now }

    private fun Collector.check(message: String) = onAnalyzed(message, analyzer.analyze(message))

    @Test
    fun `sem resposta ou com nao, nada sai do telemovel`() {
        val collector = collector()
        collector.check("Mudei de número, liga para o 912 000 000")
        collector.choose(Consent.NO)
        collector.check("Outra mensagem qualquer")

        assertTrue(sink.sent.isEmpty())
        assertTrue(store.saved.isEmpty())
    }

    @Test
    fun `com sim, envia a mensagem sem os numeros e com o resultado`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Olá mãe, mudei de número: 912 000 000. Veja exemplo.com")

        val sample = sink.sent.single()
        assertEquals("Olá mãe, mudei de número: [numero]. Veja [link]", sample.text)
        assertTrue(sample.alert)
        assertTrue(sample.hasLink)
        assertTrue("new-number" in sample.rules)
        assertTrue(store.used)
    }

    @Test
    fun `sinais que nao sao regras nao sao enviados`() {
        val collector = collector()
        collector.choose(Consent.YES)

        // Como seria com outro detetor, em que o sinal traz uma palavra da mensagem.
        val result = Analysis.Alert(listOf(Signal("bayes:ana", ""), Signal("money", "")), emptySet())
        collector.onAnalyzed("A Ana pede dinheiro", result)

        assertEquals(listOf("money"), sink.sent.single().rules)
    }

    @Test
    fun `a mesma mensagem nao vai duas vezes e a vazia nao vai`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Bom dia")
        collector.check("   ")
        collector.check("😀")

        assertEquals(1, sink.sent.size)
    }

    @Test
    fun `sem base de dados nao envia nem pergunta`() {
        val none = FakeSink(available = false)
        store.consent = Consent.YES
        val collector = collector(none)

        collector.check("Bom dia")
        now += DELAY
        collector.lookForQuestion()

        assertTrue(none.sent.isEmpty())
        assertNull(collector.question)
    }

    @Test
    fun `so pergunta passado o tempo, e guarda a resposta`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")

        collector.lookForQuestion()
        assertNull(collector.question)

        now += DELAY
        collector.lookForQuestion()
        assertEquals("Bom dia", collector.question?.snippet)

        collector.answer(Feedback.NOT_SCAM)
        assertEquals(listOf("doc1" to Feedback.NOT_SCAM), sink.answers)
        assertTrue(collector.thanked)
        assertNull(collector.question)
        assertNull(store.saved.single().snippet)
    }

    @Test
    fun `responder ja sem autorizacao nao envia nada`() {
        val collector = collector()
        collector.check("Bom dia")
        collector.answerNow(Feedback.NOT_SCAM)

        assertTrue(sink.answers.isEmpty())

        collector.choose(Consent.NO)
        collector.check("Boa tarde")
        collector.answerNow(Feedback.NOT_SCAM)

        assertTrue(sink.answers.isEmpty())
    }

    @Test
    fun `responder ja envia nao e burla para a mensagem atual e nao volta a perguntar por ela`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Boa tarde")

        collector.answerNow(Feedback.NOT_SCAM)

        assertEquals(listOf("doc2" to Feedback.NOT_SCAM), sink.answers)
        assertNull(store.saved.first { it.id == "doc2" }.snippet)
        assertNotNull(store.saved.first { it.id == "doc1" }.snippet)

        now += DELAY
        collector.lookForQuestion()
        assertEquals("doc1", collector.question?.id)
    }

    @Test
    fun `responder ja sobre a mesma mensagem outra vez usa a que ja foi enviada`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Boa tarde")
        collector.check("Bom dia")

        collector.answerNow(Feedback.NOT_SCAM)

        assertEquals(listOf("doc1" to Feedback.NOT_SCAM), sink.answers)
    }

    @Test
    fun `responder ja sem mensagem enviada nao faz nada`() {
        val collector = collector()
        collector.choose(Consent.YES)

        // Nunca houve análise.
        collector.answerNow(Feedback.NOT_SCAM)
        assertTrue(sink.answers.isEmpty())

        // A análise atual é vazia: a anterior já não conta.
        collector.check("Bom dia")
        collector.check("😀")
        collector.answerNow(Feedback.NOT_SCAM)
        assertTrue(sink.answers.isEmpty())

        // Sem base de dados também não.
        val none = FakeSink(available = false)
        val offline = collector(none)
        offline.check("Boa tarde")
        offline.answerNow(Feedback.NOT_SCAM)
        assertTrue(none.answers.isEmpty())
    }

    @Test
    fun `depois de uma resposta nao faz logo outra pergunta`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Boa tarde")
        now += DELAY
        collector.lookForQuestion()
        collector.answer(Feedback.UNSURE)

        collector.lookForQuestion()
        assertNull(collector.question)

        now += DELAY
        collector.lookForQuestion()
        assertEquals("Bom dia", collector.question?.snippet)
    }

    @Test
    fun `fechar e abrir a app nao traz logo outra pergunta`() {
        val first = collector()
        first.choose(Consent.YES)
        first.check("Bom dia")
        first.check("Boa tarde")
        now += DELAY
        first.lookForQuestion()
        first.answer(Feedback.UNSURE)

        val reopened = collector()
        reopened.lookForQuestion()
        assertNull(reopened.question)

        now += DELAY
        reopened.lookForQuestion()
        assertEquals("Bom dia", reopened.question?.snippet)
    }

    @Test
    fun `passado o prazo nao pergunta e apaga o excerto`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        now += QUESTION_EXPIRY + 1
        collector.lookForQuestion()

        assertNull(collector.question)
        assertNull(store.saved.single().snippet)
    }

    @Test
    fun `mudar para nao apaga o que foi enviado`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Boa tarde")
        now += DELAY
        collector.lookForQuestion()
        assertNotNull(collector.question)

        collector.choose(Consent.NO)

        assertEquals(listOf("doc1", "doc2"), sink.deleted)
        assertTrue(store.saved.isEmpty())
        assertNull(collector.question)
    }

    @Test
    fun `so retoma envios se alguma vez usou a base de dados`() {
        collector().resume()
        assertEquals(0, sink.resumed)

        store.used = true
        collector().resume()
        assertEquals(1, sink.resumed)
    }

    @Test
    fun `so pergunta se pode guardar depois da primeira verificacao util`() {
        val collector = collector()
        assertFalse(collector.asksConsent)

        // Vazia ou só emoji não conta: a pessoa ainda não viu uma resposta.
        collector.check("")
        collector.check("😀")
        assertFalse(collector.asksConsent)

        collector.check("Bom dia")
        assertTrue(collector.asksConsent)
        // Até responder, nada sai do telemóvel.
        assertTrue(sink.sent.isEmpty())
        assertTrue(store.saved.isEmpty())

        // Fechar e abrir a app: a pergunta continua por fazer.
        assertTrue(collector().asksConsent)

        collector.choose(Consent.NO)
        assertFalse(collector.asksConsent)
    }

    @Test
    fun `sem base de dados nunca pergunta`() {
        val collector = collector(FakeSink(available = false))
        collector.check("Bom dia")

        assertFalse(collector.asksConsent)
    }

    @Test
    fun `mensagem recusada pela base de dados sai da lista e da pergunta`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia")
        collector.check("Boa tarde")
        now += DELAY
        collector.lookForQuestion()
        assertEquals("doc2", collector.question?.id)

        sink.reject("doc2")

        assertNull(collector.question)
        assertEquals(listOf("doc1"), store.saved.map { it.id })
    }

    @Test
    fun `o que fica guardado no telemovel le-se de volta`() {
        val samples = listOf(
            SentSample("a", -5, 10L, "Bom dia"),
            SentSample("b", 7, 20L, null),
        )

        assertEquals(samples, decodeSamples(encodeSamples(samples)))
        assertEquals(emptyList<SentSample>(), decodeSamples(""))
        assertEquals(samples, decodeSamples("lixo\n" + encodeSamples(samples) + "\nx\ty\tz\tw"))
    }

    @Test
    fun `o excerto fica numa linha so`() {
        val collector = collector()
        collector.choose(Consent.YES)
        collector.check("Bom dia\n\ttudo bem? " + "muito ".repeat(40))

        val snippet = store.saved.single().snippet!!
        assertTrue(snippet.startsWith("Bom dia tudo bem?"))
        assertTrue(snippet.length <= SNIPPET_CHARS)
        assertTrue('\n' !in snippet && '\t' !in snippet)
    }
}
