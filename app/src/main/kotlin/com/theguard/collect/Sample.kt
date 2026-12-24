package com.theguard.collect

/** O que a pessoa respondeu a "podemos guardar as mensagens?". Sem resposta é nulo. */
enum class Consent {
    YES,
    NO,
}

/** O que a pessoa disse mais tarde sobre uma mensagem. [code] é o que fica na base de dados. */
enum class Feedback(val code: String) {
    SCAM("scam"),
    NOT_SCAM("not_scam"),
    UNSURE("unsure"),
}

/**
 * O que vai para a base de dados por cada mensagem verificada, e mais nada: sem campos com o
 * nome ou o número da pessoa, sem identificador da pessoa nem do telemóvel.
 *
 * @property text a mensagem já sem emails, ligações, contas e números.
 * @property alert se a app deu alerta.
 * @property rules os identificadores das regras que a app encontrou.
 */
data class Sample(
    val text: String,
    val alert: Boolean,
    val rules: List<String>,
    val hasLink: Boolean,
)

/**
 * O que o telemóvel lembra de uma mensagem enviada: o suficiente para a apagar ou para perguntar
 * por ela.
 *
 * @property id o nome do documento na base de dados. Só este telemóvel o sabe.
 * @property fingerprint para não enviar a mesma mensagem duas vezes.
 * @property snippet o início da mensagem, para a pergunta. Nulo depois de respondida ou de passar
 * o prazo.
 */
data class SentSample(
    val id: String,
    val fingerprint: Int,
    val sentAtMillis: Long,
    val snippet: String?,
)
