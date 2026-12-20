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
    fun `abre as burlas que andam por ai e volta ao inicio`() {
        navigation.open(Screen.KNOWN_SCAMS)

        assertEquals(Screen.KNOWN_SCAMS, navigation.screen)
        navigation.back()
        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `do guia aberto a partir das burlas que andam por ai volta-se a elas`() {
        navigation.open(Screen.KNOWN_SCAMS)
        navigation.open(Screen.SCAM_GUIDE)

        navigation.back()

        assertEquals(Screen.KNOWN_SCAMS, navigation.screen)
        assertEquals(listOf("KNOWN_SCAMS"), navigation.savedPath())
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
    fun `partilha com texto sai da arena para a analise`() {
        navigation.open(Screen.ARENA)

        navigation.onShared(SharedInput.Text("mensagem inventada"))

        assertEquals(Screen.ANALYSIS, navigation.screen)
    }

    @Test
    fun `o caminho da resposta ao guia recua um ecra de cada vez`() {
        navigation.open(Screen.ANALYSIS)
        navigation.open(Screen.FAMILY_CHECK)
        navigation.open(Screen.SCAM_GUIDE)

        navigation.back()
        assertEquals(Screen.FAMILY_CHECK, navigation.screen)
        navigation.back()
        assertEquals(Screen.ANALYSIS, navigation.screen)
        navigation.back()
        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `so se pode recuar um ecra quando o anterior nao e o inicio`() {
        assertFalse(navigation.canStepBack)

        navigation.open(Screen.ANALYSIS)
        assertFalse(navigation.canStepBack)

        navigation.open(Screen.FAMILY_CHECK)
        assertTrue(navigation.canStepBack)

        navigation.back()
        assertFalse(navigation.canStepBack)
    }

    @Test
    fun `recuar no inicio nao faz nada`() {
        navigation.back()

        assertEquals(Screen.HOME, navigation.screen)
        assertTrue(navigation.savedPath().isEmpty())
    }

    @Test
    fun `abrir o inicio esquece o caminho todo`() {
        navigation.open(Screen.ANALYSIS)
        navigation.open(Screen.FAMILY_CHECK)

        navigation.open(Screen.HOME)

        assertEquals(Screen.HOME, navigation.screen)
        assertFalse(navigation.canStepBack)
        assertTrue(navigation.savedPath().isEmpty())
    }

    @Test
    fun `abrir um ecra que ja esta no caminho volta a ele em vez de o repetir`() {
        navigation.open(Screen.ANALYSIS)
        navigation.open(Screen.FAMILY_CHECK)
        navigation.open(Screen.SCAM_GUIDE)

        navigation.open(Screen.ANALYSIS)

        assertEquals(Screen.ANALYSIS, navigation.screen)
        assertEquals(listOf("ANALYSIS"), navigation.savedPath())
    }

    @Test
    fun `uma partilha esquece o caminho e fica so a analise`() {
        navigation.open(Screen.SETTINGS)
        navigation.open(Screen.ARENA)

        navigation.onShared(SharedInput.Text("mensagem inventada"))

        assertEquals(listOf("ANALYSIS"), navigation.savedPath())
        navigation.back()
        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `repoe o caminho guardado pela mesma ordem`() {
        navigation.restore(listOf("ANALYSIS", "FAMILY_CHECK", "SCAM_GUIDE"))

        assertEquals(Screen.SCAM_GUIDE, navigation.screen)
        navigation.back()
        assertEquals(Screen.FAMILY_CHECK, navigation.screen)
        navigation.back()
        assertEquals(Screen.ANALYSIS, navigation.screen)
    }

    @Test
    fun `o caminho guardado e o reposto sao o mesmo`() {
        navigation.open(Screen.SETTINGS)
        navigation.open(Screen.ARENA)
        val saved = navigation.savedPath()

        val other = NavigationViewModel()
        other.restore(saved)

        assertEquals(saved, other.savedPath())
        assertEquals(Screen.ARENA, other.screen)
    }

    @Test
    fun `repor substitui o caminho que la estava`() {
        navigation.open(Screen.SETTINGS)

        navigation.restore(listOf("ARENA"))

        assertEquals(listOf("ARENA"), navigation.savedPath())
    }

    @Test
    fun `sem caminho guardado fica-se no inicio`() {
        navigation.open(Screen.ANALYSIS)
        navigation.restore(null)
        assertEquals(Screen.HOME, navigation.screen)

        navigation.open(Screen.ANALYSIS)
        navigation.restore(emptyList())
        assertEquals(Screen.HOME, navigation.screen)
    }

    @Test
    fun `nomes desconhecidos, repetidos ou do inicio nao entram no caminho`() {
        navigation.restore(listOf("OUTRO", "HOME", "ANALYSIS", "ANALYSIS", "", "FAMILY_CHECK"))

        assertEquals(listOf("ANALYSIS", "FAMILY_CHECK"), navigation.savedPath())
    }

    @Test
    fun `so nomes desconhecidos levam ao inicio`() {
        navigation.restore(listOf("OUTRO", "x"))

        assertEquals(Screen.HOME, navigation.screen)
    }
}
