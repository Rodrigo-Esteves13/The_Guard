package com.theguard.family

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** As preferências a sério (simuladas na JVM): o que fica guardado quando a app fecha e abre. */
@RunWith(RobolectricTestRunner::class)
class PreferencesRelativeStoreTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()

    private val rui = SavedRelative("Rui (filho)", "910000000")
    private val ana = SavedRelative("Ana (vizinha)", "910000001")

    @Test
    fun `quem ja tinha uma pessoa guardada nao a perde e fica sem segunda`() {
        // O que as versões anteriores escreviam: só "name" e "number".
        context.getSharedPreferences("saved_relative", 0).edit()
            .putString("name", "Rui (filho)").putString("number", "910000000").commit()

        val store = PreferencesRelativeStore(context)

        assertEquals(rui, store.load())
        assertNull(store.loadSecond())
    }

    @Test
    fun `as duas pessoas sobrevivem a uma app nova`() {
        val before = PreferencesRelativeStore(context)
        before.save(rui)
        before.saveSecond(ana)

        // Outra instancia, como depois de o Android fechar a app.
        val after = PreferencesRelativeStore(context)

        assertEquals(rui, after.load())
        assertEquals(ana, after.loadSecond())
    }

    @Test
    fun `uma segunda sem primeira nao aparece`() {
        context.getSharedPreferences("saved_relative", 0).edit()
            .putString("second_name", "Ana (vizinha)").putString("second_number", "910000001").commit()

        val store = PreferencesRelativeStore(context)

        assertNull(store.load())
        assertNull(store.loadSecond())
    }

    @Test
    fun `apagar a primeira promove a segunda nas preferencias`() {
        val store = PreferencesRelativeStore(context)
        store.save(rui)
        store.saveSecond(ana)

        forgetFirst(store)

        val reopened = PreferencesRelativeStore(context)
        assertEquals(ana, reopened.load())
        assertNull(reopened.loadSecond())
    }

    @Test
    fun `apagar a segunda deixa a primeira`() {
        val store = PreferencesRelativeStore(context)
        store.save(rui)
        store.saveSecond(ana)

        store.forgetSecond()

        assertEquals(rui, PreferencesRelativeStore(context).load())
        assertNull(PreferencesRelativeStore(context).loadSecond())
    }
}
