package com.theguard.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.theguard.family.openDialer
import com.theguard.ui.common.BigButton
import com.theguard.ui.common.announced

private val Spacing = 8.dp

/**
 * "Ligar ao banco", no passo do banco. Abre o marcador vazio (nunca faz a chamada): a pessoa
 * marca o número do verso do cartão, porque a app não sabe qual é o banco dela. Sem telefone no
 * aparelho, diz o que fazer em vez de fechar a app.
 */
@Composable
fun CallBankButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var noPhone by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing)) {
        BigButton(
            text = R.string.guide_call_bank,
            onClick = { noPhone = !openDialer(context, null) },
            icon = R.drawable.ic_phone,
        )
        Text(
            text = stringResource(R.string.guide_call_bank_hint),
            style = MaterialTheme.typography.bodyLarge,
        )
        Column(modifier = Modifier.announced()) {
            if (noPhone) {
                Text(
                    text = stringResource(R.string.call_problem_no_phone),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
