package com.theguard.core.privacy

import com.theguard.core.text.Links
import com.theguard.core.text.TextPreparer
import java.text.Normalizer

/**
 * Tira de uma mensagem o que identifica alguém ou dá acesso a alguma coisa, antes de ela sair do
 * telemóvel: emails, links, nomes de utilizador ("@nome"), contas bancárias, matrículas,
 * palavras-passe e códigos escritos a seguir a "senha é" ou "código de acesso é", códigos com
 * letras e algarismos misturados e números com quatro ou mais algarismos (telefones, cartões,
 * referências), mesmo partidos por espaços, vírgulas ou mudanças de linha.
 *
 * Não apanha tudo: nomes e moradas não se conseguem reconhecer (o ecrã de consentimento diz
 * isso), números de três algarismos ficam porque podem ser valores (salvo a seguir a "código",
 * "CVV" ou "PIN"), uma palavra-passe só com letras escrita depois de "senha e", sem o acento,
 * passa (confunde-se com "a senha e o email"), tal como uma escrita sem "é", ":" ou "=" ("a
 * senha Girassol"), com mais de três palavras pelo meio ("o código que lhe mandámos por SMS é
 * KQXZ") ou em várias palavras (só sai a primeira). Também passam um email escrito às
 * prestações ("nome (arroba) sitio"), um telefone escrito por extenso ("nove um dois") ou
 * partido por pontos e vírgulas ("912;345;678"), e os links que [Links] não reconhece.
 */
object Redactor {
    /** O texto enviado nunca passa disto. As regras da base de dados exigem o mesmo limite. */
    const val MAX_CHARS = 2000

    const val EMAIL = "[email]"
    const val LINK = "[link]"
    const val IBAN = "[iban]"
    const val NUMBER = "[numero]"
    const val PLATE = "[matricula]"
    const val CODE = "[codigo]"
    const val HANDLE = "[utilizador]"

    private const val MIN_DIGITS = 4

    /** Palavras que pode haver entre "senha" e "é", como em "senha do banco é". */
    private const val MAX_SECRET_WORDS = 3

    // Começa só no início de uma palavra, para não repetir o trabalho em cada letra. Acaba numa
    // letra ou algarismo, para não levar a vírgula ou o ponto da frase.
    private val email = Regex("""(?<![^\s@])[^\s@]+@[^\s@]*[\p{L}\p{N}]""")
    private val handle = Regex("""(?<![\p{L}\p{N}._@])@[\p{L}\p{N}_.]*[\p{L}\p{N}_]""")
    private val iban = Regex("""\b[a-z]{2}\d{2}[ .-]?\d[\d .-]{9,}\d""", RegexOption.IGNORE_CASE)

    // As formas das matrículas portuguesas: AA-00-AA, 00-AA-00, AA-00-00 e 00-00-AA.
    private val plate = Regex(
        """\b(?:[a-z]{2}-\d{2}-[a-z]{2}|\d{2}-[a-z]{2}-\d{2}|[a-z]{2}-\d{2}-\d{2}|""" +
            """\d{2}-\d{2}-[a-z]{2})\b""",
        RegexOption.IGNORE_CASE,
    )

    // As matrículas com espaços só em maiúsculas: em minúsculas apanhava "de 10 em".
    private val spacedPlate = Regex("""\b(?:[A-Z]{2} \d{2} [A-Z]{2}|\d{2} [A-Z]{2} \d{2})\b""")

    // O que vem depois de "senha é", "palavra-passe:", "PIN =" ou "código é" é segredo, com ou
    // sem algarismos. Pode haver até três palavras pelo meio ("código de acesso é", "senha do
    // banco:"). O "++" não volta atrás dentro de uma palavra, para não empatar num texto comprido.
    // Sem "é", ":" ou "=" não se tapa nada: "mudar a senha e o email" não diz qual é a senha.
    // Um "a" ou "o" logo a seguir fica: em "a minha senha é a papoila" o segredo é "papoila".
    private val spokenSecret = Regex(
        """\b((?:c[óo]digo|senha|password|palavra[ -]passe|pin)""" +
            """(?:\s+[\p{L}-]++){0,$MAX_SECRET_WORDS}?\s*(?:é|:|=)\s*(?:[ao]\s++)?+)[^\s\[]+""",
        RegexOption.IGNORE_CASE,
    )

    // Um código curto a seguir a "código", "CVV" ou "PIN", com ou sem o acento do "é". Os de
    // quatro ou mais já saíram como números.
    private val shortCode = Regex(
        """\b((?:c[óo]digo|cvv|cvc|pin)\s*(?:é|e\b|:|=)?\s*)\d{2,3}\b""",
        RegexOption.IGNORE_CASE,
    )

