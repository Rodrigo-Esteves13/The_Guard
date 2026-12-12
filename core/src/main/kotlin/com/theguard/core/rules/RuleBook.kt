package com.theguard.core.rules

import com.theguard.core.rules.Matcher.AllOf
import com.theguard.core.rules.Matcher.AnyOf
import com.theguard.core.rules.Matcher.AnyPhrase
import com.theguard.core.rules.Matcher.Link
import com.theguard.core.rules.Matcher.Pattern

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
            reason = "Diz que tem um número novo. É assim que muitas burlas fingem ser um " +
                "familiar.",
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
            reason = "Pede que aceite ou confirme algo para receber dinheiro. No MB WAY, " +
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
            reason = "Pede um código ou uma palavra-passe. Quem os tiver pode entrar nas " +
                "suas contas.",
            weight = Weight.STRONG,
            // Só pedidos diretos. "Introduza o código recebido" fica para "mentions-code".
            matcher = AnyOf(
                AllOf(
                    // "-mo" ("manda-mo") só conta quando a mensagem fala de um código.
                    AnyPhrase(
                        "reenvia me", "reenvie me", "reenviar me", "reenvia mo", "reenvie mo",
                        "reenviar mo", "envia mo", "enviar mo", "manda mo", "mandar mo",
                    ),
                    AnyPhrase("codigo"),
                ),
                AnyPhrase(
                    "envia me o codigo", "envie me o codigo", "envie nos o codigo",
                    "manda me o codigo", "mande me o codigo", "diga me o codigo",
                    "diz me o codigo", "passa me o codigo", "confirme o seu codigo pin",
                    "introduzindo a sua palavra passe", "enviar me o codigo",
                    "mandar me o codigo", "dizer me o codigo", "passar me o codigo",
                ),
            ),
        ),
        Rule(
            id = "remote-access",
            reason = "Fala de um vírus ou de apoio à distância. Não instale nada: outra " +
                "pessoa pode controlar o telemóvel.",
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
            reason = "Ameaça divulgar fotografias ou dados privados. Peça ajuda a um " +
                "familiar ou à polícia.",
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
            reason = "Diz que o telemóvel se estragou ou que está a usar outro. É uma " +
                "desculpa comum para pedir dinheiro.",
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
            reason = "Fala de um código. Não o diga nem o escreva só porque uma mensagem " +
                "pede.",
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
            reason = "Promete um prémio ou dinheiro a receber. Pode servir para pedir dados " +
                "ou um pagamento.",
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
            reason = "Promete dinheiro fácil ou um emprego sem esforço.",
            weight = Weight.MEDIUM,
            matcher = AnyOf(
                AnyPhrase(
                    // Emprego.
                    "oferta de emprego", "recrutamento", "recrutador*", "sem experiencia",
                    "part time",
                    // Lucros e dinheiro.
                    "ganhe entre", "ganhe ate", "ganhos garantidos", "dinheiro extra",
                    "invista", "lucre", "lucro garantido", "duplique", "cripto*", "bitcoin",
                    // Empréstimos.
                    "emprestimo pessoal", "sem fiador",
                ),
                // Só quando também se fala de ganhar: "hoje estou a trabalhar a partir de casa"
                // não conta.
                AllOf(
                    AnyPhrase("a partir de casa"),
                    AnyPhrase("ganh*", "pagament*", "remunera*", "salario", "euros", "tarefa*"),
                ),
            ),
        ),
        Rule(
            id = "upfront-fee",
            reason = "Pede uma taxa, uma caução ou um sinal antes de receber alguma coisa.",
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
            reason = "Ameaça com bloqueio, corte ou multa, para que aja sem pensar.",
            weight = Weight.MEDIUM,
            // Com um contexto: "farmácia encerrada" ou "estrada bloqueada" não contam.
            matcher = AnyPhrase(
                // Perder uma conta ou um serviço.
                "conta bloquead*", "cartao bloquead*", "sera bloquead*", "foi bloquead*",
                "ficar bloquead*", "bloqueio", "conta suspens*", "sera suspens*",
                "foi suspens*", "conta encerrad*", "sera encerrad*",
                // "suspensão do abastecimento de água" é um aviso normal, por isso com contexto.
                "suspensao da sua", "suspensao da conta", "suspensao do seu",
                "suspensao do servico", "evitar a suspensao", "evite a suspensao",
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
            reason = "Pede dados pessoais ou do banco.",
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
            reason = "Diz que fez algo por engano. Se disser que lhe enviou dinheiro, fale " +
                "primeiro com o seu banco.",
            weight = Weight.MEDIUM,
            matcher = AnyPhrase(
                "por engano", "por lapso", "enganei me no numero",
                "enganei me na transferencia",
            ),
        ),

        // Fracas: aparecem também em muitas mensagens verdadeiras. Só contam juntas.
        Rule(
            id = "has-link",
            reason = "Tem um link, que pode levar a uma página falsa.",
            weight = Weight.WEAK,
            // Só vê se existe um link, com ou sem "http". Nunca lê nem avalia o endereço.
            matcher = Link,
        ),
        Rule(
            id = "urgency",
            // Descreve as palavras que encontrou, não a intenção de quem escreveu: "hoje" aparece
            // em muitas conversas banais.
            reason = "Usa palavras de pressa, como «hoje», «agora» ou «urgente».",
            weight = Weight.WEAK,
            matcher = AnyPhrase(
                "urgent*", "urgencia", "imediat*", "hoje", "agora", "rapido", "o quanto antes",
                "pague ja", "nas proximas", "24h", "24 horas", "48 horas", "antes que",
                "expira*", "ultimo aviso", "ultimas",
            ),
        ),
        Rule(
            id = "money",
            reason = "Fala de dinheiro. Confirme antes de pagar seja o que for.",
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
