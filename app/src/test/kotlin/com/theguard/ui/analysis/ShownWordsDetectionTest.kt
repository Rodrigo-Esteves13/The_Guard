package com.theguard.ui.analysis

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.theguard.arena.loadBundledArena
import com.theguard.core.detect.Analysis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val SCAM = "Este é o meu novo número. Mande o código com urgência para pagar."

/** Mostrar as palavras com acentos não mexe no veredito nem nos identificadores dos motivos. */
@RunWith(RobolectricTestRunner::class)
class ShownWordsDetectionTest {
    private val arena = loadBundledArena(ApplicationProvider.getApplicationContext<Context>())

    private fun ids(analysis: Analysis): List<String> = when (analysis) {
        is Analysis.Alert -> analysis.signals.map { it.id }
        is Analysis.NoAlert -> analysis.weakSignals.map { it.id }
        is Analysis.Unreadable -> emptyList()
    }

    @Test
    fun `o veredito e os identificadores sao os mesmos, so as palavras ganham acentos`() {
        val before = arena.compare(SCAM).bayes
        val forms = originalForms(SCAM)
        val signals = (before as Analysis.Alert).signals
        val shown = signals.map { signalLine(it, forms) }
        val after = arena.compare(SCAM).bayes

        assertEquals(before, after)
        assertEquals(ids(before), ids(after))
        assertTrue(ids(before).none { id -> id.any { it in "áàâãéêíóôõúç" } })
        assertTrue(shown.any { line -> line is Line.Resource && line.args.any { it == "número" || it == "código" } })
    }
}
