package com.theguard.ui.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** O toque a dobrar no "Passo seguinte" do guia. */
class TapGuardTest {
    private var now = 10_000L
    private val guard = TapGuard { now }

    @Test
    fun `o segundo toque logo a seguir nao conta`() {
        assertTrue(guard.accepts())
        now += TAP_QUIET_MILLIS - 1
        assertFalse(guard.accepts())
    }

    @Test
    fun `passado o tempo de espera volta a contar`() {
        assertTrue(guard.accepts())
        now += TAP_QUIET_MILLIS
        assertTrue(guard.accepts())
    }

    @Test
    fun `logo depois de o ecra mudar nao conta`() {
        guard.changed()
        assertFalse(guard.accepts())
        now += TAP_QUIET_MILLIS
        assertTrue(guard.accepts())
    }

    @Test
    fun `um toque ignorado nao prolonga a espera`() {
        assertTrue(guard.accepts())
        now += TAP_QUIET_MILLIS - 1
        assertFalse(guard.accepts())
        now += 1
        assertTrue(guard.accepts())
    }
}
