package com.theguard

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Ficheiros de textos do código-fonte. Os testes da app correm na pasta `app/`. */
internal const val PORTUGUESE_STRINGS = "src/main/res/values/strings.xml"
internal const val ENGLISH_STRINGS = "src/main/res/values-en/strings.xml"

/**
 * Um texto de um ficheiro de textos.
 *
 * @property texts o texto, na chave vazia; num plural, um texto por quantidade.
 */
internal data class StringEntry(val texts: Map<String, String>, val translatable: Boolean)

/** Lê os textos e os plurais de um ficheiro de textos, sem os comentários. */
internal fun readStrings(path: String): Map<String, StringEntry> {
    val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
    val children = document.documentElement.childNodes
    return (0 until children.length)
        .mapNotNull { children.item(it) as? Element }
        .associate { element ->
            element.getAttribute("name") to StringEntry(
                texts = textsOf(element),
                translatable = element.getAttribute("translatable") != "false",
            )
        }
}

private fun textsOf(element: Element): Map<String, String> {
    if (element.tagName != "plurals") return mapOf("" to element.textContent)
    val items = element.getElementsByTagName("item")
    return (0 until items.length)
        .map { items.item(it) as Element }
        .associate { it.getAttribute("quantity") to it.textContent }
}
