package com.theguard.ui.helper

import com.theguard.family.HelperPromptStore
import com.theguard.family.PickedContact
import com.theguard.family.RelativeStore
import com.theguard.family.SavedRelative
import com.theguard.family.shouldAskHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HelperViewModelTest {
    private class FakeRelatives(private var saved: SavedRelative? = null) : RelativeStore {
        override fun load(): SavedRelative? = saved

        override fun save(relative: SavedRelative) {
            saved = relative
        }

        override fun forget() {
            saved = null
        }

        override fun loadSecond(): SavedRelative? = null

        override fun saveSecond(relative: SavedRelative) = Unit

        override fun forgetSecond() = Unit
    }

    private class FakeAnswers(var answered: Boolean = false) : HelperPromptStore {
        override fun isAnswered(): Boolean = answered

        override fun markAnswered() {
            answered = true
        }
    }

    private val relatives = FakeRelatives()
    private val answers = FakeAnswers()

    private fun helper() = HelperViewModel(relatives, answers)

    @Test
    fun `a decisao so mostra o passo na primeira vez e sem familiar guardado`() {
        val ana = SavedRelative("Ana", "900000000")

        assertTrue(shouldAskHelper(answered = false, saved = null))
        assertFalse("depois de responder", shouldAskHelper(answered = true, saved = null))
        assertFalse("com familiar guardado", shouldAskHelper(answered = false, saved = ana))
        assertFalse(shouldAskHelper(answered = true, saved = ana))
    }

    @Test
    fun `na primeira vez o passo aparece`() {
        assertTrue(helper().asks)
    }

    @Test
    fun `mais tarde esconde o passo e nao volta a aparecer`() {
        val helper = helper()

        helper.later()

        assertFalse(helper.asks)
        assertTrue(answers.answered)
        // A app foi fechada e aberta: o indicador guardado chega.
        assertFalse(helper().asks)
        assertNull("mais tarde nao guarda ninguem", relatives.load())
    }

    @Test
    fun `quem ja tem familiar guardado nao ve o passo`() {
        relatives.save(SavedRelative("Ana", "900000000"))

        assertFalse(helper().asks)
    }

    @Test
    fun `escolher guarda o familiar e esconde o passo para sempre`() {
        val helper = helper()

        helper.chosen(PickedContact(" Ana ", "900 000 000"))

        assertEquals(SavedRelative("Ana", "900 000 000"), relatives.load())
        assertFalse(helper.asks)
        assertNull(helper.problem)
        assertTrue(answers.answered)
    }

    @Test
    fun `um contacto sem numero deixa o passo e diz porque`() {
        val helper = helper()

        helper.chosen(PickedContact("Ana", null))

        assertTrue(helper.asks)
        assertEquals(HelperProblem.NO_NUMBER, helper.problem)
        assertFalse(answers.answered)
        assertNull(relatives.load())
    }

    @Test
    fun `um contacto que nao se leu tambem deixa o passo`() {
        val helper = helper()

        helper.chosen(null)

        assertTrue(helper.asks)
        assertEquals(HelperProblem.NO_NUMBER, helper.problem)
    }

    @Test
    fun `sem contactos o passo fica e mais tarde continua a funcionar`() {
        val helper = helper()

        helper.contactsUnavailable()

        assertTrue(helper.asks)
        assertEquals(HelperProblem.NO_CONTACTS, helper.problem)

        helper.later()

        assertFalse(helper.asks)
        assertNull(helper.problem)
    }

    @Test
    fun `depois de um erro, escolher outro contacto resolve o passo`() {
        val helper = helper()
        helper.chosen(PickedContact("Ana", ""))

        helper.chosen(PickedContact("Rui", "910000000"))

        assertFalse(helper.asks)
        assertNull(helper.problem)
        assertEquals(SavedRelative("Rui", "910000000"), relatives.load())
    }
}
