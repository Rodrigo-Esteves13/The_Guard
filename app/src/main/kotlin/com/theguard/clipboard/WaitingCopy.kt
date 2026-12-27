package com.theguard.clipboard

import android.view.ViewTreeObserver.OnWindowFocusChangeListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView

/** O que está copiado e ainda não foi verificado. Decide o que o início mostra. */
enum class WaitingCopy {
    /** Nada, uma imagem, ou uma mensagem que a app já verificou: o início ensina a copiar. */
    NONE,

    /** Texto copiado há pouco: é quase de certeza a mensagem. */
    JUST_COPIED,

    /** Uma cópia antiga, sem hora ou marcada como senha: pode não ser a mensagem, e pergunta-se. */
    DOUBTFUL,
}

/**
 * Decide só com a descrição da cópia, sem a ler.
 *
 * @param copiedAt quando se copiou, em milissegundos; zero se o telemóvel não o disser. Sem hora
 * não se sabe se já foi verificada: continua à espera.
 * @param checkedAt a hora da última cópia verificada; zero se ainda não houve nenhuma.
 */
internal fun waitingCopy(
    isText: Boolean,
    sensitive: Boolean,
    copiedAt: Long,
    checkedAt: Long,
    now: Long,
): WaitingCopy = when {
    !isText -> WaitingCopy.NONE
    copiedAt > 0 && copiedAt == checkedAt -> WaitingCopy.NONE
    !sensitive && now - copiedAt in 0..FRESH_COPY_MILLIS -> WaitingCopy.JUST_COPIED
    else -> WaitingCopy.DOUBTFUL
}

/**
 * [FreshCopy.waiting] para o ecrã, visto outra vez sempre que a janela ganha o foco: a pessoa foi
 * copiar e voltou. Nulo enquanto não se sabe, porque sem foco o Android não o diz.
 */
@Composable
internal fun rememberWaitingCopy(copies: FreshCopy): WaitingCopy? {
    val view = LocalView.current
    var waiting by remember(copies) { mutableStateOf<WaitingCopy?>(null) }
    DisposableEffect(view, copies) {
        fun look(focused: Boolean) {
            if (focused) waiting = copies.waiting()
        }
        val listener = OnWindowFocusChangeListener(::look)
        view.viewTreeObserver.addOnWindowFocusChangeListener(listener)
        look(view.hasWindowFocus())
        onDispose { view.viewTreeObserver.removeOnWindowFocusChangeListener(listener) }
    }
    return waiting
}
