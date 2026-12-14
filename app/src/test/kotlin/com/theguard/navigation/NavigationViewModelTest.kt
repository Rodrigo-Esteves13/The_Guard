package com.theguard.navigation

import com.theguard.share.SharedInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationViewModelTest {
    private val navigation = NavigationViewModel()

    @Test
    fun `abre no inicio`() {
        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `abre o ecra escolhido`() {
        navigation.open(Screen.SCAM_GUIDE)

        assertEquals(Screen.SCAM_GUIDE, navigation.screen)
    }

    @Test
    fun `partilha com texto vai para a analise mesmo a meio de um guia`() {
        navigation.open(Screen.SCAM_GUIDE)

        navigation.onShared(SharedInput.Text("mensagem inventada"))

        assertEquals(Screen.ANALYSIS, navigation.screen)
    }

    @Test
    fun `partilha sem texto vai para a analise, que explica o problema`() {
        navigation.onShared(SharedInput.Unsupported)

        assertEquals(Screen.ANALYSIS, navigation.screen)
    }

    @Test
    fun `abrir sem partilha nao muda de ecra`() {
        navigation.open(Screen.FAMILY_CHECK)

        navigation.onShared(SharedInput.None)

        assertEquals(Screen.FAMILY_CHECK, navigation.screen)
    }

    @Test
    fun `repoe o ecra pelo nome guardado`() {
        navigation.restore("FAMILY_CHECK")

        assertEquals(Screen.FAMILY_CHECK, navigation.screen)
    }

    @Test
    fun `a arena abre e repoe-se pelo nome`() {
        navigation.open(Screen.ARENA)
        assertEquals(Screen.ARENA, navigation.screen)

        navigation.restore(Screen.ARENA.name)
        assertEquals(Screen.ARENA, navigation.screen)
    }

    @Test
    fun `partilha com texto sai da arena para a analise`() {
        navigation.open(Screen.ARENA)

        navigation.onShared(SharedInput.Text("mensagem inventada"))

        assertEquals(Screen.ANALYSIS, navigation.screen)
    }

    @Test
    fun `lembra-se de que a familia foi aberta a partir da resposta, ate abrir outro ecra`() {
        navigation.open(Screen.ANALYSIS)
        navigation.openFromResult(Screen.FAMILY_CHECK)
        assertEquals(Screen.FAMILY_CHECK, navigation.screen)
        assertTrue(navigation.openedFromResult)

        navigation.open(Screen.SCAM_GUIDE)
        assertFalse(navigation.openedFromResult)
    }

    @Test
    fun `o guia tambem se pode abrir a partir da resposta`() {
        navigation.open(Screen.ANALYSIS)
        navigation.openFromResult(Screen.SCAM_GUIDE)

        assertEquals(Screen.SCAM_GUIDE, navigation.screen)
        assertTrue(navigation.openedFromResult)
    }

    @Test
    fun `da familia para o guia continua a saber-se que se veio da resposta`() {
        navigation.openFromResult(Screen.FAMILY_CHECK)
        navigation.openKeepingOrigin(Screen.SCAM_GUIDE)

        assertEquals(Screen.SCAM_GUIDE, navigation.screen)
        assertTrue(navigation.openedFromResult)

        navigation.open(Screen.FAMILY_CHECK)
        navigation.openKeepingOrigin(Screen.SCAM_GUIDE)

        assertFalse(navigation.openedFromResult)
    }

    @Test
    fun `nome desconhecido ou ausente leva ao inicio`() {
        navigation.open(Screen.ANALYSIS)
        navigation.restore("OUTRO")
        assertEquals(Screen.HOME, navigation.screen)

        navigation.open(Screen.ANALYSIS)
        navigation.restore(null)
        assertEquals(Screen.HOME, navigation.screen)
    }
}
