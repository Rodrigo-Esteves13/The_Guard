package com.theguard.core.privacy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exemplos inventados: nenhum número, conta ou endereço é de alguém. */
class RedactorTest {

    @Test
    fun `telefones e codigos saem, com ou sem espacos`() {
        assertEquals("Liga para o [numero]", Redactor.redact("Liga para o 912 000 000"))
        assertEquals("Liga para o [numero]", Redactor.redact("Liga para o +351 912000000"))
        assertEquals("O código é [numero].", Redactor.redact("O código é 483920."))
        assertEquals("Ref [numero]", Redactor.redact("Ref 123-456-789"))
    }

    @Test
    fun `um numero com espacos especiais ou invisiveis nao escapa`() {
        assertEquals("[numero]", Redactor.redact("912 000 000"))
        assertEquals("[numero]", Redactor.redact("912​000​000"))
        assertEquals("[numero]", Redactor.redact("９１２０００"))
    }

    @Test
    fun `valores pequenos e horas ficam`() {
        val text = "Pague 20 euros ou 2,50€ nas próximas 24h."

        assertEquals(text, Redactor.redact(text))
    }

    @Test
    fun `emails, contas e ligacoes saem`() {
        assertEquals("Escreva para [email]", Redactor.redact("Escreva para ana.silva@exemplo.pt"))
        assertEquals("IBAN [iban]", Redactor.redact("IBAN PT50 0000 0000 0000 0000 0000 0"))
        assertEquals("Veja [link] hoje", Redactor.redact("Veja https://exemplo.pt/a?id=1 hoje"))
        assertEquals("Veja [link]", Redactor.redact("Veja www.exemplo.com"))
        assertEquals("Veja [link]", Redactor.redact("Veja entregas-exemplo.com/pagar"))
        assertEquals("Veja [link] já", Redactor.redact("Veja exemplo.xyz já"))
    }

    @Test
    fun `matriculas e codigos com letras saem`() {
        assertEquals("O carro [matricula] e o [matricula]", Redactor.redact("O carro AA-00-BB e o 00-cc-00"))
        assertEquals("Use [codigo] agora", Redactor.redact("Use X7K9P2 agora"))
        assertEquals("Ref [codigo]", Redactor.redact("Ref AB1234CD"))
        // Valores, horas e palavras curtas não são códigos.
        val text = "São 100euros pelo mp3 às 14h30, daqui a 15min"
        assertEquals(text, Redactor.redact(text))
    }

    @Test
    fun `palavras-passe e codigos curtos saem`() {
        assertEquals("A minha senha é [codigo]", Redactor.redact("A minha senha é abc123"))
        assertEquals("Senha: [codigo]", Redactor.redact("Senha: Benfica1"))
        assertEquals("Palavra-passe = [codigo]", Redactor.redact("Palavra-passe = girassol"))
        assertEquals("Código: [codigo]", Redactor.redact("Código: X7K9"))
        assertEquals("O código é [codigo]", Redactor.redact("O código é 123"))
        assertEquals("O codigo e [codigo]", Redactor.redact("O codigo e 45"))
        assertEquals("CVV [codigo]", Redactor.redact("CVV 123"))
        // "mudar a senha e o email" não diz qual é a senha.
        val text = "Quer mudar a senha e o email?"
        assertEquals(text, Redactor.redact(text))
    }

    @Test
    fun `outros separadores, matriculas com espacos e nomes de utilizador saem`() {
        assertEquals("Ligue [numero]", Redactor.redact("Ligue 912–000–000"))
        assertEquals("[numero]", Redactor.redact("912‑000‑000"))
        assertEquals("[numero]", Redactor.redact("912\t000\t000"))
        assertEquals("O carro [matricula]", Redactor.redact("O carro AB 12 CD"))
        assertEquals("de 10 em 10", Redactor.redact("de 10 em 10"))
        assertEquals("Segue [utilizador] hoje", Redactor.redact("Segue @joao_ficticio hoje"))
        assertEquals("Para [email], hoje", Redactor.redact("Para ana@exemplo.pt, hoje"))
    }

    @Test
    fun `um telefone partido por mudancas de linha ou virgulas sai`() {
        assertEquals("Liga para o [numero]", Redactor.redact("Liga para o 912\n345\n678"))
        assertEquals("Liga para o [numero]", Redactor.redact("Liga para o 912\r\n345\r\n678"))
        assertEquals("Liga para o [numero]", Redactor.redact("Liga para o 912,345,678"))
        // Valores com vírgula decimal e listas de números pequenos ficam.
        val values = "Custa 2,50 ou 20,00 euros, e 1, 2, 3 vezes."
        assertEquals(values, Redactor.redact(values))
    }

