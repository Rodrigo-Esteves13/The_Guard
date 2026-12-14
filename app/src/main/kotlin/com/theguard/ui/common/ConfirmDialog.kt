package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.theguard.R

/**
 * Pergunta antes de apagar alguma coisa, para um toque sem querer não a perder. O botão a cheio é
 * o que não apaga nada.
 */
@Composable
fun ConfirmDialog(
    @StringRes question: Int,
    @StringRes confirm: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(text = stringResource(question), style = MaterialTheme.typography.titleLarge)
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(ItemSpacing)) {
                BigButton(R.string.confirm_no, onClick = onDismiss)
                BigTonalButton(
                    confirm,
                    onClick = {
                        onDismiss()
                        onConfirm()
                    },
                )
            }
        },
    )
}
