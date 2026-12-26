package com.theguard.ui.guide

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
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
import com.theguard.family.INTERNET_SAFE_HELPLINE
import com.theguard.family.ONLINE_COMPLAINT_URL
import com.theguard.family.openDialer
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.announced

private val Spacing = 8.dp

/**
 * Os dois contactos do passo "Faça queixa": marcar a Linha Internet Segura (abre o marcador com
 * o número, nunca faz a chamada) e abrir a Queixa Eletrónica no browser. Os endereços são fixos,
 * da app, nunca de uma mensagem. Se o telemóvel não conseguir, diz o que se passa em vez de
 * fechar a app.
 */
@Composable
fun ReportButtons(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var noBrowser by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing)) {
        HelplineButton()

        BigTonalButton(
            text = R.string.guide_report_online,
            onClick = { noBrowser = !openWebPage(context, ONLINE_COMPLAINT_URL) },
        )
        Hint(R.string.guide_report_online_hint)
        Problem(if (noBrowser) R.string.guide_report_online_problem else null)
    }
}

/** A Linha Internet Segura: o botão, a nota do horário e, se o telemóvel não marcar, o porquê. */
@Composable
fun HelplineButton() {
    val context = LocalContext.current
    var noPhone by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing)) {
        BigTonalButton(
            text = R.string.guide_call_helpline,
            onClick = { noPhone = !openDialer(context, INTERNET_SAFE_HELPLINE) },
            icon = R.drawable.ic_phone,
        )
        Hint(R.string.guide_helpline_hint)
        Problem(if (noPhone) R.string.call_problem_no_phone else null)
    }
}

@Composable
private fun Hint(@StringRes text: Int) {
    Text(text = stringResource(text), style = MaterialTheme.typography.bodyLarge)
}

/** Zona do erro: está sempre no ecrã, para o TalkBack anunciar o erro quando aparece. */
@Composable
private fun Problem(@StringRes text: Int?) {
    Column(modifier = Modifier.announced()) {
        if (text != null) {
            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/** Abre uma página no browser. `false` se não houver browser no telemóvel. */
private fun openWebPage(context: Context, url: String): Boolean =
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }
