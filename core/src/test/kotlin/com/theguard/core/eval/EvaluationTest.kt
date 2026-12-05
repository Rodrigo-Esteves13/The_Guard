package com.theguard.core.eval

import com.theguard.core.detect.Detection
import com.theguard.core.detect.Detector
import com.theguard.core.model.Label
import com.theguard.core.model.Message
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val TOLERANCE = 1e-9

class EvaluationTest {
    private fun scam(id: String, text: String, hard: Boolean = false) =
        Message(id, Label.SCAM, hard, text)

    private fun legitimate(id: String, text: String, hard: Boolean = false) =
        Message(id, Label.LEGITIMATE, hard, text)

    /** Detetor falso: alerta quando a mensagem tem a palavra "alerta". */
    private val fake = Detector { text -> Detection("alerta" in text.words, emptyList()) }

    @Test
    fun `medidas calculadas a mao`() {
        // 8 burlas detetadas, 2 escapam, 1 falso alarme, 9 certas.
        val matrix = ConfusionMatrix(8, 2, 1, 9)

        assertEquals(10, matrix.scams)
        assertEquals(10, matrix.legitimate)
        assertEquals(0.8, matrix.detectionRate!!, TOLERANCE)
        assertEquals(0.1, matrix.falseAlarmRate!!, TOLERANCE)
        assertEquals(8.0 / 9, matrix.precision!!, TOLERANCE)
        assertEquals(0.85, matrix.accuracy!!, TOLERANCE)
        // 2 * 8 / (2 * 8 + 1 + 2).
        assertEquals(16.0 / 19, matrix.f1!!, TOLERANCE)
    }

    @Test
    fun `zero de zero nao e uma percentagem`() {
        val empty = ConfusionMatrix(0, 0, 0, 0)

        assertNull(empty.detectionRate)
        assertNull(empty.falseAlarmRate)
        assertNull(empty.precision)
        assertNull(empty.accuracy)
        assertNull(empty.f1)
    }

    @Test
    fun `sem nenhuma burla detetada o F1 e zero`() {
        assertEquals(0.0, ConfusionMatrix(0, 5, 0, 5).f1!!, TOLERANCE)
    }

    @Test
    fun `as respostas vao para a casa certa da matriz`() {
        val predictions = evaluate(
            listOf(
                scam("A0-1", "alerta"),
                scam("A0-2", "nada"),
                scam("A0-3", "nada"),
                legitimate("A0-4", "alerta"),
                legitimate("A0-5", "nada"),
            ),
            fake,
        )

        assertEquals(ConfusionMatrix(1, 2, 1, 1), predictions.confusionMatrix())
    }

    @Test
    fun `mensagem sem palavras conta como sem alerta`() {
        val prediction = predict(scam("A0-1", "😀"), fake)

        assertFalse(prediction.alert)
        assertFalse(prediction.correct)
    }

    @Test
    fun `validacao cruzada nunca treina com o grupo testado`() {
        val messages = listOf(
            scam("A0-1", "zebra"),
            scam("A0-2", "pague"),
            legitimate("A0-3", "ola"),
            legitimate("A0-4", "adeus"),
        )

        val predictions = crossValidate(messages)

        // Cada palavra só existe numa mensagem: se o modelo a conhecesse, tinha-a visto.
        assertTrue(predictions.all { it.unknownWords })
        assertTrue(predictions.none { it.alert })
    }

    @Test
    fun `validacao cruzada aprende com os outros grupos`() {
        val messages = listOf(
            scam("A0-1", "pague ja"),
            scam("A0-2", "pague agora"),
            legitimate("A0-3", "ate logo"),
            legitimate("A0-4", "ate amanha"),
        )

        val matrix = crossValidate(messages).confusionMatrix()

        assertEquals(ConfusionMatrix(2, 0, 0, 2), matrix)
    }

    @Test
    fun `validacao cruzada devolve uma resposta por mensagem pela mesma ordem`() {
        val messages = (1..30).map { number ->
            if (number % 2 == 0) {
                scam("A0-$number", "pague caso$number")
            } else {
                legitimate("A0-$number", "ola caso$number")
            }
        }

        val predictions = crossValidate(messages, folds = 5)

        assertEquals(messages, predictions.map { it.message })
    }

    @Test
    fun `o relatorio mostra identificadores e nunca o texto`() {
        val messages = listOf(
            scam("A0-1", "segredoum", hard = true),
            legitimate("A0-2", "alerta segredodois"),
        )
        val first = ApproachResult("A", evaluate(messages, fake))
        val second = ApproachResult(
            "B",
            evaluate(messages, Detector { Detection(true, emptyList()) }),
        )

        val text = ReportText.build(listOf(first, second))

        assertTrue(text, "A0-1*" in text)
        assertTrue(text, "Só B acerta (1): A0-1*" in text)
        assertTrue(text, "Erram as duas (1): A0-2" in text)
        assertFalse(text, "segredo" in text)
    }

    @Test
    fun `o relatorio escreve n a quando nao ha casos`() {
        val onlyScams = ApproachResult("A", evaluate(listOf(scam("A0-1", "alerta")), fake))

        val text = ReportText.build(listOf(onlyScams))

        assertTrue(text, "falsos alarmes 0 de 0 (n/a)" in text)
    }

    @Test
    fun `o tempo e medido para cada detetor`() {
        val times = medianMicros(listOf(scam("A0-1", "alerta")), listOf(fake, fake))

        assertEquals(2, times.size)
        assertTrue(times.all { it >= 0 })
    }
}
