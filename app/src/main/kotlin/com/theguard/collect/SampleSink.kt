package com.theguard.collect

/**
 * Para onde vão as mensagens. Nenhuma função espera pela internet: o que não puder ser enviado
 * já, fica guardado e segue mais tarde.
 */
interface SampleSink {
    /** Falso quando a app foi compilada sem base de dados: então não pergunta nem envia nada. */
    val available: Boolean

    /** Envia uma mensagem e devolve o nome com que ficou. */
    fun send(sample: Sample): String

    fun answer(id: String, feedback: Feedback)

    fun delete(id: String)

    /** Retoma os envios que ficaram por fazer sem internet. */
    fun resume()
}

/** Sem ficheiro de configuração do Firebase: não faz nada. */
object NoDatabase : SampleSink {
    override val available = false

    override fun send(sample: Sample): String = ""

    override fun answer(id: String, feedback: Feedback) = Unit

    override fun delete(id: String) = Unit

    override fun resume() = Unit
}
