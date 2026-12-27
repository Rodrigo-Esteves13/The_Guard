package com.theguard.ui

import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.family.FamilyCheck
import com.theguard.guide.ScamStep
import com.theguard.guide.Situation
import com.theguard.readStrings
import com.theguard.ui.analysis.Line
import com.theguard.ui.family.familySpeech
import com.theguard.ui.family.familyTextOf
import com.theguard.ui.guide.answerOf
import com.theguard.ui.guide.guideSpeech
import com.theguard.ui.guide.paragraphsOf
import com.theguard.ui.guide.remoteAppsLine
import com.theguard.ui.guide.textOf
import com.theguard.ui.guide.triageSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Quantos carateres cabem por cima das duas respostas, e em cada resposta.
private const val MAX_ABOVE_ANSWERS = 60
private const val MAX_ANSWER = 20

/** A leitura em voz alta dos dois guias. */
class SpokenGuidesTest {
    // O número de cada texto e o nome que tem no ficheiro de textos.
    private val names: Map<Int, String> =
        R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private val total = ScamStep.entries.size

    /** O texto de uma linha, com os espaços preenchidos como no telemóvel. */
    private fun filled(line: Line, path: String): String {
        val resource = line as Line.Resource
        val text = readStrings(path).getValue(names.getValue(resource.id)).texts.getValue("")
        return if (resource.args.isEmpty()) text else text.format(*resource.args.toTypedArray())
    }

    private fun progress(number: Int, of: Int = total) =
        Line.Resource(R.string.guide_progress, listOf(number, of))

    private val deviceStep = listOf(
        progress(4),
        Line.Resource(R.string.guide_device_title),
        Line.Resource(R.string.guide_device_body),
    )

    @Test
    fun `um passo le o numero, o titulo e a explicacao`() {
        assertEquals(
            listOf(
                progress(1),
                Line.Resource(R.string.guide_stop_title),
                Line.Resource(R.string.guide_stop_body),
            ),
            guideSpeech(ScamStep.STOP, 1, total),
        )
    }

    @Test
    fun `o numero lido e o da situacao escolhida`() {
        assertEquals(progress(2, of = 5), guideSpeech(ScamStep.ASK_FOR_HELP, 2, 5).first())
    }

    @Test
    fun `cada passo le textos diferentes`() {
        val titlesAndBodies = ScamStep.entries.flatMap { guideSpeech(it, 1, total).drop(1) }

        // Mais seis: a frase do botão "Ligar ao banco", a de quem não quer falar com a família e os
        // dois botões do passo da queixa, cada um com a sua frase.
        assertEquals(2 * total + 6, titlesAndBodies.distinct().size)
    }

    @Test
    fun `no passo do banco le tambem a frase do botao de ligar`() {
        assertEquals(
            listOf(
                progress(2),
                Line.Resource(R.string.guide_bank_title),
                Line.Resource(R.string.guide_bank_body),
                Line.Resource(R.string.guide_call_bank_hint),
            ),
            guideSpeech(ScamStep.CALL_BANK, 2, total),
        )
    }

    @Test
    fun `no passo da queixa le os dois contactos`() {
        assertEquals(
            listOf(
                progress(7),
                Line.Resource(R.string.guide_report_title),
                Line.Resource(R.string.guide_report_body),
                Line.Resource(R.string.guide_call_helpline),
                Line.Resource(R.string.guide_helpline_hint),
                Line.Resource(R.string.guide_report_online),
                Line.Resource(R.string.guide_report_online_hint),
            ),
            guideSpeech(ScamStep.REPORT, 7, total),
        )
    }

