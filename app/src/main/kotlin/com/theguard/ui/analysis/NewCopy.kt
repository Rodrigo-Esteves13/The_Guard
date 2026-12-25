package com.theguard.ui.analysis

import android.content.ClipDescription
import android.content.ClipboardManager
import android.view.ViewTreeObserver.OnWindowFocusChangeListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

private const val ANY_TEXT = "text/*"

/**
 * Há texto copiado depois de a mensagem no ecrã ter sido analisada? Decide só com a descrição da
 * área de transferência: o tipo e a hora da cópia. Sem uma das horas, a resposta é não.
 *
 * @param copiedAt quando se copiou, em milissegundos; zero se o telemóvel não o disser.
 * @param analyzedAt quando se analisou; nulo se não se souber.
 */
internal fun copiedSince(isText: Boolean, copiedAt: Long, analyzedAt: Long?): Boolean =
    analyzedAt != null && isText && copiedAt > analyzedAt

/**
 * [copiedSince] para o que está agora copiado. Nunca lê o conteúdo: isso mostrava o aviso do
 * Android antes de a pessoa pedir alguma coisa.
 *
 * Desde o Android 10 só há acesso com a janela em foco, por isso volta a ver cada vez que a janela
 * o ganha (e não só quando a app regressa). Usa o aviso direto da janela: com a app parada o
 * Compose não recompõe e podia não dar por uma perda e um ganho seguidos.
 */
@Composable
internal fun rememberCopiedSince(analyzedAt: Long?): Boolean {
    val view = LocalView.current
    val context = LocalContext.current
    var newer by remember(analyzedAt) { mutableStateOf(false) }
    DisposableEffect(view, analyzedAt) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        fun look() {
            // Sem foco o Android não dá a descrição: fica o que já se sabia.
            val clip: ClipDescription = clipboard?.primaryClipDescription ?: return
            newer = copiedSince(clip.hasMimeType(ANY_TEXT), clip.timestamp, analyzedAt)
        }
        val listener = OnWindowFocusChangeListener { focused -> if (focused) look() }
        view.viewTreeObserver.addOnWindowFocusChangeListener(listener)
        look()
        onDispose { view.viewTreeObserver.removeOnWindowFocusChangeListener(listener) }
    }
    return newer
}
