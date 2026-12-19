package com.theguard

import com.theguard.remote.RemoteControlApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Garantias de privacidade que só o manifesto dá. Os testes da app correm na pasta `app/`.
 *
 * Lê o manifesto do código-fonte, não o do APK. O APK junta o das bibliotecas: uma permissão
 * interna da própria app (`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, que o Android não mostra
 * a ninguém) e um recetor protegido do perfil de instalação. Nenhum pede nada ao utilizador.
 */
class ManifestTest {
    private val manifest = File("src/main/AndroidManifest.xml").readText()
        // Os comentários explicam o manifesto e podem falar do que ele não tem.
        .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")

    @Test
    fun `a app so pede as permissoes da internet`() {
        val asked = Regex("""<uses-permission[^>]*android:name="([^"]+)"""")
            .findAll(manifest)
            .map { it.groupValues[1] }
            .toSet()

        assertEquals(
            setOf("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"),
            asked,
        )
    }

    @Test
    fun `o SMS ao familiar nao pede permissao de enviar mensagens`() {
        // "Enviar SMS" abre a app de mensagens com o texto escrito: quem envia é a pessoa.
        assertFalse("SEND_SMS" in manifest)
        assertFalse("android.permission.READ_SMS" in manifest)
        // Sem queries para o smsto: startActivity apanha a falta de app em vez de a procurar antes.
        assertFalse("smsto" in manifest)
    }

    @Test
    fun `as copias de seguranca continuam desligadas`() {
        // O que a recolha guarda no telemóvel não pode ir para a conta da pessoa.
        assertTrue("android:allowBackup=\"false\"" in manifest)
    }

    @Test
    fun `so a atividade principal esta exposta a outras apps`() {
        assertEquals(1, Regex("""android:exported="true"""").findAll(manifest).count())
    }

    @Test
    fun `os pacotes de controlo remoto estao todos declarados em queries`() {
        val declared = Regex("""<package\s+android:name="([^"]+)"""")
            .findAll(manifest)
            .map { it.groupValues[1] }
            .toSet()

        assertEquals(RemoteControlApps.known.map { it.packageName }.toSet(), declared)
    }
}
