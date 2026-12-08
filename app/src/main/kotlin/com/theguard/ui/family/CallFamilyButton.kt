package com.theguard.ui.family

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.theguard.R
import com.theguard.family.CallProblem
import com.theguard.family.PickPhoneNumber
import com.theguard.family.dialContact
import com.theguard.family.openDialer
import com.theguard.family.readPhoneNumber
import com.theguard.family.startFamilyCall
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.announced

private val Spacing = 8.dp

/**
 * Botão "Ligar a um familiar" com o aviso por baixo. A app não guarda contactos: a pessoa
 * escolhe na lista do telemóvel e o marcador abre com esse número.
 */
@Composable
fun CallFamilyButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var problem by rememberSaveable { mutableStateOf<CallProblem?>(null) }
    val picker = rememberLauncherForActivityResult(PickPhoneNumber()) { contact ->
        // Nulo: voltou atrás sem escolher.
        if (contact != null) {
            problem = dialContact(readPhoneNumber(context, contact)) { openDialer(context, it) }
        }
    }

    fun openContacts(): Boolean =
        try {
            picker.launch(Unit)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: SecurityException) {
            // Por exemplo, um perfil de trabalho que não deixa abrir os contactos.
            false
        }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing)) {
        Column {
            BigTonalButton(
                text = R.string.call_family,
                onClick = {
                    problem = startFamilyCall(::openContacts) { openDialer(context, it) }
                },
                icon = R.drawable.ic_phone,
            )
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
        Text(
            text = stringResource(R.string.call_family_hint),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
