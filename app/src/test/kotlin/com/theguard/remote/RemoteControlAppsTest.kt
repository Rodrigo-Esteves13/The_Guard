package com.theguard.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteControlAppsTest {
    private fun installedPackages(vararg packages: String) =
        InstalledApps { it in packages }

    @Test
    fun `sem nenhuma instalada a lista fica vazia`() {
        assertEquals(emptyList<String>(), RemoteControlApps.installed(installedPackages()))
    }

    @Test
    fun `devolve o nome das instaladas pela ordem da lista`() {
        val installed = installedPackages("com.sand.airdroid", "com.anydesk.anydeskandroid")

        assertEquals(listOf("AnyDesk", "AirDroid"), RemoteControlApps.installed(installed))
    }

    @Test
    fun `outras aplicacoes nao contam`() {
        val installed = installedPackages("com.example.calculadora")

        assertEquals(emptyList<String>(), RemoteControlApps.installed(installed))
    }

    @Test
    fun `a lista nao repete pacotes nem nomes`() {
        val known = RemoteControlApps.known

        assertEquals(known.size, known.map { it.packageName }.toSet().size)
        assertEquals(known.size, known.map { it.name }.toSet().size)
        assertTrue(known.all { it.name.isNotBlank() })
    }
}
