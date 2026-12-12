package com.theguard.core.rules

import com.theguard.core.text.Links
import com.theguard.core.text.PreparedText
import com.theguard.core.text.TextPreparer

/**
 * Como uma regra procura na mensagem. Cada tipo sabe procurar sozinho (método [matches]),
 * por isso o detetor não precisa de saber que tipos existem.
 */
sealed interface Matcher {
    fun matches(text: PreparedText): Boolean

    /**
     * Alguma das expressões aparece na mensagem, em palavras inteiras e seguidas.
     *
     * Escrever as expressões como se lêem: maiúsculas e acentos não contam ("código" apanha
     * "CODIGO"). Um `*` no fim de uma palavra aceita qualquer continuação: "transfer*" apanha
     * "transferir" e "transferência", mas "pin" não apanha "pinto".
     */
    class AnyPhrase(vararg phrases: String) : Matcher {
        // Cada expressão já partida em palavras, uma vez só, quando a regra é criada.
        private val parsed: List<List<PhraseWord>> = phrases.map(::parsePhrase)

        init {
            require(parsed.isNotEmpty()) { "AnyPhrase precisa de pelo menos uma expressão" }
        }

        override fun matches(text: PreparedText): Boolean =
            parsed.any { phrase -> containsInOrder(text.words, phrase) }

        /** Parte a expressão em palavras. Um símbolo seria ignorado, por isso é um erro. */
        private fun parsePhrase(phrase: String): List<PhraseWord> {
            val normalized = TextPreparer.normalize(phrase)
            require(validPhrase.matches(normalized)) {
                "expressão inválida: \"$phrase\" (só palavras, espaços, hífens e * no fim)"
            }
            return normalized.split(wordSeparator).map { part ->
                val isPrefix = part.endsWith(PREFIX_MARK)
                PhraseWord(part.removeSuffix(PREFIX_MARK), isPrefix)
            }
        }

        /** Procura as palavras da expressão, seguidas, em qualquer ponto da mensagem. */
        private fun containsInOrder(words: List<String>, phrase: List<PhraseWord>): Boolean {
            // Ciclos simples, sem criar listas por cada posição: a mensagem pode ter milhares
            // de palavras e há centenas de expressões.
            var start = 0
            while (start + phrase.size <= words.size) {
                var offset = 0
                while (offset < phrase.size && phrase[offset].accepts(words[start + offset])) {
                    offset++
                }
                if (offset == phrase.size) return true
                start++
            }
            return false
        }

        private data class PhraseWord(val text: String, val isPrefix: Boolean) {
            fun accepts(word: String): Boolean =
                if (isPrefix) word.startsWith(text) else word == text
        }

        private companion object {
            const val PREFIX_MARK = "*"

            // Palavras (letras e algarismos, com "*" opcional no fim) separadas por espaço
            // ou hífen.
            val validPhrase = Regex("""[\p{L}\p{N}]+\*?(?:[ -]+[\p{L}\p{N}]+\*?)*""")
            val wordSeparator = Regex("[ -]+")
        }
    }

    /**
     * Uma expressão regular encontra alguma coisa no texto normalizado (minúsculas, sem
     * acentos, com pontuação e símbolos). Serve para formas que não são palavras fixas, como
     * valores em euros. Escrever a expressão sem acentos e em minúsculas.
     */
    class Pattern(pattern: String) : Matcher {
        private val regex = Regex(pattern)

        override fun matches(text: PreparedText): Boolean = regex.containsMatchIn(text.normalized)
    }

    /**
     * Há um endereço da internet. É a mesma definição ([Links]) do aviso "Tem um link" do ecrã,
     * para o aviso e a pontuação não discordarem. Nunca lê nem avalia o endereço.
     */
    object Link : Matcher {
        override fun matches(text: PreparedText): Boolean = Links.present(text.normalized)
    }

    /** Basta uma das partes aparecer. Junta formas diferentes de procurar numa só regra. */
    class AnyOf(vararg parts: Matcher) : Matcher {
        private val options: List<Matcher> = parts.toList()

        init {
            require(options.isNotEmpty()) { "AnyOf precisa de pelo menos uma parte" }
        }

        override fun matches(text: PreparedText): Boolean = options.any { it.matches(text) }
    }

    /** Todas as partes aparecem (em qualquer ordem). Serve para combinações. */
    class AllOf(vararg parts: Matcher) : Matcher {
        private val required: List<Matcher> = parts.toList()

        init {
            require(required.isNotEmpty()) { "AllOf precisa de pelo menos uma parte" }
        }

        override fun matches(text: PreparedText): Boolean = required.all { it.matches(text) }
    }
}
