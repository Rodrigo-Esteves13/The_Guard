package com.theguard.ui.family

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.theguard.R
import com.theguard.family.CallProblem
import com.theguard.family.PickPhoneNumber
import com.theguard.family.PreferencesRelativeStore
import com.theguard.family.dialContact
import com.theguard.family.openContacts
import com.theguard.family.openDialer
import com.theguard.family.readPhoneNumber
import com.theguard.family.startFamilyCall
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ButtonMinHeight
import com.theguard.ui.common.announced
import com.theguard.ui.common.hasRoomForDecoration
import com.theguard.ui.common.rememberPressFeedback

private val Spacing = 8.dp
private val RelativeButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
private val RelativeButtonBorder = 2.dp
private val RelativeIconSize = 30.dp
private val RelativeIconSpacing = 12.dp

// Preso no fundo do ecrã, um nome muito comprido não pode tapar o resultado.
private const val COMPACT_NAME_LINES = 2

/**
 * Botão para ligar a um familiar.
 *
 * Com um familiar guardado nas Definições, "Ligar a {nome}" abre o marcador com um só toque.
 * Sem ele, a pessoa escolhe na lista de contactos do telemóvel. O contacto escolhido aqui nunca
 * fica guardado.
 *
 * @param compact só o botão principal e, se houver, o erro: para ficar preso no fundo do ecrã.
 */
@Composable
fun CallFamilyButton(modifier: Modifier = Modifier, compact: Boolean = false) {
    val context = LocalContext.current
    val store = remember { PreferencesRelativeStore(context) }
    var relative by remember { mutableStateOf(store.load()) }
    // O familiar pode ter sido trocado ou apagado noutra janela da app.
    LifecycleEventEffect(Lifecycle.Event.ON_START) { relative = store.load() }
    var problem by rememberSaveable { mutableStateOf<CallProblem?>(null) }
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        // Nulo: voltou atrás sem escolher.
        if (contact != null) {
            problem = dialContact(readPhoneNumber(context, contact)) { openDialer(context, it) }
        }
    }

    fun chooseSomeone() {
        problem = startFamilyCall(picker::openContacts) { openDialer(context, it) }
    }

    val saved = relative
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing)) {
        Column {
            if (saved == null) {
                BigTonalButton(
                    text = R.string.call_family,
                    onClick = ::chooseSomeone,
                    icon = R.drawable.ic_phone,
                )
            } else {
                RelativeButton(
                    name = saved.name,
                    maxLines = if (compact) COMPACT_NAME_LINES else Int.MAX_VALUE,
                    onClick = {
                        problem = dialContact(saved.number) { openDialer(context, it) }
                    },
                )
            }
            // Junto ao botão: por baixo do aviso podia ficar fora do ecrã.
            Column(modifier = Modifier.announced()) {
                problem?.let { current ->
                    val text = when (current) {
                        CallProblem.NO_NUMBER -> R.string.call_problem_no_number
                        CallProblem.NO_PHONE_APP -> R.string.call_problem_no_phone
                    }
                    Text(
                        text = stringResource(text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = Spacing),
                    )
                }
            }
        }
        if (!compact) {
            if (saved != null) {
                BigTonalButton(text = R.string.call_other, onClick = ::chooseSomeone)
            }
            Text(
                text = stringResource(R.string.call_family_hint),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (saved == null) {
                Text(
                    text = stringResource(R.string.call_family_setup_hint),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

/**
 * "Ligar a {nome}". Tem o aspeto de um [BigTonalButton], que não serve aqui porque só aceita um
 * texto fixo e este leva o nome.
 */
@Composable
private fun RelativeButton(name: String, maxLines: Int, onClick: () -> Unit) {
    val press = rememberPressFeedback()
    FilledTonalButton(
        onClick = onClick,
        border = BorderStroke(RelativeButtonBorder, MaterialTheme.colorScheme.outline),
        interactionSource = press.source,
        contentPadding = RelativeButtonPadding,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ButtonMinHeight)
            .then(press.modifier),
    ) {
        // Com a letra muito grande, o desenho tirava espaço ao nome.
        if (hasRoomForDecoration()) {
            Icon(
                painter = painterResource(R.drawable.ic_phone),
                contentDescription = null,
                modifier = Modifier.size(RelativeIconSize),
            )
            Spacer(Modifier.width(RelativeIconSpacing))
        }
        Text(
            text = stringResource(R.string.call_relative, name),
            style = MaterialTheme.typography.titleMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