    @Test
    fun `o guia manda carregar no botao, nao passar ao passo seguinte`() {
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            for (step in ScamStep.entries) {
                val body = filled(Line.Resource(textOf(step).body), path)
                assertTrue("$path, $step", "passe ao passo seguinte" !in body)
                assertTrue("$path, $step", "go to the next step" !in body)
            }
        }
    }

    @Test
    fun `os paragrafos separam-se pela linha em branco`() {
        assertEquals(listOf("Um.", "Dois.", "Tres."), paragraphsOf("Um.\n\nDois.\n\n Tres. "))
        assertEquals(listOf("Só um."), paragraphsOf("Só um."))
        assertEquals(emptyList<String>(), paragraphsOf(""))
    }

    @Test
    fun `no passo do aparelho le tambem o aviso das aplicacoes encontradas`() {
        val apps = listOf("AnyDesk", "RustDesk")

        assertEquals(
            deviceStep + Line.Resource(R.string.guide_remote_title) + remoteAppsLine(apps),
            guideSpeech(ScamStep.CHECK_DEVICE, 4, total, apps),
        )
        assertEquals(deviceStep, guideSpeech(ScamStep.CHECK_DEVICE, 4, total))
    }

    @Test
    fun `noutro passo o aviso nao e lido`() {
        assertEquals(
            guideSpeech(ScamStep.STOP, 1, total),
            guideSpeech(ScamStep.STOP, 1, total, listOf("AnyDesk")),
        )
    }

    @Test
    fun `ao retomar le primeiro o convite a recomecar`() {
        assertEquals(
            listOf(Line.Resource(R.string.guide_resumed)) + deviceStep,
            guideSpeech(ScamStep.CHECK_DEVICE, 4, total, resumed = true),
        )
    }

    @Test
    fun `o numero do passo preenche o texto nas duas linguas`() {
        val first = guideSpeech(ScamStep.STOP, 1, total).first()

        assertEquals("Passo 1 de $total", filled(first, PORTUGUESE_STRINGS))
        assertTrue(filled(first, ENGLISH_STRINGS).contains("1"))
        assertTrue(filled(first, ENGLISH_STRINGS).contains(total.toString()))
    }

    @Test
    fun `a pergunta do guia le a introducao, o aviso, a pergunta e as quatro respostas`() {
        val expected = listOf(
            Line.Resource(R.string.guide_intro),
            Line.Resource(R.string.guide_triage_first),
            Line.Resource(R.string.guide_triage_title),
        ) + Situation.entries.map { Line.Resource(answerOf(it)) }

        assertEquals(expected, triageSpeech())
        assertEquals(4, Situation.entries.map { answerOf(it) }.distinct().size)
    }

    @Test
    fun `o ecra da familia comeca por dizer a quem ligar, e so depois o que nao fazer`() {
        assertEquals(
            listOf(
                Line.Resource(R.string.family_check_title),
                Line.Resource(R.string.family_check_call),
                Line.Resource(R.string.call_dial_hint),
                Line.Resource(R.string.family_check_until),
                Line.Resource(R.string.family_check_called),
            ),
            familySpeech(FamilyCheck.CALL_OLD_NUMBER),
        )
    }

    @Test
    fun `nenhum texto promete ligar com um toque`() {
        // A app só abre o marcador: falta sempre carregar no botão de ligar.
        val promise = Regex("(um|só) (só )?toque|(one|single) tap")
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            readStrings(path).forEach { (name, entry) ->
                entry.texts.values.forEach { assertFalse("$path, $name: $it", promise.containsMatchIn(it)) }
            }
        }
    }

    @Test
    fun `cada pergunta da familia le a pergunta e as duas respostas`() {
        assertEquals(
            listOf(
                Line.Resource(R.string.family_check_question_answered),
                Line.Resource(R.string.family_check_yes_answered),
                Line.Resource(R.string.family_check_no_answered),
            ),
            familySpeech(FamilyCheck.DID_ANSWER),
        )
        assertEquals(
            listOf(
                Line.Resource(R.string.family_check_question_request),
                Line.Resource(R.string.family_check_voice),
                Line.Resource(R.string.family_check_yes_request),
                Line.Resource(R.string.family_check_no_request),
            ),
            familySpeech(FamilyCheck.WAS_THEM),
        )
    }

    @Test
    fun `nas perguntas de duas respostas o texto por cima delas e curto`() {
        val questions = FamilyCheck.entries.filter { familyTextOf(it).isQuestion }
        assertEquals(listOf(FamilyCheck.DID_ANSWER, FamilyCheck.WAS_THEM), questions)

        // Com mais texto, a 320 dp e letra no dobro, as respostas saem do ecrã.
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            for (check in questions) {
                val text = familyTextOf(check)
                val above = listOf(text.title) + text.body
                val length = above.sumOf { filled(Line.Resource(it), path).length }
                assertTrue("$path, $check: $length", length <= MAX_ABOVE_ANSWERS)
                for (answer in listOfNotNull(text.yes, text.no)) {
                    val label = filled(Line.Resource(answer), path)
                    assertTrue("$path, $check: $label", label.length <= MAX_ANSWER)
                }
            }
        }
    }

    @Test
    fun `os resultados da familia tem titulo e texto e nenhuma resposta`() {
        for (check in FamilyCheck.entries.filter { it.isResult }) {
            val text = familyTextOf(check)
            assertTrue(check.name, text.body.isNotEmpty())
            assertEquals(check.name, null, text.yes)
            assertEquals(check.name, null, text.no)
        }
    }

    @Test
    fun `nenhum texto do ecra da familia diz seguro`() {
        val ids = FamilyCheck.entries.flatMap { familySpeech(it) }
        for (path in listOf(PORTUGUESE_STRINGS, ENGLISH_STRINGS)) {
            for (line in ids) {
                val text = filled(line, path).lowercase()
                assertFalse("$path: $text", "seguro" in text)
                assertFalse("$path: $text", "safe" in text)
            }
        }
    }
}
