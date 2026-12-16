package com.theguard.ui.common

/** Quanto tempo, depois de o ecrã mudar, se ignoram os toques no botão que ficou no mesmo sítio. */
internal const val TAP_QUIET_MILLIS = 500L

/**
 * Ignora um segundo toque logo a seguir ao primeiro num botão que não muda de sítio: no guia, o
 * toque a dobrar saltava um passo ou carregava em "Terminar", que apaga o progresso.
 *
 * @param clock o relógio em milissegundos; fica de fora para se poder testar.
 */
class TapGuard(private val clock: () -> Long) {
    private var changedAt: Long? = null

    /** O ecrã mudou: os toques dos próximos [TAP_QUIET_MILLIS] não contam. */
    fun changed() {
        changedAt = clock()
    }

    /** Se este toque conta. Um toque que conta vai mudar o ecrã, por isso começa logo a espera. */
    fun accepts(): Boolean {
        val since = changedAt
        if (since != null && clock() - since < TAP_QUIET_MILLIS) return false
        changed()
        return true
    }
}
