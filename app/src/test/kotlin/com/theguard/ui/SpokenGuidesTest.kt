package com.theguard.ui

import com.theguard.ENGLISH_STRINGS
import com.theguard.PORTUGUESE_STRINGS
import com.theguard.R
import com.theguard.guide.ScamStep
import com.theguard.readStrings
import com.theguard.ui.analysis.Line
import com.theguard.ui.family.FamilyChecks
import com.theguard.ui.family.familySpeech
import com.theguard.ui.guide.guideSpeech
import com.theguard.ui.guide.remoteAppsLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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

    private fun progress(number: Int) = Line.Resource(R.string.guide_progress, listOf(number, total))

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
            guideSpeech(ScamStep.STOP),
        )
    }

    @Test
    fun `cada passo le textos diferentes`() {
        val titlesAndBodies = ScamStep.entries.flatMap { guideSpeech(it).drop(1) }

        assertEquals(2 * total, titlesAndBodies.distinct().size)
    }

    @Test
    fun `no passo do aparelho le tambem o aviso das aplicacoes encontradas`() {
        val apps = listOf("AnyDesk", "RustDesk")

        assertEquals(
            deviceStep + Line.Resource(R.string.guide_remote_title) + remoteAppsLine(apps),
            guideSpeech(ScamStep.CHECK_DEVICE, apps),
        )
        assertEquals(deviceStep, guideSpeech(ScamStep.CHECK_DEVICE))
    }

    @Test
    fun `noutro passo o aviso nao e lido`() {
        assertEquals(
            guideSpeech(ScamStep.STOP),
            guideSpeech(ScamStep.STOP, listOf("AnyDesk")),
        )
    }

    @Test
    fun `ao retomar le primeiro o convite a recomecar`() {
        assertEquals(
            listOf(Line.Resource(R.string.guide_resumed)) + deviceStep,
            guideSpeech(ScamStep.CHECK_DEVICE, resumed = true),
        )
    }

    @Test
    fun `o numero do passo preenche o texto nas duas linguas`() {
        val first = guideSpeech(ScamStep.STOP).first()

        assertEquals("Passo 1 de $total", filled(first, PORTUGUESE_STRINGS))
        assertTrue(filled(first, ENGLISH_STRINGS).contains("1"))
        assertTrue(filled(first, ENGLISH_STRINGS).contains(total.toString()))
    }

    @Test
    fun `o ecra da familia le a introducao e cada verificacao pela ordem do ecra`() {
        val expected = listOf(Line.Resource(R.string.family_check_intro)) +
            FamilyChecks.map { Line.Resource(it) }

        assertEquals(expected, familySpeech())
        assertEquals(5, FamilyChecks.distinct().size)
    }
}