    // Palavras compridas, para ver se são códigos.
    private val longWord = Regex("""[\p{L}\p{N}]{4,}""")

    // Horas, valores, medidas e ordinais misturam letras e algarismos mas não são códigos.
    private val measure = Regex(
        """\d+(?:h\d{0,2}|min|km|kg|cm|mm|gb|mb|ml|eur|euros?|[oa])""",
        RegexOption.IGNORE_CASE,
    )

    // Algarismos seguidos, mesmo separados como se escreve um telefone ou um cartão, incluindo
    // os vários travessões (\p{Pd}), a tabulação e a mudança de linha.
    private val digitRun = Regex("""\+?\d[\d \t\r\n._/()\p{Pd}]*\d""")

    // Uma vírgula entre algarismos com três a seguir ("912,345,678") passa a espaço antes de
    // procurar números. Assim "2,50" e "20,00" ficam. Fica num passo à parte porque um grupo
    // repetido ("(a|b)*") rebenta a pilha do Java num texto comprido.
    private val groupComma = Regex("""(?<=\d),(?=\d{3})""")

    // Caracteres invisíveis, que partiriam um número em bocados curtos demais para apanhar.
    private val invisible = Regex("""\p{Cf}+""")

    // As palavras que avisam que há um código ou uma palavra-passe na mensagem.
    private val codeWord = Regex(
        """\b(?:c[óo]digos?|code|otp|token|pin|cvv|cvc|senha|password|palavra[ -]passe)\b""",
        RegexOption.IGNORE_CASE,
    )

    // 3 a 8 algarismos, com no máximo um espaço ou hífen a meio ("123-456"). Os algarismos à
    // volta não podem continuar o número: um telefone, com nove, fica.
    private val codeDigits = Regex("""(?<!\d[ .,-]?)\d{3}(?:[ -]?\d{1,5})?(?![ .,-]?\d)""")

    /**
     * Tapa só o que dá acesso a uma conta, códigos e palavras-passe, trocando cada um por [mark].
     * Serve para o texto que a pessoa envia a um familiar: os telefones e os valores ficam, para
     * se poder ver se é burla. Numa mensagem que fala de códigos, um valor como "1500" também sai.
     */
    fun maskSecrets(raw: String, mark: String): String {
        // Junta a letra e o acento escritos em separado, para "código" se reconhecer na mesma.
        val text = Normalizer.normalize(raw, Normalizer.Form.NFC)
        val withoutDigits = if (codeWord.containsMatchIn(text)) {
            codeDigits.replace(text) { mark }
        } else {
            text
        }
        // Um código já tapado começa por "[", e esta expressão não o volta a apanhar.
        return spokenSecret.replace(withoutDigits) { it.groupValues[1] + mark }
    }

    fun redact(raw: String): String {
        // NFKC passa algarismos de largura total e espaços especiais aos normais.
        val plain = Normalizer
            .normalize(raw.take(TextPreparer.MAX_ANALYZED_CHARS), Normalizer.Form.NFKC)
            .replace(invisible, "")
        val redacted = plain
            .replace(email, EMAIL)
            .replace(Links.pattern, LINK)
            .replace(handle, HANDLE)
            .replace(iban, IBAN)
            .replace(plate, PLATE)
            .replace(spacedPlate, PLATE)
            .replace(longWord) { word -> if (isCode(word.value)) CODE else word.value }
            // Cada vírgula trocada fica com quatro algarismos à volta, por isso sai sempre
            // dentro de um [numero] e não muda o texto que fica.
            .replace(groupComma, " ")
            .replace(digitRun) { run ->
                if (run.value.count(Char::isDigit) >= MIN_DIGITS) NUMBER else run.value
            }
            // Depois dos números: "O código é 483920." fica "[numero]." e não perde o ponto.
            .replace(spokenSecret) { it.groupValues[1] + CODE }
            .replace(shortCode) { it.groupValues[1] + CODE }
            .trim()
        // Só se corta depois de limpar: cortar antes podia deixar meio telefone por reconhecer.
        return cutAtWord(redacted, MAX_CHARS)
    }

    private fun isCode(word: String): Boolean =
        word.any(Char::isDigit) && word.any(Char::isLetter) && !measure.matches(word)

    /** Corta no fim de uma palavra, para não sobrar meio número ou meio email. */
    private fun cutAtWord(text: String, limit: Int): String {
        if (text.length <= limit) return text
        val head = text.take(limit)
        val lastSpace = head.indexOfLast(Char::isWhitespace)
        return when {
            lastSpace > 0 -> head.take(lastSpace)
            head.last().isHighSurrogate() -> head.dropLast(1)
            else -> head
        }
    }
}
