package com.theguard.training

import androidx.annotation.StringRes
import com.theguard.R

/**
 * Uma mensagem do modo treino.
 *
 * @property code o código da mensagem em `data/desenvolvimento/`, de onde foi copiada.
 * @property message a mensagem (no `strings.xml`, com a tradução em inglês).
 * @property isScam se é uma burla, conforme a etiqueta dos dados.
 * @property sign o sinal a reparar.
 * @property action o que fazer.
 */
data class TrainingMessage(
    val code: String,
    @StringRes val message: Int,
    val isScam: Boolean,
    @StringRes val sign: Int,
    @StringRes val action: Int,
)

/** As seis mensagens, sempre pela mesma ordem: quatro burlas e duas verdadeiras, misturadas. */
object Training {
    val messages: List<TrainingMessage> = listOf(
        TrainingMessage(
            code = "A0-002",
            message = R.string.training_family_message,
            isScam = true,
            sign = R.string.training_family_sign,
            action = R.string.training_family_action,
        ),
        TrainingMessage(
            code = "A0-105",
            message = R.string.training_car_message,
            isScam = false,
            sign = R.string.training_car_sign,
            action = R.string.training_car_action,
        ),
        TrainingMessage(
            code = "A0-088",
            message = R.string.training_code_message,
            isScam = true,
            sign = R.string.training_code_sign,
            action = R.string.training_code_action,
        ),
        TrainingMessage(
            code = "A0-030",
            message = R.string.training_delivery_message,
            isScam = true,
            sign = R.string.training_delivery_sign,
            action = R.string.training_delivery_action,
        ),
        TrainingMessage(
            code = "A0-167",
            message = R.string.training_pharmacy_message,
            isScam = false,
            sign = R.string.training_pharmacy_sign,
            action = R.string.training_pharmacy_action,
        ),
        TrainingMessage(
            code = "A0-092",
            message = R.string.training_love_message,
            isScam = true,
            sign = R.string.training_love_sign,
            action = R.string.training_love_action,
        ),
    )
}
