package com.theguard.family

/** Porque é que não se conseguiu abrir o telefone. */
enum class CallProblem {
    /** O contacto escolhido não tem número. */
    NO_NUMBER,

    /** Não há aplicação de telefone. */
    NO_PHONE_APP,

    /** O número escolhido já está guardado (a primeira e a segunda pessoa não podem ser a mesma). */
    SAME_PERSON,
}

/**
 * "Ligar a um familiar": abre os contactos para a pessoa escolher. Sem aplicação de contactos,
 * abre o telefone para marcar à mão.
 *
 * @param openContacts abre a lista de contactos; `false` se não conseguiu.
 * @param openDialer abre o marcador, com ou sem número; `false` se não conseguiu.
 */
fun startFamilyCall(
    openContacts: () -> Boolean,
    openDialer: (String?) -> Boolean,
): CallProblem? =
    if (openContacts() || openDialer(null)) null else CallProblem.NO_PHONE_APP

/** O número pronto a marcar, ou nulo se o texto não tem nenhum algarismo. */
fun dialableNumber(number: String?): String? =
    number?.trim()?.takeIf { text -> text.any { it.isDigit() } }

/** Abre o marcador com o número do contacto escolhido. A chamada é a pessoa que a faz. */
fun dialContact(number: String?, openDialer: (String?) -> Boolean): CallProblem? {
    val dialable = dialableNumber(number) ?: return CallProblem.NO_NUMBER
    return if (openDialer(dialable)) null else CallProblem.NO_PHONE_APP
}
