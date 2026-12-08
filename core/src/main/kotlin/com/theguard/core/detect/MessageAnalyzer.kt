package com.theguard.core.detect

import com.theguard.core.text.LanguageHint
import com.theguard.core.text.Links
import com.theguard.core.text.TextPreparer

/**
 * Ponto de entrada da análise: recebe o texto tal como foi colado ou partilhado.
 *
 * Trata aqui, uma vez só, os casos limite (vazia, só emoji, muito longa, outra língua).
 * Depois entrega o texto preparado ao [detector], que pode ser o das regras ou o Naive Bayes.
 */
class MessageAnalyzer(private val detector: Detector) {

    fun analyze(raw: String): Analysis {
        if (raw.isBlank()) return Analysis.Unreadable(UnreadableReason.EMPTY)

        val text = TextPreparer.prepare(raw)
        if (!text.hasLetters) {
            // Numa mensagem cortada pode haver palavras mais à frente: não dizer "só emoji".
            val reason =
                if (text.truncated) UnreadableReason.TOO_LONG else UnreadableReason.NO_WORDS
            return Analysis.Unreadable(reason)
        }

        val notes = buildSet {
            if (text.truncated) add(InputNote.TRUNCATED)
            if (LanguageHint.looksNotPortuguese(text.words)) add(InputNote.MAYBE_NOT_PORTUGUESE)
            if (Links.present(text.normalized)) add(InputNote.HAS_LINK)
        }

        val detection = detector.detect(text)
        return if (detection.isScam) {
            Analysis.Alert(detection.signals, notes)
        } else {
            Analysis.NoAlert(detection.signals, notes)
        }
    }
}
