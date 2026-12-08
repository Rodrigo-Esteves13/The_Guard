package com.theguard.core.privacy

import com.theguard.core.text.Links
import com.theguard.core.text.TextPreparer
import java.text.Normalizer

/**
 * Tira de uma mensagem o que identifica alguém ou dá acesso a alguma coisa, antes de ela sair do
 * telemóvel: emails, ligações, nomes de utilizador ("@nome"), contas bancárias, matrículas,
 * palavras-passe escritas a seguir a "senha é", códigos com letras e algarismos misturados e
 * números com quatro ou mais algarismos (telefones, cartões, referências).
 *
 * Não apanha tudo: nomes e moradas não se conseguem reconhecer (o ecrã de consentimento diz
 * isso), números de três algarismos ficam porque podem ser valores (salvo a seguir a "código"
 * ou "CVV"), uma palavra-passe só com letras escrita depois de "senha e", sem o acento, passa
 * (confunde-se com "a senha e o email"), tal como um email escrito às prestações
 * ("nome (arroba) sitio").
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

    // O que vem depois de "senha é", "palavra-passe:" ou "PIN =" é segredo, com ou sem
    // algarismos.
    private val spokenSecret = Regex(
        """\b((?:senha|password|palavra[ -]passe|pin)\s*(?:é|:|=)\s*)[^\s\[]+""",
        RegexOption.IGNORE_CASE,
    )

    // Um código curto a seguir a "código" ou "CVV", com ou sem o acento do "é". Os de quatro ou
    // mais já saíram como números.
    private val shortCode = Regex(
        """\b((?:c[óo]digo|cvv|cvc)\s*(?:é|e\b|:|=)?\s*)\d{2,3}\b""",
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
    // os vários travessões (\p{Pd}) e a tabulação.
    private val digitRun = Regex("""\+?\d[\d \t._/()\p{Pd}]*\d""")

    // Caracteres invisíveis, que partiriam um número em bocados curtos demais para apanhar.
    private val invisible = Regex("""\p{Cf}+""")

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
            .replace(spokenSecret) { it.groupValues[1] + CODE }
            .replace(longWord) { word -> if (isCode(word.value)) CODE else word.value }
            .replace(digitRun) { run ->
                if (run.value.count(Char::isDigit) >= MIN_DIGITS) NUMBER else run.value
            }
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
