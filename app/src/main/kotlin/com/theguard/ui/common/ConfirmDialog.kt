package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.theguard.R

private val DialogPadding = 24.dp

/**
 * Pergunta antes de apagar alguma coisa, para um toque sem querer não a perder. O botão a cheio é
 * o que não apaga nada.
 *
 * A pergunta e os dois botões deslocam juntos: com a letra muito grande ou o telemóvel deitado, o
 * segundo botão ficava cortado.
 */
@Composable
fun ConfirmDialog(
    @StringRes question: Int,
    @StringRes confirm: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Uma janela nova volta à letra do telemóvel: leva a da app.
    val density = LocalDensity.current
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalDensity provides density) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(DialogPadding),
                    verticalArrangement = Arrangement.spacedBy(ItemSpacing),
                ) {
                    Text(text = stringResource(question), style = MaterialTheme.typography.titleLarge)
                    BigButton(R.string.confirm_no, onClick = onDismiss)
                    BigTonalButton(
                        confirm,
                        onClick = {
                            onDismiss()
                            onConfirm()
                        },
                    )
                }
            }
        }
    }
}
