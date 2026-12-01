package com.theguard.core.rules

import com.theguard.core.rules.Matcher.AllOf
import com.theguard.core.rules.Matcher.AnyOf
import com.theguard.core.rules.Matcher.AnyPhrase
import com.theguard.core.rules.Matcher.Pattern

// Conselho repetido em várias regras.
private const val CONFIRM_ELSEWHERE =
    "Confirme ligando para o número que está no seu cartão, na fatura ou no site oficial. " +
        "Não use o número nem a ligação da mensagem."

/**
 * O livro de regras: a lista que o [RuleDetector] usa. Acrescentar uma regra é acrescentar um
 * item a [rules] e os exemplos dela em `RuleBookTest`.
 *
 * Estão por ordem de peso: fortes, médias, fracas. Os motivos aparecem na app por essa ordem.
 *
 * Afinar só com `data/desenvolvimento` (`./gradlew :core:ruleReport`). Nunca olhar para o
 * conjunto de teste.
 */
object RuleBook {
    val rules: List<Rule> = listOf(
        // Fortes: quase só aparecem em burlas. Uma sozinha dá alerta.
        Rule(
            id = "new-number",
            reason = "Alguém diz que tem um número novo. Muitas burlas começam assim, a fingir " +
                "ser um familiar. Antes de responder ou pagar, ligue para o número que já tinha.",
            // Falso alarme aceite: quem mudou mesmo de número também recebe o aviso.
            weight = Weight.STRONG,
            // Expressões na primeira pessoa: "o seu novo número de cliente" não conta.
            matcher = AnyPhrase(
                // Diz que o número ou o contacto é novo.
                "meu novo numero", "meu numero novo",
                "meu novo contacto", "meu contacto novo",
                "tenho um novo numero", "tenho um numero novo",
                "este novo numero", "este novo contacto",
                // Diz que mudou de número ou que está a usar outro.
                "mudei de numero", "troquei de numero", "fiquei com este numero",
                "o meu numero mudou", "com um numero provisorio", "com um numero temporario",
                // Pede para guardar o contacto, a tratar por "tu" (uma empresa diz "guarde").
                "guarda este numero", "guarda este contacto",
                "guarda o meu numero", "guarda o meu contacto",
                "grava este numero", "grava o meu numero",
            ),
        ),
        Rule(
            id = "mbway-receive",
            reason = "Pede que aceite, confirme ou valide alguma coisa para receber dinheiro. " +
                "Para receber não precisa de aceitar, pagar nem ir ao multibanco. No MB WAY, " +
                "aceitar um pedido de dinheiro é pagar.",
            weight = Weight.STRONG,
            matcher = AnyOf(
                AnyPhrase(
                    "aceitar e receber", "aceita rapido", "para libertar a transferencia",
                    "para o dinheiro cair", "valide a rececao",
                    "mb way comercial", "mbway comercial", "mb way empresa", "mbway empresa",
                ),
                // Estas expressões só são suspeitas quando a mensagem fala de MB WAY.
                AllOf(
                    AnyPhrase("mb way", "mbway"),
                    AnyPhrase(
                        "conta comercial", "conta profissional", "carregar em aceitar",
                        "va a um multibanco", "vai a um multibanco", "dirija se a um multibanco",
                        "associar o seu numero", "associar o teu numero",
                    ),
                ),
            ),
        ),
        Rule(
            id = "asks-for-code",
            reason = "Pede um código ou uma palavra-passe. Quem os tiver pode entrar nas suas " +
                "contas ou tirar dinheiro. O banco, a polícia e a família não precisam deles. " +
                "Não os diga a ninguém.",
            weight = Weight.STRONG,
            // Só pedidos diretos. "Introduza o código recebido" fica para "mentions-code".
            matcher = AnyOf(
                AllOf(
                    AnyPhrase("reenvia me", "reenvie me", "reenviar me"),
                    AnyPhrase("codigo"),
                ),
                AnyPhrase(
                    "envia me o codigo", "envie me o codigo", "envie nos o codigo",
                    "manda me o codigo", "mande me o codigo", "diga me o codigo",
                    "diz me o codigo", "passa me o codigo", "confirme o seu codigo pin",
                    "introduzindo a sua palavra passe",
                ),
            ),
        ),
        Rule(
            id = "remote-access",
            reason = "Fala de um vírus ou de um programa de apoio à distância. Com ele, outra " +
                "pessoa pode controlar o seu telemóvel. Não instale nada. Se já instalou, " +
                "desligue a internet e ligue ao seu banco.",
            weight = Weight.STRONG,
            matcher = AnyPhrase(
                "suporte remoto", "acesso remoto", "assistencia remota",
                "anydesk", "anysupport", "teamviewer", "quicksupport",
                "virus no seu telemovel", "virus no seu computador",
                "virus no seu dispositivo", "virus grave no seu",
            ),
        ),
        Rule(
            id = "blackmail",
            reason = "Ameaça divulgar fotografias ou dados privados em troca de dinheiro. Não " +
                "pague nem responda. Peça ajuda a um familiar ou à polícia.",
            weight = Weight.STRONG,
            matcher = AnyPhrase(
                "comprometedor*", "fotografias privadas", "fotos privadas", "fotos intimas",
                "videos intimos", "na sua webcam", "pela sua webcam", "ou divulgamos",
                "divulgamos tudo", "envio tudo para os seus contactos",
                "envio tudo para os teus contactos",
            ),
        ),

        // Médias: comuns em burlas, mas com explicações normais. Precisam de mais um sinal.
        Rule(
            id = "phone-excuse",
            reason = "Diz que o telemóvel se estragou, desapareceu ou que está a usar outro. É " +
                "uma desculpa frequente para pedir dinheiro. Ligue para o número que já tinha.",
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                // Telemóvel estragado ou perdido.
                "parti o telemovel", "parti o meu telemovel", "parti o tlm", "parti o telefone",
                "perdi o telemovel", "perdi o meu telemovel", "perdi o tlm", "perdi o telefone",
                "roubaram me o telemovel", "telemovel caiu", "tlm caiu", "caiu me o telemovel",
                "caiu me o tlm", "telemovel partido", "telemovel avariou", "telemovel avariado",
                "telefone avariou", "telemovel deixou de funcionar", "outro avariou",
                // Outro telemóvel ou outro número.
                "telemovel antigo", "outro telemovel", "outro tlm", "troquei de telemovel",
                "mudei de telemovel", "numero velho", "numero antigo",
            ),
        ),
        Rule(
            id = "mentions-code",
            reason = "Fala de um código que recebeu ou que tem de gerar. Nunca o diga nem o " +
                "escreva só porque uma mensagem pede.",
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                "codigo recebido", "codigo que recebeu", "codigo que recebeste",
                "codigo que te chegou", "recebeu um codigo", "codigo enviado por sms",
                "introduzindo o codigo", "valide o codigo", "gerar um codigo",
                "sms que te chegou", "manda me a sms", "envia me a sms", "reencaminha me a sms",
            ),
        ),
        Rule(
            id = "prize-or-refund",
            reason = "Promete um prémio ou dinheiro a receber. As burlas usam isto para pedir " +
                "dados ou um pagamento. Não pague nem dê dados para o receber.",
            weight = Weight.MEDIUM,
            // "parabens", "premio" e "passatempo" sozinhos ficam de fora: aniversários,
            // prémios de seguro e tempos livres.
            matcher = AnyPhrase(
                // Diz que ganhou ou que foi escolhido.
                "ganhou um", "ganhou uma", "ganhaste um", "ganhaste uma",
                "foi premiado", "foi premiada", "foi sorteado", "foi sorteada",
                "foi selecionado para receber", "foi selecionada para receber",
                "foi apurado", "foi apurada",
                "foi escolhido para receber", "foi escolhida para receber",
                // Fala de sorteios.
                "sorteio*", "premios",
                // Oferece dinheiro a receber.
                "direito a um reembolso", "atribuido um reembolso", "reembolso pendente",
                "reembolso disponivel", "reembolso promocional", "reivindique",
            ),
        ),
        Rule(
            id = "easy-money",
            reason = "Promete dinheiro fácil, um emprego ou lucros sem esforço. Estas ofertas " +
                "costumam pedir dinheiro ou dados mais tarde.",
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                // Emprego.
                "oferta de emprego", "recrutamento", "recrutador*", "sem experiencia",
                "a partir de casa", "part time",
                // Lucros e dinheiro.
                "ganhe entre", "ganhe ate", "ganhos garantidos", "dinheiro extra",
                "invista", "lucre", "lucro garantido", "duplique", "cripto*", "bitcoin",
                // Empréstimos.
                "emprestimo pessoal", "sem fiador",
            ),
        ),
        Rule(
            id = "upfront-fee",
            reason = "Pede uma taxa, uma caução ou um sinal antes de receber alguma coisa. " +
                CONFIRM_ELSEWHERE,
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                // Taxas para receber uma encomenda.
                "taxa alfandegaria", "alfandega", "aduaneiro", "portes adicionais",
                "taxa pendente", "taxa de envio", "taxa de entrega", "taxa de reagendamento",
                "pagar uma taxa", "pagar a taxa", "pague a taxa", "liquide a taxa",
                // Dinheiro para reservar.
                "caucao", "de sinal para", "reservar com sinal",
            ),
        ),
        Rule(
            id = "threat",
            reason = "Ameaça com bloqueio, corte, multa ou perda de acesso. As burlas assustam " +
                "para que aja sem pensar. " + CONFIRM_ELSEWHERE,
            weight = Weight.MEDIUM,
            // Com um contexto: "farmácia encerrada" ou "estrada bloqueada" não contam.
            matcher = AnyPhrase(
                // Perder uma conta ou um serviço.
                "conta bloquead*", "cartao bloquead*", "sera bloquead*", "foi bloquead*",
                "ficar bloquead*", "bloqueio", "conta suspens*", "sera suspens*",
                "foi suspens*", "suspensao", "conta encerrad*", "sera encerrad*",
                "foi encerrad*", "encerramento", "restringid*", "acesso limitado",
                "temporariamente limitado", "sera cancelado", "sera cancelada",
                "sera eliminado", "sera eliminada", "sera desativado", "sera desativada",
                "sera destruido", "seja destruido", "perder acesso", "perder o acesso",
                "manter acesso", "nao ficar sem",
                // Cortes.
                "corte de energia", "corte de eletricidade", "corte de abastecimento",
                "aviso de corte",
                // Multas e justiça.
                "multa*", "coima*", "penhora*", "contraordenac*", "apreensao", "intimac*",
                "penalizac*",
            ),
        ),
        Rule(
            id = "asks-for-data",
            reason = "Pede dados pessoais ou do banco. Não os envie por mensagem. " +
                CONFIRM_ELSEWHERE,
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                "confirme os dados", "confirme os seus dados", "confirmar os seus dados",
                "atualize os seus dados", "atualizar os seus dados", "confirma os teus dados",
                "atualiza os teus dados", "dados bancarios", "confirme o seu nif",
                "confirme a sua morada", "atualize a morada", "confirme a sua identidade",
                "valide a sua identidade", "valide a sua conta", "valide o seu acesso",
                "valide o seu cartao", "valide o seu iban", "valide o seu nif",
                "submeta o seu iban", "ultimos quatro digitos", "confirmando o seu email",
                "metodo de pagamento",
            ),
        ),
        Rule(
            id = "by-mistake",
            reason = "Diz que fez alguma coisa por engano. É uma forma comum de pedir dinheiro " +
                "ou um código. Se disser que lhe enviou dinheiro, fale primeiro com o seu banco.",
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                "por engano", "por lapso", "enganei me no numero",
                "enganei me na transferencia",
            ),
        ),

        // Fracas: aparecem também em muitas mensagens verdadeiras. Só contam juntas.
        Rule(
            id = "has-link",
            reason = "Tem uma ligação (link). As burlas usam ligações para levar a páginas " +
                "falsas que pedem dados ou pagamentos. Não carregue sem confirmar.",
            weight = Weight.WEAK,
            // Só vê se existe uma ligação, com ou sem "http". Nunca lê nem avalia o endereço.
            matcher = Pattern("""https?://|www\.|[a-z0-9]\.[a-z]{2,}/"""),
        ),
        Rule(
            id = "urgency",
            reason = "Pressiona para agir depressa. Pare e confirme antes de fazer alguma coisa.",
            weight = Weight.WEAK,
            matcher = AnyPhrase(
                "urgent*", "urgencia", "imediat*", "hoje", "agora", "rapido", "o quanto antes",
                "pague ja", "nas proximas", "24h", "24 horas", "48 horas", "antes que",
                "expira*", "ultimo aviso", "ultimas",
            ),
        ),
        Rule(
            id = "money",
            reason = "Fala de dinheiro ou de pagamentos. Antes de pagar, confirme por outro " +
                "meio, por exemplo ligando para um número que já conhece.",
            weight = Weight.WEAK,
            // Valores e formas de pagar contam uma só vez.
            matcher = AnyOf(
                // Um valor em euros: "20 euros", "2,50 EUR", "380€" ou "€ 25".
                Pattern("""\d ?(€|eur\b|euros?\b)|€ ?\d"""),
                AnyPhrase(
                    "paga*", "pague*", "transfer*", "transf", "trf", "mb way", "mbway",
                    "multibanco", "iban", "nib", "donativo*",
                ),
            ),
        ),
    )
}
