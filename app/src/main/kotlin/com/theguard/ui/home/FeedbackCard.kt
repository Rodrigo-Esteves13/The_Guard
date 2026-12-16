package com.theguard.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.theguard.R
import com.theguard.collect.Feedback
import com.theguard.ui.analysis.BodyText
import com.theguard.ui.analysis.SectionTitle
import com.theguard.ui.common.BigTonalButton
import com.theguard.ui.common.ContentCard
import com.theguard.ui.common.QuietButton
import com.theguard.ui.common.announced

/**
 * "Ajude-nos a melhorar": pergunta se uma mensagem verificada antes era mesmo uma burla. Não diz
 * o que a app respondeu na altura, para não influenciar a resposta, e os três botões são iguais.
 *
 * @param snippet o início da mensagem, só texto (nada clicável); nulo se não há pergunta. Só
 * aparece quando a pessoa carrega em "Ver a mensagem": outra pessoa pode estar a olhar para o
 * telemóvel, e a mensagem pode ser íntima (por exemplo uma chantagem).
 * @param thanked a pessoa acabou de responder.
 */
@Composable
fun FeedbackCard(snippet: String?, thanked: Boolean, onAnswer: (Feedback) -> Unit) {
    if (snippet != null) {
        // Volta a ficar escondido quando a pergunta passa a ser sobre outra mensagem.
        var showSnippet by rememberSaveable(snippet) { mutableStateOf(false) }
        ContentCard {
            SectionTitle(R.string.feedback_title)
            BodyText(R.string.feedback_intro)
            // A zona já existe antes de o excerto aparecer, para o TalkBack o anunciar. O excerto
            // é curto (SNIPPET_CHARS): vai inteiro, mesmo com a letra grande.
            Column(modifier = Modifier.announced()) {
                if (showSnippet) {
                    Text(
                        text = stringResource(R.string.feedback_quote, snippet),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!showSnippet) {
                QuietButton(R.string.feedback_show, onClick = { showSnippet = true })
            }
            SectionTitle(R.string.feedback_question)
            BigTonalButton(R.string.feedback_scam, onClick = { onAnswer(Feedback.SCAM) })
            BigTonalButton(R.string.feedback_not_scam, onClick = { onAnswer(Feedback.NOT_SCAM) })
            BigTonalButton(R.string.feedback_unsure, onClick = { onAnswer(Feedback.UNSURE) })
        }
    }
    // Também está sempre no ecrã: o "Obrigado" substitui o botão carregado e tem de ser anunciado.
    Column(modifier = Modifier.announced()) {
        if (snippet == null && thanked) {
            ContentCard {
                BodyText(R.string.feedback_thanks)
            }
        }
    }
}
