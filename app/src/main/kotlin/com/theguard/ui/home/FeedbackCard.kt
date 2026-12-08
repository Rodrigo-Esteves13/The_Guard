package com.theguard.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.theguard.R
import com.theguard.collect.Feedback
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard

private const val SNIPPET_MAX_LINES = 4

/**
 * "Ajude-nos a melhorar": pergunta se uma mensagem verificada antes era mesmo uma burla. Não diz
 * o que a app respondeu na altura, para não influenciar a resposta, e os três botões são iguais.
 *
 * @param snippet o início da mensagem, só texto (nada clicável); nulo se não há pergunta.
 * @param thanked a pessoa acabou de responder.
 */
@Composable
fun FeedbackCard(snippet: String?, thanked: Boolean, onAnswer: (Feedback) -> Unit) {
    if (snippet != null) {
        ContentCard {
            SectionTitle(R.string.feedback_title)
            BodyText(R.string.feedback_intro)
            Text(
                text = stringResource(R.string.feedback_quote, snippet),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = SNIPPET_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
            SectionTitle(R.string.feedback_question)
            BigTonalButton(R.string.feedback_scam, onClick = { onAnswer(Feedback.SCAM) })
            BigTonalButton(R.string.feedback_not_scam, onClick = { onAnswer(Feedback.NOT_SCAM) })
            BigTonalButton(R.string.feedback_unsure, onClick = { onAnswer(Feedback.UNSURE) })
        }
    } else if (thanked) {
        ContentCard {
            BodyText(R.string.feedback_thanks)
        }
    }
}
