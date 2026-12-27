package com.theguard.ui.family

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.family.PickPhoneNumber
import com.theguard.family.openContacts
import kotlinx.coroutines.delay

// Se os contactos não abrirem nem derem erro, o botão volta ao normal passado este tempo.
private const val OPENING_LIMIT_MILLIS = 5_000L

/**
 * Abre a lista de contactos do telemóvel. Num telemóvel lento demora uns segundos: enquanto
 * [opening] é verdadeiro, o botão diz "A abrir os contactos" e carregar outra vez não faz nada.
 */
@Stable
internal class ContactPicker(private val launcher: ActivityResultLauncher<Unit>) {
    var opening by mutableStateOf(false)
        internal set

    /** `false` se o telemóvel não conseguiu abrir os contactos. */
    fun open(): Boolean {
        if (opening) return true
        opening = launcher.openContacts()
        return opening
    }
}

/** @param onPicked recebe o contacto escolhido; nulo se a pessoa voltou atrás sem escolher. */
@Composable
internal fun rememberContactPicker(onPicked: (Uri?) -> Unit): ContactPicker {
    val launcher = rememberLauncherForActivityResult(PickPhoneNumber(), onPicked)
    val picker = remember(launcher) { ContactPicker(launcher) }
    // Os contactos já se veem, ou a pessoa voltou deles.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { picker.opening = false }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { picker.opening = false }
    LaunchedEffect(picker.opening) {
        if (picker.opening) {
            delay(OPENING_LIMIT_MILLIS)
            picker.opening = false
        }
    }
    return picker
}
