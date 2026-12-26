package com.theguard.incidents

import com.theguard.core.rules.RuleBook

// Um aviso por linha, com os campos separados por ";" e as regras por ",":
// id;hora;regra,regra;RESPOSTA;hora da resposta;partilha (0 ou 1)

private const val FIELD = ";"
private const val ITEM = ","
private const val FIELDS = 6

/** Quantos motivos se guardam de cada aviso. */
const val INCIDENT_MAX_RULES = 3

/**
 * Os únicos textos que podem ir para o registo como motivo. O Naive Bayes dá palavras da própria
 * mensagem como motivos: ficam de fora por não serem regras.
 */
private val knownRules: Set<String> = RuleBook.rules.map { it.id }.toSet()

internal fun storableRules(ids: List<String>): List<String> =
    ids.filter { it in knownRules }.distinct().take(INCIDENT_MAX_RULES)

internal fun encodeIncidents(incidents: List<Incident>): String = incidents.joinToString("\n") {
    listOf(
        it.id,
        it.atMillis,
        it.ruleIds.joinToString(ITEM),
        it.resolution?.name.orEmpty(),
        it.resolvedAtMillis ?: "",
        if (it.summaryShared) 1 else 0,
    ).joinToString(FIELD)
}

/** Uma linha estragada é ignorada e as outras leem-se na mesma. */
internal fun decodeIncidents(text: String?): List<Incident> =
    text.orEmpty().split("\n").mapNotNull(::decodeLine).distinctBy { it.id }

private fun decodeLine(line: String): Incident? {
    val fields = line.split(FIELD)
    if (fields.size != FIELDS) return null
    val (id, at, rules, resolution, resolvedAt) = fields
    val shared = fields[FIELDS - 1]
    if (shared != "0" && shared != "1") return null
    val answer = if (resolution.isEmpty()) {
        null
    } else {
        Resolution.entries.firstOrNull { it.name == resolution } ?: return null
    }
    // A resposta e a hora dela andam sempre juntas.
    if ((answer == null) != resolvedAt.isEmpty()) return null
    return Incident(
        id = id.toLongOrNull() ?: return null,
        atMillis = at.toLongOrNull() ?: return null,
        ruleIds = storableRules(rules.split(ITEM)),
        resolution = answer,
        resolvedAtMillis = if (answer == null) null else resolvedAt.toLongOrNull() ?: return null,
        summaryShared = shared == "1",
    )
}
