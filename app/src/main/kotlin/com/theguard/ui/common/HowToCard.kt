package com.theguard.ui.common

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.theguard.R

private val FirstSteps = listOf(
    R.string.howto_step_1,
    R.string.howto_step_2,
    R.string.howto_step_3,
)

/**
 * Como trazer a mensagem para a app, no início e em "Isto é burla?". Copiar existe sempre;
 * partilhar diz-se com "se", porque nem todas as apps de mensagens oferecem "Partilhar" para texto.
 *
 * @param lastStep o último passo, que diz o nome do botão do ecrã onde a ajuda está.
 */
@Composable
fun HowToCard(@StringRes lastStep: Int) {
    ContentCard(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = stringResource(R.string.howto_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        (FirstSteps + lastStep).forEach { step ->
            Text(text = stringResource(step), style = MaterialTheme.typography.bodyLarge)
        }
        Text(
            text = stringResource(R.string.howto_share),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
