package com.theguard.incidents

/**
 * As frases do resumo, já na língua da app, para se testar sem telemóvel.
 *
 * @param intro leva o total e quantos faltam resolver.
 * @param item leva o número, a data e o estado.
 * @param end leva o total, para quem recebe ver se a lista chegou toda.
 */
data class SummaryWords(
    val intro: String,
    val item: String,
    val end: String,
    val pending: String,
    val scam: String,
    val genuine: String,
    val acted: String,
)

/** O estado de um aviso por palavras. */
fun SummaryWords.stateOf(incident: Incident): String = when (incident.resolution) {
    null -> pending
    Resolution.SCAM -> scam
    Resolution.GENUINE -> genuine
    Resolution.ACTED -> acted
}

/** O texto para a família: o total, uma linha numerada por aviso e o total outra vez no fim. */
fun incidentSummary(
    incidents: List<Incident>,
    words: SummaryWords,
    date: (Long) -> String,
): String {
    val total = incidents.size
    val lines = incidents.mapIndexed { index, incident ->
        words.item.format(index + 1, date(incident.atMillis), words.stateOf(incident))
    }
    return listOf(
        words.intro.format(total, incidents.count { it.pending }),
        lines.joinToString("\n"),
        words.end.format(total),
    ).joinToString("\n\n")
}
