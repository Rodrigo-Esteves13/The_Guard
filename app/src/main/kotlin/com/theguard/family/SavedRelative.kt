package com.theguard.family

import android.content.Context

private const val FILE_NAME = "saved_relative"
private const val KEY_NAME = "name"
private const val KEY_NUMBER = "number"
private const val KEY_SECOND_NAME = "second_name"
private const val KEY_SECOND_NUMBER = "second_number"

// Um número português pode vir com o indicativo (+351 ou 00351) ou sem ele: é a mesma pessoa.
private const val PT_PREFIX = "351"
private const val PT_INTERNATIONAL_PREFIX = "00351"
private const val PT_NUMBER_LENGTH = 9

/** O familiar escolhido nas Definições, a quem se liga sem o procurar nos contactos. */
data class SavedRelative(val name: String, val number: String)

/** O que a aplicação de contactos disse sobre o contacto escolhido. Qualquer parte pode faltar. */
data class PickedContact(val name: String?, val number: String?)

/**
 * Onde ficam as pessoas guardadas. Na app são as preferências; nos testes é uma imitação.
 *
 * Há uma primeira pessoa e, se a primeira existir, uma segunda, opcional, para quando a primeira
 * não atende. A segunda nunca existe sem a primeira.
 */
interface RelativeStore {
    /** O familiar guardado (a primeira pessoa), ou nulo se não houver. */
    fun load(): SavedRelative?

    /** Guarda o familiar. Se já havia um, é trocado. */
    fun save(relative: SavedRelative)

    /** Apaga tudo: a primeira e a segunda pessoa. Para apagar só a primeira, ver [forgetFirst]. */
    fun forget()

    /** A segunda pessoa, ou nulo se não houver ou se não houver primeira. */
    fun loadSecond(): SavedRelative?

    /** Guarda a segunda pessoa. Se já havia uma, é trocada. */
    fun saveSecond(relative: SavedRelative)

    fun forgetSecond()
}

/** Um familiar só serve se tiver número. Sem nome, o botão mostra o número. */
fun relativeOf(name: String?, number: String?): SavedRelative? {
    val dialable = dialableNumber(number) ?: return null
    val shownName = name?.trim()?.takeIf { it.isNotEmpty() } ?: dialable
    return SavedRelative(shownName, dialable)
}

/**
 * O número só com algarismos e sem o indicativo português, para saber se duas pessoas guardadas
 * têm o mesmo número ("+351 910 000 000", "910000000" e "910-000-000" são o mesmo).
 */
fun comparableNumber(number: String): String {
    val digits = number.filter { it in '0'..'9' }
    return when {
        digits.startsWith(PT_INTERNATIONAL_PREFIX) &&
            digits.length == PT_INTERNATIONAL_PREFIX.length + PT_NUMBER_LENGTH ->
            digits.removePrefix(PT_INTERNATIONAL_PREFIX)
        digits.startsWith(PT_PREFIX) && digits.length == PT_PREFIX.length + PT_NUMBER_LENGTH ->
            digits.removePrefix(PT_PREFIX)
        else -> digits
    }
}

/** A mesma pessoa duas vezes: o mesmo número, já limpo. */
fun sameNumber(a: SavedRelative, b: SavedRelative): Boolean =
    comparableNumber(a.number) == comparableNumber(b.number)

/**
 * Guarda o contacto escolhido nas Definições. É o único sítio que guarda um familiar: quem a
 * pessoa escolhe para ligar no momento de aflição não fica guardado, porque pode ser o burlão.
 *
 * Um contacto sem número não é guardado, e o familiar que lá estava mantém-se. O mesmo se o
 * número já for o da segunda pessoa.
 */
fun saveRelative(contact: PickedContact?, store: RelativeStore): CallProblem? {
    val relative = relativeOf(contact?.name, contact?.number) ?: return CallProblem.NO_NUMBER
    val second = store.loadSecond()
    if (second != null && sameNumber(relative, second)) return CallProblem.SAME_PERSON
    store.save(relative)
    return null
}

/**
 * Guarda a segunda pessoa, com as mesmas regras da primeira. Sem primeira pessoa não há segunda
 * (o ecrã nem a oferece), e a mesma pessoa não pode estar guardada duas vezes.
 */
fun saveSecondRelative(contact: PickedContact?, store: RelativeStore): CallProblem? {
    val relative = relativeOf(contact?.name, contact?.number) ?: return CallProblem.NO_NUMBER
    val first = store.load() ?: return CallProblem.NO_NUMBER
    if (sameNumber(relative, first)) return CallProblem.SAME_PERSON
    store.saveSecond(relative)
    return null
}

/**
 * Apaga a primeira pessoa. Com uma segunda guardada, a segunda passa a primeira: a pessoa nunca
 * fica sem ninguém por engano. Sem segunda, apaga tudo.
 */
fun forgetFirst(store: RelativeStore) {
    val second = store.loadSecond()
    if (second == null) {
        store.forget()
    } else {
        store.save(second)
        store.forgetSecond()
    }
}

/**
 * Começa a troca do familiar nas Definições. Com um familiar já guardado, primeiro pergunta
 * ([confirm]), como se faz antes de o apagar; sem ele, vai direto à lista de contactos ([pick]).
 */
fun startChange(saved: SavedRelative?, confirm: () -> Unit, pick: () -> Unit) {
    if (saved != null) confirm() else pick()
}

/**
 * Guarda nas preferências da app. Fica só no telemóvel: as cópias de segurança estão desligadas
 * no manifesto e em data_extraction_rules.xml.
 */
class PreferencesRelativeStore(context: Context) : RelativeStore {
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load(): SavedRelative? = relativeOf(
        preferences.getString(KEY_NAME, null),
        preferences.getString(KEY_NUMBER, null),
    )

    override fun save(relative: SavedRelative) {
        preferences.edit()
            .putString(KEY_NAME, relative.name)
            .putString(KEY_NUMBER, relative.number)
            .apply()
    }

    override fun forget() {
        preferences.edit().clear().apply()
    }

    // Sem primeira pessoa não há segunda: assim uma chave perdida nunca mostra uma segunda sozinha.
    override fun loadSecond(): SavedRelative? =
        if (load() == null) {
            null
        } else {
            relativeOf(
                preferences.getString(KEY_SECOND_NAME, null),
                preferences.getString(KEY_SECOND_NUMBER, null),
            )
        }

    override fun saveSecond(relative: SavedRelative) {
        preferences.edit()
            .putString(KEY_SECOND_NAME, relative.name)
            .putString(KEY_SECOND_NUMBER, relative.number)
            .apply()
    }

    override fun forgetSecond() {
        preferences.edit().remove(KEY_SECOND_NAME).remove(KEY_SECOND_NUMBER).apply()
    }
}
