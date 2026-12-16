package com.theguard.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.theguard.R

/**
 * Aviso de que há uma aplicação de controlo à distância instalada (AnyDesk, TeamViewer...). Vai
 * no início e no resultado de uma mensagem que fala nisso: quem está a ser controlado nesse
 * momento tem de o ver logo, e não só a meio do guia "Já caí numa burla".
 *
 * @param apps os nomes das aplicações encontradas. Vazia: não desenha nada, porque não encontrar
 * nenhuma não quer dizer que esteja tudo bem.
 * @param ownBlock o TalkBack lê o aviso de uma vez, como um bloco à parte. Falso dentro do
 * resultado: aí faz parte do que é anunciado quando o resultado aparece.
 */
@Composable
fun RemoteAppsWarning(apps: List<String>, ownBlock: Boolean = true) {
    if (apps.isEmpty()) return
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (ownBlock) Modifier.semantics(mergeDescendants = true) {} else Modifier),
    ) {
        Column(
            modifier = Modifier.padding(CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(ItemSpacing),
        ) {
            Text(
                text = stringResource(R.string.remote_warning_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = pluralStringResource(
                    R.plurals.guide_remote_body,
                    apps.size,
                    apps.joinToString(),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
