package com.theguard.ui.analysis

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
import com.theguard.core.detect.Analysis
import com.theguard.share.messageForSharing
import com.theguard.share.openShareSheet
import com.theguard.share.sharedText
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.announced

private val ProblemSpacing = 8.dp

/**
 * "Enviar a um familiar": abre a folha "Partilhar" do Android com o pedido de ajuda, o que a app
 * disse e a mensagem sem links nem códigos. A pessoa escolhe a quem e por onde; a app não envia nada
 * sozinha.
 *
 * @param result o resultado no ecrã; o título dele é o que se diz ao familiar.
 * @param message a mensagem analisada, tal como está no campo.
 */
@Composable
internal fun ShareResultButton(result: Analysis, message: String) {
    val context = LocalContext.current
    // Um resultado novo começa sem o aviso do anterior.
    var failed by rememberSaveable(result) { mutableStateOf(false) }
    val title = stringResource(resultTitle(result))
    // Sem alerta, o título sozinho podia ler-se como uma boa notícia do outro lado: vai também o
    // aviso de que pode ser burla na mesma.
    val said = if (result is Analysis.NoAlert && showsNoAlertNow(result)) {
        joinForSpeech(listOf(title, stringResource(R.string.result_no_alert_now)))
    } else {
        title
    }
    val text = sharedText(
        intro = stringResource(R.string.share_intro),
        verdict = stringResource(R.string.share_verdict, said),
        message = stringResource(
            R.string.share_message,
            messageForSharing(
                message,
                linkRemoved = stringResource(R.string.share_link_removed),
                codeRemoved = stringResource(R.string.share_code_removed),
            ),
        ),
    )
    Column {
        BigTonalButton(
            text = R.string.result_share,
            onClick = { failed = !openShareSheet(context, text) },
            icon = R.drawable.ic_family,
        )
        // Junto ao botão, e anunciado: carregar e nada acontecer deixava a pessoa sem saber
        // porquê.
        Column(modifier = Modifier.announced()) {
            if (failed) {
                Text(
                    text = stringResource(R.string.share_problem),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = ProblemSpacing),
                )
            }
        }
    }
}