    @Test
    fun `segredos com palavras pelo meio saem`() {
        assertEquals(
            "O código de acesso é [codigo]",
            Redactor.redact("O código de acesso é KQXZTB"),
        )
        assertEquals(
            "A minha senha do banco é [codigo]",
            Redactor.redact("A minha senha do banco é Girassol"),
        )
        assertEquals("Senha do multibanco: [codigo]", Redactor.redact("Senha do multibanco: Rosa"))
        assertEquals("O código é [numero].", Redactor.redact("O código é 483920."))
        // Sem "é", ":" ou "=" a frase não diz qual é o segredo.
        val text = "Quer mudar a senha e o email do banco?"
        assertEquals(text, Redactor.redact(text))
    }

    @Test
    fun `um pin curto sai como o cvv`() {
        assertEquals("PIN [codigo]", Redactor.redact("PIN 482"))
        assertEquals("O pin: [codigo]", Redactor.redact("O pin: 48"))
    }

    @Test
    fun `um link com terminacao que tambem e palavra sai`() {
        assertEquals("Pague em [link]", Redactor.redact("Pague em ctt-entregas.eu"))
        val text = "Olá.Eu sou a tua neta. Liga-me.De manhã"
        assertEquals(text, Redactor.redact(text))
    }

    @Test
    fun `um telefone no ponto do corte nao fica a meio`() {
        val filler = "a ".repeat((Redactor.MAX_CHARS - 6) / 2)

        val redacted = Redactor.redact(filler + "912 000 000 e mais texto")

        assertFalse("912" in redacted)
        assertTrue(redacted.length <= Redactor.MAX_CHARS)
    }

    @Test
    fun `o texto enviado nunca passa do limite`() {
        val long = Redactor.redact("palavra ".repeat(5_000))
        val withoutSpaces = Redactor.redact("a".repeat(50_000))
        // As marcas "[numero]" são maiores do que quatro algarismos.
        val manyCodes = Redactor.redact("1234 x ".repeat(400))

        assertTrue(long.length <= Redactor.MAX_CHARS)
        assertEquals(Redactor.MAX_CHARS, withoutSpaces.length)
        assertTrue(manyCodes.length <= Redactor.MAX_CHARS)
        assertFalse("1234" in manyCodes)
    }

    @Test(timeout = 5_000)
    fun `texto feito para empatar as expressoes acaba depressa`() {
        val nastyList = listOf(
            "a.", "-", "1 ", "a", "a@", "1.", "pt",
            // Para os padrões novos: vírgulas, linhas, segredos com palavras e "nome-x.eu".
            "1,", "1\n", "12,3", "senha ", "senha do ", "código de a ", "a-", "a-b.", "liga-me.",
        )
        for (nasty in nastyList) {
            Redactor.redact(nasty.repeat(10_000))
        }
    }

    @Test
    fun `vazia ou so emoji nao falha`() {
        assertEquals("", Redactor.redact("   "))
        assertEquals("😀", Redactor.redact("😀"))
    }

    @Test
    fun `o artigo antes da senha nao conta como a senha`() {
        assertEquals("A minha senha é a [codigo]", Redactor.redact("A minha senha é a papoila."))
    }

    @Test
    fun `codigos no plural e OTP tambem sao tapados na partilha`() {
        assertEquals(
            "Os seus códigos: [x] e [x].",
            Redactor.maskSecrets("Os seus códigos: 483920 e 192837.", "[x]"),
        )
        assertEquals("OTP: [x].", Redactor.maskSecrets("OTP: 483920.", "[x]"))
    }

    @Test
    fun `para um familiar saem os codigos e ficam os telefones e os valores`() {
        fun mask(text: String) = Redactor.maskSecrets(text, "[x]")

        assertEquals("[x] é o seu código.", mask("483920 é o seu código."))
        assertEquals("Use o código [x] hoje.", mask("Use o código 4839 hoje."))
        assertEquals("A sua senha é [x]", mask("A sua senha é Girassol"))
        assertEquals("O código é [x]. Ligue 912 000 000.", mask("O código é 483920. Ligue 912 000 000."))
        assertEquals("Pague 1500 euros para o 912000000.", mask("Pague 1500 euros para o 912000000."))
    }
}
