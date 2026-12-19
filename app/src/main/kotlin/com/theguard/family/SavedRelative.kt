package com.theguard.family

import android.content.Context

private const val FILE_NAME = "saved_relative"
private const val KEY_NAME = "name"
private const val KEY_NUMBER = "number"

/** O familiar escolhido nas Definições, a quem se liga com um só toque. */
data class SavedRelative(val name: String, val number: String)

/** O que a aplicação de contactos disse sobre o contacto escolhido. Qualquer parte pode faltar. */
data class PickedContact(val name: String?, val number: String?)

/** Onde fica o familiar guardado. Na app são as preferências; nos testes é uma imitação. */
interface RelativeStore {
    /** O familiar guardado, ou nulo se não houver. */
    fun load(): SavedRelative?

    /** Guarda o familiar. Se já havia um, é trocado. */
    fun save(relative: SavedRelative)

    fun forget()
}

/** Um familiar só serve se tiver número. Sem nome, o botão mostra o número. */
fun relativeOf(name: String?, number: String?): SavedRelative? {
    val dialable = dialableNumber(number) ?: return null
    val shownName = name?.trim()?.takeIf { it.isNotEmpty() } ?: dialable
    return SavedRelative(shownName, dialable)
}

/**
 * Guarda o contacto escolhido nas Definições. É o único sítio que guarda um familiar: quem a
 * pessoa escolhe para ligar no momento de aflição não fica guardado, porque pode ser o burlão.
 *
 * Um contacto sem número não é guardado, e o familiar que lá estava mantém-se.
 */
fun saveRelative(contact: PickedContact?, store: RelativeStore): CallProblem? {
    val relative = relativeOf(contact?.name, contact?.number) ?: return CallProblem.NO_NUMBER
    store.save(relative)
    return null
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
}
