package com.theguard.scams

import androidx.annotation.StringRes
import com.theguard.R

/**
 * Um tipo de burla por mensagem comum em Portugal, para a lista "Burlas que andam por aí". Todos
 * os textos estão no `strings.xml` (português e inglês). O exemplo é inventado: não tem números,
 * nomes nem endereços reais.
 *
 * @property id nome curto e único, só para saber que cartão está aberto.
 * @property name nome simples do tipo de burla.
 * @property appears como costuma aparecer, em uma ou duas frases.
 * @property example uma mensagem de exemplo, inventada.
 * @property sign o sinal para desconfiar.
 * @property action o que fazer: parar e confirmar por outro canal.
 */
data class KnownScam(
    val id: String,
    @StringRes val name: Int,
    @StringRes val appears: Int,
    @StringRes val example: Int,
    @StringRes val sign: Int,
    @StringRes val action: Int,
)

/** A lista fixa do ecrã: não vem da internet nem muda sem uma nova versão da app. */
object KnownScams {
    val all: List<KnownScam> = listOf(
        KnownScam(
            id = "family",
            name = R.string.scam_family_name,
            appears = R.string.scam_family_appears,
            example = R.string.scam_family_example,
            sign = R.string.scam_family_sign,
            action = R.string.scam_family_action,
        ),
        KnownScam(
            id = "mbway",
            name = R.string.scam_mbway_name,
            appears = R.string.scam_mbway_appears,
            example = R.string.scam_mbway_example,
            sign = R.string.scam_mbway_sign,
            action = R.string.scam_mbway_action,
        ),
        KnownScam(
            id = "parcel",
            name = R.string.scam_parcel_name,
            appears = R.string.scam_parcel_appears,
            example = R.string.scam_parcel_example,
            sign = R.string.scam_parcel_sign,
            action = R.string.scam_parcel_action,
        ),
        KnownScam(
            id = "bank",
            name = R.string.scam_bank_name,
            appears = R.string.scam_bank_appears,
            example = R.string.scam_bank_example,
            sign = R.string.scam_bank_sign,
            action = R.string.scam_bank_action,
        ),
        KnownScam(
            id = "refund",
            name = R.string.scam_refund_name,
            appears = R.string.scam_refund_appears,
            example = R.string.scam_refund_example,
            sign = R.string.scam_refund_sign,
            action = R.string.scam_refund_action,
        ),
        KnownScam(
            id = "bill",
            name = R.string.scam_bill_name,
            appears = R.string.scam_bill_appears,
            example = R.string.scam_bill_example,
            sign = R.string.scam_bill_sign,
            action = R.string.scam_bill_action,
        ),
        KnownScam(
            id = "remote",
            name = R.string.scam_remote_name,
            appears = R.string.scam_remote_appears,
            example = R.string.scam_remote_example,
            sign = R.string.scam_remote_sign,
            action = R.string.scam_remote_action,
        ),
        KnownScam(
            id = "invest",
            name = R.string.scam_invest_name,
            appears = R.string.scam_invest_appears,
            example = R.string.scam_invest_example,
            sign = R.string.scam_invest_sign,
            action = R.string.scam_invest_action,
        ),
    )
}
