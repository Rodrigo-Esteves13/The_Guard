package com.theguard

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Teste mínimo: confirma que `./gradlew test` compila e corre testes.
 * Os testes da deteção de burlas chegam com o módulo `core`.
 */
class BuildConfigurationTest {
    @Test
    fun `a classe principal pertence ao pacote da app`() {
        assertEquals("com.theguard", MainActivity::class.java.packageName)
    }
}
