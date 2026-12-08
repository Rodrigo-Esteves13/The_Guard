# O Segurança (The Guard)

Aplicação Android que ajuda pessoas idosas, ou com pouca experiência digital, a reconhecer
burlas por mensagem e a reagir. A análise faz-se no telemóvel e não precisa de internet. Com
consentimento, as mensagens verificadas são guardadas sem dados de contacto numa base de dados
(ver "Base de dados"). Projeto individual de Tópicos Avançados de Computação.

## Estado

Em desenvolvimento: a app tem os três percursos. "Isto é burla?" analisa uma mensagem com o
detetor por regras do módulo `core`, mostra os sinais encontrados, lê o resultado em voz alta e
ajuda a ligar a um familiar. "É mesmo da família?" e "Já caí numa burla" são guias. O `core`
tem também a segunda abordagem, Naive Bayes, e a app tem um ecrã que as mostra lado a lado; a
escolha final depende da avaliação no conjunto de teste.

## Usar

O início tem três botões, um por percurso, e no fim um botão discreto para a demonstração do
projeto (as duas abordagens lado a lado). Em cada percurso, "Voltar ao início" ou o voltar do telemóvel
regressam a ele.

- **Colar:** copiar o texto da mensagem, abrir a app, carregar em "Isto é burla?" e depois em
  "Colar mensagem".
- **Escrever:** em "Isto é burla?", escrever no campo e carregar em "Analisar".
- **Partilhar:** noutra app, selecionar o texto, escolher "Partilhar" e depois "O Segurança".
  Abre logo a análise.
- **Ouvir:** com um resultado no ecrã, em "É mesmo da família?" ou num passo de "Já caí numa
  burla", carregar em "Ouvir em voz alta". Lê textos da app que estão no ecrã, nunca a mensagem
  recebida. Usa a voz do telemóvel na língua da interface e a velocidade escolhida nas definições;
  sem voz, a app avisa e o texto continua no ecrã.
- **Ligar a um familiar:** escolher um número na lista de contactos do telemóvel; abre o
  marcador com esse número e a pessoa é que faz a chamada.
- **É mesmo da família?:** o que fazer antes de enviar dinheiro ou códigos a alguém que diz
  ser da família.
- **Já caí numa burla:** oito passos, um de cada vez. A app lembra o passo, mesmo depois de
  fechada. No passo "Se instalou uma aplicação", avisa se o telemóvel tem uma aplicação de
  controlo remoto conhecida (AnyDesk, TeamViewer QuickSupport ou Host, AirDroid e as suas
  versões de apoio e empresa, Splashtop SOS, Zoho Assist, RustDesk). Não encontrar nenhuma não
  aparece como boa notícia: nada se mostra.
- **Duas abordagens:** no fim do início, "Para a demonstração: comparar as duas abordagens".
  Mostra a mesma mensagem analisada pelas regras e pelo Naive Bayes, com os motivos de cada uma e
  se concordam. É para a demonstração do projeto: o ecrã "Isto é burla?" continua a usar só as
  regras. O Naive Bayes vem já treinado num ficheiro de contagens de palavras (ver abaixo).
- **Link na mensagem:** com alerta ou sem ele, o resultado tem uma caixa vermelha a pedir para
  não carregar no link. O endereço não é aberto, mostrado à parte nem avaliado.
- **Definições e língua:** no fim do início. Escolher português ou inglês e, quando há base de
  dados, se as mensagens são guardadas.

### Aspeto

Letra grande, botões largos e contraste alto, em modo claro e escuro. Cada percurso tem um
desenho próprio, e o resultado tem um triângulo no alerta e uma interrogação quando não há
sinais, para não depender só da cor. Não há verde nem visto de aprovação. Os ecrãs, os
resultados e os passos do guia aparecem suavemente; com as animações desligadas no telemóvel,
aparecem de imediato.

### Acessibilidade

- A letra segue o tamanho escolhido no telemóvel. Com a letra muito grande (1,5 vezes ou mais),
  os desenhos decorativos do início e dos cabeçalhos escondem-se para o texto ter largura.
- Em ecrãs largos (tablet ou telemóvel deitado) o texto fica numa coluna ao centro.
- Os dois guias e o resultado têm leitura em voz alta, sem precisar de nenhum leitor de ecrã.
- Para o TalkBack: cada ecrã tem nome, os títulos são cabeçalhos, o resultado é anunciado
  quando aparece e, nas duas abordagens, cada cartão é um bloco à parte. O comportamento com o
  TalkBack ligado ainda não foi confirmado num telemóvel.

### Línguas

A interface está em português e em inglês. Até se escolher, segue a língua do telemóvel: inglês
se o telemóvel estiver em inglês, português nos outros casos testados (`pt-PT`, `pt-BR` e
`fr-FR`). Escolhe-se na app, em "Definições e língua" (no Android 13 ou superior, também nas
definições do telemóvel). **A deteção é só de mensagens em português**, nas duas línguas: a
versão inglesa traduz os botões, os motivos, os guias e a voz, e diz isso no ecrã de análise.
Em inglês a app chama-se "The Guard".

### Privacidade

A app só pede as duas permissões normais da internet, que o Android não pergunta a ninguém, e
só as usa para a base de dados. A mensagem analisada não é registada, e no Android 13 ou
superior não aparece na miniatura dos ecrãs recentes. Sem consentimento (ou sem base de dados),
fica só em memória e não sai do telemóvel. Os contactos não são guardados: o Android só entrega
o número que a pessoa escolher. No telemóvel fica o passo do guia "Já caí numa burla", a língua
escolhida, a resposta sobre guardar mensagens e, para quem disse que sim, o que está descrito em
"Base de dados". As aplicações de controlo remoto são procuradas só pelos nove identificadores
da lista, declarados um a um no manifesto, e o resultado não é guardado; a app não vê as outras
aplicações do telemóvel. O teclado do telemóvel pode aprender o que se escreve
no campo da mensagem, o que a app não controla; colar a mensagem evita-o. A voz é um serviço do telemóvel, que pode precisar de internet se não
tiver instalada a voz da língua da interface.

## Base de dados (opcional)

Cloud Firestore, no plano gratuito. Serve para juntar exemplos para melhorar a deteção. **Não
altera o resultado das análises**, e as mensagens recolhidas não entram na avaliação das duas
abordagens, que usa só os ficheiros de `data/`.

- **Consentimento:** no primeiro início a app pergunta "Podemos guardar as suas mensagens?". Até
  haver um "sim" nada é enviado. Nas definições pode mudar-se; escolher "Não guardar" apaga da
  base de dados o que aquele telemóvel enviou, quando a app tiver internet. Se a app for
  desinstalada ou os dados limpos antes disso, os documentos ficam.
- **O que vai:** o texto sem emails, links, nomes de utilizador, IBAN, matrículas, palavras-passe
  escritas a seguir a "senha é", códigos e números com quatro ou mais algarismos, se houve alerta,
  os identificadores das regras, se havia link e a hora. Sem conta nem identificador do telemóvel.
  A limpeza não apanha tudo: nomes, moradas, valores de três algarismos e emails escritos às
  prestações ficam.
- **Sem internet:** a biblioteca do Firestore guarda no telemóvel e envia quando houver rede,
  com a app aberta (se estiver fechada, na próxima vez que se abrir).
- **Pergunta posterior:** um dia depois (um minuto na versão de depuração), o início pergunta
  "Afinal, era uma burla?" sobre uma das mensagens. A resposta junta-se ao documento. Para isso o
  telemóvel guarda os primeiros 90 caracteres já limpos, e apaga-os depois da resposta ou ao fim
  de 30 dias.
- **Mensagens reais** nunca vão para o repositório nem para `data/`, que só tem fictícias.
- **Regras de acesso** (`firestore.rules`): a app só cria, acrescenta a resposta e apaga; ler
  está fechado. Não há contas: o nome de cada documento é ao acaso e só o telemóvel que o criou
  o conhece. Não há App Check: quem extrair do APK a configuração do projeto pode escrever lixo
  na base de dados. Para um projeto de escola aceita-se esse risco, que no plano gratuito não
  tem custo, mas os dados recolhidos têm de ser revistos antes de se usarem. Uma regra de deteção
  nova obriga a juntá-la a `firestore.rules` e a publicar outra vez.

### Ligar um projeto Firebase

Sem estes passos a app compila e funciona, e não pergunta nem envia nada.

1. Em <https://console.firebase.google.com>, criar um projeto (o Google Analytics não é
   preciso).
2. Adicionar uma app Android com o nome de pacote `com.theguard`, descarregar
   `google-services.json` e pô-lo em `app/`. Não vai para o git.
3. Em "Firestore Database", criar a base de dados em modo de produção, numa localização na
   Europa (por exemplo `eur3`). A localização não se muda depois.
4. No separador "Regras", colar o conteúdo de `firestore.rules` e publicar.
5. Compilar e instalar outra vez. As mensagens aparecem na consola, na coleção `messages`.

## Requisitos

- Android Studio (traz o JDK usado para compilar).
- Android SDK Platform 36.
- Telemóvel ou emulador com Android 8.0 (API 26) ou superior.
- Internet na primeira compilação, para o Gradle descarregar as dependências.

## Preparar

Abrir a pasta no Android Studio configura tudo. Na linha de comandos (PowerShell, Windows),
indicar o JDK e o SDK, ajustando os caminhos se necessário:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
```

## Testar e compilar

```powershell
.\gradlew.bat test
```

```powershell
.\gradlew.bat assembleDebug
```

```powershell
.\gradlew.bat assembleRelease
```

Em Linux ou macOS usar `sh gradlew` em vez de `.\gradlew.bat`.

Os APK ficam em `app/build/outputs/apk/debug/app-debug.apk` e
`app/build/outputs/apk/release/app-release.apk`. O de entrega é o `release`: o de depuração traz
ferramentas de programação (uma atividade de pré-visualização do Compose que outras apps
podem abrir). O `release` é assinado com a chave de depuração do computador, que chega para
instalar por APK; nenhuma chave de assinatura está no repositório.

## Instalar

Com um telemóvel ligado (depuração USB ativa) ou um emulador aberto:

```powershell
.\gradlew.bat installRelease
```

Ou copiar `app-release.apk` para o telemóvel e abri-lo (o Android pede para permitir instalar
de fora da loja).

## Estrutura

| Caminho | Conteúdo |
|---|---|
| `app/` | Aplicação Android (ecrãs em Jetpack Compose) |
| `app/.../share/` | Validação do texto que chega por "Partilhar" |
| `app/.../ui/analysis/` | Ecrã "Isto é burla?": estado, `ViewModel`, apresentação e o texto de cada motivo (`SignalText`) |
| `app/src/main/res/values/`, `values-en/` | Textos em português e a tradução inglesa |
| `app/.../speech/` | Leitura em voz alta: decisão (`Speaker`) e voz do Android |
| `app/.../family/` | Ligar a um familiar: contactos, marcador e problemas possíveis |
| `app/.../guide/` | Guia "Já caí numa burla": passos e passo guardado |
| `app/.../navigation/` | Que ecrã está aberto |
| `app/.../remote/` | Aplicações de controlo remoto conhecidas e como saber se estão instaladas |
| `app/.../arena/`, `app/.../ui/arena/` | Ecrã "Duas abordagens": leitura do modelo que a app traz, estado e apresentação |
| `app/src/main/assets/bayes-model.txt` | O Naive Bayes já treinado (só contagens de palavras); gerado por `:core:exportModel` |
| `app/.../ui/home/`, `app/.../ui/guide/` | Ecrã de início e ecrã do guia |
| `app/.../ui/family/`, `app/.../ui/common/` | Botão de ligar, "É mesmo da família?" e peças comuns (botões, base dos ecrãs, ouvir em voz alta, aparição suave) |
| `app/.../ui/theme/`, `app/src/main/res/drawable/` | Cores, letras, formas e os desenhos dos ícones |
| `core/` | Kotlin puro, sem Android: modelo, leitura e validação dos dados, análise de mensagens |
| `core/.../text/` | Preparação do texto (minúsculas, sem acentos, palavras, limite de tamanho) |
| `core/.../detect/` | Resultado da análise, interface comum dos detetores, casos limite, comparação lado a lado (`Arena`) |
| `core/.../rules/` | Detetor por regras: lista de regras, pesos e limiar |
| `core/.../bayes/` | Detetor Naive Bayes: contagem de palavras, pontuação e ficheiro do modelo (`ModelFile`) |
| `core/.../eval/` | Comparação das duas abordagens, medidas, regra de decisão e execução no teste |
| `data/desenvolvimento/` | Mensagens para afinar regras e treinar o modelo |
| `data/teste/` | Mensagens para a avaliação final |
| `gradle/libs.versions.toml` | Versões das dependências |
| `app/.../collect/` | Recolha: o que se guarda, quando se pergunta e a ligação ao Firestore |
| `app/.../language/`, `app/.../ui/settings/` | Língua escolhida e ecrã das definições |
| `app/.../ui/consent/` | A pergunta antes de guardar mensagens |
| `core/.../privacy/` | Limpeza do texto antes de sair do telemóvel (`Redactor`) |
| `firestore.rules`, `firebase.json` | Regras de acesso à base de dados |

## Dados

Todas as mensagens são fictícias. São ficheiros de texto `.txt` em UTF-8, um por autor. A
pasta define o conjunto. Cada mensagem começa por um cabeçalho na primeira coluna:

```text
### identificador etiqueta [dificil]
```

| Parte | Valores |
|---|---|
| identificador | `A1-01`: código anónimo do autor (`A` e um número), hífen, número |
| etiqueta | `burla` ou `legitima` |
| `dificil` | Opcional: caso difícil |

O texto são as linhas seguintes, até ao próximo cabeçalho. Pode ter várias linhas, vírgulas,
aspas e emoji, mas nenhuma linha pode começar por `###`. As linhas vazias no início e no fim
são ignoradas.

```text
### A1-01 burla
(texto da mensagem)

### A1-02 legitima dificil
(texto da mensagem, primeira linha)
(segunda linha)
```

Validar os ficheiros:

```powershell
.\gradlew.bat :core:validateData
```

O comando mostra contagens por conjunto, ou os erros com ficheiro e linha, sem mostrar o
texto das mensagens. São erros: pasta ou ficheiro vazio, ficheiro que não seja `.txt` em UTF-8,
texto antes do primeiro cabeçalho, cabeçalho mal formado, identificador inválido, etiqueta
desconhecida, mensagem sem texto, e identificador ou texto repetido, mesmo entre os dois
conjuntos (o texto é comparado sem contar maiúsculas nem espaços). Com um erro, nenhum dado
é carregado.

## Detetor por regras

Cada regra tem um identificador, um motivo em linguagem simples, um peso (`WEAK` 1 ponto,
`MEDIUM` 2, `STRONG` 3) e a forma de procurar. Os pontos das regras que disparam somam-se: a
partir do limiar (`RuleDetector.ALERT_THRESHOLD`) a mensagem dá alerta com os motivos. Abaixo
do limiar o resultado é "sem sinais detetados", nunca "segura". As regras estão em
`core/src/main/kotlin/com/theguard/core/rules/RuleBook.kt` e só procuram no texto: não analisam
sites, domínios nem endereços.

A app mostra o motivo na língua do telemóvel, a partir do identificador da regra. Mudar um
motivo é mudá-lo em `RuleBook.kt` e em `values/strings.xml` (`reason_...`), e rever o inglês em
`values-en/strings.xml`; uma regra nova precisa também de uma linha em `SignalText.kt`. Os testes
`SignalTextTest` e `TranslationTest` falham se algum destes ficar para trás.

| Regra | Peso | O que procura |
|---|---|---|
| `new-number` | forte | alguém diz que tem um número novo |
| `mbway-receive` | forte | pede para aceitar ou confirmar algo para receber dinheiro |
| `asks-for-code` | forte | pede que lhe enviem um código |
| `remote-access` | forte | vírus ou programa de apoio à distância |
| `blackmail` | forte | ameaça divulgar fotografias ou dados privados |
| `phone-excuse` | média | telemóvel estragado, perdido, ou outro telemóvel |
| `mentions-code` | média | fala de um código recebido ou a gerar |
| `prize-or-refund` | média | prémio, sorteio ou reembolso |
| `easy-money` | média | emprego, lucro ou empréstimo fácil |
| `upfront-fee` | média | taxa, caução ou sinal antes de receber |
| `threat` | média | bloqueio, corte, multa ou perda de acesso |
| `asks-for-data` | média | pede dados pessoais ou do banco |
| `by-mistake` | média | algo feito "por engano" |
| `has-link` | fraca | existe uma ligação, com ou sem `http` (o endereço não é analisado) |
| `urgency` | fraca | pressa para agir |
| `money` | fraca | valores em euros ou formas de pagar |

Casos limite tratados antes das regras: mensagem vazia ou só com emoji ou símbolos (não é
analisada), muito longa (só os primeiros 5000 caracteres, com aviso) e em inglês (aviso: a
deteção só foi feita para português). Caracteres invisíveis, espaços especiais e letras
decoradas são limpos antes de procurar.

Ver, nas mensagens de desenvolvimento (nunca lê o conjunto de teste), onde dispara cada regra,
o que acontece sem ela, o efeito de outros limiares e as mensagens falhadas:

```powershell
.\gradlew.bat :core:ruleReport
```

Os números de desenvolvimento são otimistas, porque as regras foram afinadas com essas
mensagens. A avaliação usa o conjunto de teste.

### Casos documentados

Correm com `.\gradlew.bat test`.

| Caso | Resultado | Teste |
|---|---|---|
| Normal: burla típica | alerta com os motivos | `RuleScenariosTest` |
| Falha: burla calma sem sinais conhecidos | escapa, "sem sinais detetados" | `RuleScenariosTest` |
| Limite: só um sinal fraco | sem alerta, sinal registado | `RuleScenariosTest` |
| Limite: aviso verdadeiro, urgente, com ligação e pagamento | falso alarme | `RuleScenariosTest` |
| Limite: avisos sobre códigos e palavras de ameaça em contexto comum | sem alerta | `RuleScenariosTest` |
| Limite: vazia, só emoji, muito longa, inglês | não analisada, ou analisada com aviso | `MessageAnalyzerTest` |

### Casos da aplicação

Com `.\gradlew.bat test` (`SharedInputTest`, `AnalysisViewModelTest`, `SpeakerTest`,
`FamilyCallTest`, `ResultTextTest`, `ScamGuideTest`, `NavigationViewModelTest`,
`RemoteControlAppsTest`, `ManifestTest`, `ArenaViewModelTest`, `BundledArenaTest`,
`StringsTest`, `TranslationTest`, `SignalTextTest`, `GuardColorsTest` e `SpokenGuidesTest`) e à mão, num telemóvel
ou emulador com a app instalada. Os casos de análise começam em "Isto é burla?" (nomes dos botões em português):

| Caso | Passos | Resultado esperado |
|---|---|---|
| Normal | Escrever "mudei de número, guarda este" e carregar em "Analisar" | "Cuidado: pode ser burla", com o motivo |
| Sem sinais | Escrever "Levas o pão para o jantar?" e analisar | "Sem sinais detetados", pede confirmação |
| Vazia | Analisar com o campo vazio | Pede para colar ou escrever |
| Só emoji | Analisar só com emoji | Diz que não há palavras |
| Muito longa | Colar um texto com mais de 5000 caracteres | Analisa o início e avisa |
| Nada copiado | Carregar em "Colar mensagem" sem texto copiado | Explica como copiar |
| Partilha repetida | Partilhar duas mensagens seguidas | Mostra sempre a última |
| Rotação | Rodar o ecrã com um resultado visível | O resultado mantém-se |
| App fechada pelo sistema | Voltar à app depois de o sistema a fechar | Ecrã vazio, sem a mensagem antiga |
| Ouvir | Com um resultado, carregar em "Ouvir em voz alta" | Lê o resultado; "Parar de ouvir" cala |
| Voz indisponível | Desativar o serviço de voz nas definições e carregar em "Ouvir em voz alta" | Avisa que não conseguiu ler; o texto fica no ecrã |
| Resultado novo a meio | Com a voz a ler, limpar ou analisar outra mensagem | A leitura para |
| Ligar | Carregar em "Ligar a um familiar" e escolher um contacto | Abre o marcador com o número |
| Contacto sem número | Escolher um contacto sem número | Explica e deixa escolher outro |
| Sem app de contactos | Telemóvel sem lista de contactos | Abre o marcador vazio |
| App fechada a meio do guia | No guia, avançar até ao passo 3, fechar a app nos recentes e abrir outra vez | O início diz "Parou no passo 3 de 8"; o guia abre no passo 3 e oferece recomeçar |
| Terminar o guia | Carregar em "Terminar" no passo 8 | Volta ao início; o guia recomeça no passo 1 |
| Voltar à análise | Analisar uma mensagem, voltar ao início e abrir "Isto é burla?" | Ecrã limpo |
| Partilha a meio de um guia | Com um guia aberto, partilhar uma mensagem | Abre a análise; o guia mantém o passo |
| Sair a ouvir | Com a voz a ler, carregar em "Voltar ao início" | A leitura para |
| Sem internet | Em modo de avião, abrir os três percursos | Funcionam; só a voz depende do telemóvel |
| Controlo remoto instalado | Instalar uma das aplicações da lista (por exemplo AnyDesk) e abrir o passo 4 do guia | Cartão "Controlo remoto neste telemóvel" com o nome da aplicação |
| Sem controlo remoto | Abrir o passo 4 sem nenhuma dessas aplicações | Só o texto do passo; nenhum cartão, nenhuma frase de descanso |
| Desinstalar e voltar | Com o cartão visível, desinstalar a aplicação nas definições e voltar à app | O cartão desaparece |
| Arena, burla típica | No início, "Para a demonstração...", escrever "Ola, mudei de numero. Guarda este contacto. Preciso de dinheiro urgente." e analisar | Dois cartões em tons de alerta, os dois com "Dá alerta" e os seus motivos (`BundledArenaTest`) |
| Arena, sem sinais | Escrever "Levas o pao para o jantar?" e analisar | Os dois "Sem alerta", em tons neutros, com a frase de confirmar por outro canal |
| Arena, palavras desconhecidas | Escrever "zzzzqqqq xxxxwwww" e analisar | O cartão do Naive Bayes diz "Não avaliou" e que não reconhece as palavras; só as regras têm opinião |
| Arena, caso limite | Analisar vazio, só emoji ou um texto enorme | Um só cartão com o motivo, ou os dois com o aviso de corte |
| Arena, sem modelo | Apagar `bayes-model.txt` de `assets/` e compilar de novo (depois, `:core:exportModel` repõe-no) | O ecrã avisa que o Naive Bayes não carregou; "Isto é burla?" continua a funcionar |
| Interface em inglês | Pôr o telemóvel (ou só a app) em inglês e analisar "mudei de numero, guarda este contacto" | "Warning: this may be a scam", com o motivo em inglês |
| Mensagem em inglês | Analisar um texto em inglês | Aviso de que a deteção só funciona para português |
| Animações desligadas | Nas definições de acessibilidade, remover as animações; analisar e avançar no guia | Tudo aparece de imediato, nada fica invisível |
| Letra no dobro | Aumentar a letra do telemóvel ao máximo e percorrer os ecrãs | O texto cresce, os desenhos decorativos saem e o ecrã desloca-se |
| Ouvir um guia | Em "É mesmo da família?" ou num passo do guia, carregar em "Ouvir em voz alta" | Lê o que está no ecrã; "Parar de ouvir" cala |
| Mudar de passo a ouvir | Com a voz a ler um passo, carregar em "Passo seguinte" | A leitura para e o botão volta a "Ouvir em voz alta" |
| Ecrã largo | Rodar o telemóvel com um resultado no ecrã | O texto fica numa coluna ao centro; o resultado mantém-se |
| TalkBack | Com o TalkBack ligado, abrir cada percurso e analisar uma mensagem | Diz o nome do ecrã e o resultado (por confirmar num telemóvel) |
| Link sem alerta | Analisar "As fotos estão em exemplo.com" | "Não dá para ter certeza" e a caixa "Tem um link. Não carregue nele." (`ResultTextTest`, `LinksTest`) |
| Mudar de língua | Em "Definições e língua", carregar em "English" e reabrir a app | Fica em inglês |
| Sem base de dados | Compilar sem `google-services.json` | Não pergunta nada; o início diz que a app não guarda as mensagens |
| Recusar | Com base de dados, responder "Não guardar" e analisar | Nada é enviado (`CollectorTest`) |
| Guardar sem internet | Responder "Sim", pôr em modo de avião, analisar; depois ligar a rede com a app aberta | O documento aparece na consola, sem números nem links |
| Pergunta posterior | Na versão de depuração, esperar um minuto e voltar ao início | "Afinal, era uma burla?"; a resposta junta-se ao documento |
| Deixar de guardar | Em "Definições", "Não guardar" | Os documentos daquele telemóvel são apagados |

Os testes da base de dados são `CollectorTest`, `FirestoreRulesTest`, `RedactorTest` e
`LinksTest`. As regras do Firestore só se confirmam num projeto Firebase.

Os testes automáticos cobrem as decisões. As peças que falam com o Android
(`AndroidSpeechEngine`, `PhoneIntents.kt`, `PreferencesProgressStore`, o botão de ligar e os
ecrãs) só se verificam à mão.

## Detetor Naive Bayes

Escrito de raiz, sem bibliotecas. Treinar é contar as palavras das burlas e das mensagens
legítimas. Cada palavra vale `ln P(palavra | burla) - ln P(palavra | legítima)`, com suavização
"mais um"; a mensagem é burla se a soma, com o ponto de partida do treino, passar de 0.

- Cada ligação conta como uma só marca (o endereço não é aprendido) e cada número como outra.
- Palavras nunca vistas são ignoradas. Sem nenhuma palavra conhecida, não há alerta e o motivo
  diz que a mensagem não foi reconhecida.
- Os motivos são as até três palavras que mais puxam para burla.
- Usa a mesma interface `Detector` que as regras. A app usa as regras até à comparação.

A app traz o modelo já treinado em `app/src/main/assets/bayes-model.txt`: só as contagens de
cada palavra nas burlas e nas legítimas, nunca os textos das mensagens. As palavras são as das
mensagens inventadas do desenvolvimento, incluindo nomes e códigos fictícios. Treinou-se só com
o desenvolvimento. Gera-se e confere-se com:

```powershell
.\gradlew.bat :core:exportModel
```

```powershell
.\gradlew.bat :core:checkModel
```

O segundo falha se o ficheiro estiver desatualizado em relação a `data/desenvolvimento/`, e
corre também com `.\gradlew.bat check`. O formato está explicado em `ModelFile.kt` e tem testes
(`ModelFileTest`).

Testes em `core/src/test/kotlin/com/theguard/core/bayes/`, com um treino pequeno cujas contas
se fazem à mão.

## Comparação das duas abordagens

```powershell
.\gradlew.bat :core:compare
```

Lê só o desenvolvimento. Mostra burlas detetadas, falsos alarmes, precisão, F1, matriz de
confusão, casos difíceis, tempo e as mensagens em que as duas discordam (só identificadores).
As regras são avaliadas diretamente; o Naive Bayes por validação cruzada em 10 grupos.

| Desenvolvimento | Regras | Naive Bayes |
|---|---|---|
| Burlas detetadas | 90 de 100 | 81 de 100 |
| Falsos alarmes | 9 de 100 | 25 de 100 |

Os dois números não são comparáveis entre si: as regras foram afinadas com estas mensagens.
A escolha faz-se com o conjunto de teste, numa única execução.

### Execução no conjunto de teste

Corre uma só vez, com os detetores já fechados:

```powershell
.\gradlew.bat :core:finalEvaluation -Pconfirmar=sim
```

Treina o Naive Bayes só no desenvolvimento, mede as duas abordagens no teste, aplica a regra de
decisão e guarda o relatório em `resultados/teste.txt`, com contagens e identificadores, nunca o
texto. Não corre sem a confirmação, com alterações sem commit, se o relatório já existir, ou se
o teste não tiver 50 burlas, 50 legítimas, 20 casos difíceis e 3 autores que não escreveram o
desenvolvimento. Nenhuma outra tarefa (`test`, `build`) a corre.

Regra de decisão, escrita antes da execução (`DecisionRule`), por esta ordem:

1. Se uma abordagem detetar pelo menos 3 burlas a mais sem ter mais de 5 falsos alarmes a mais,
   é a escolhida.
2. Senão, se os falsos alarmes diferirem em 2 ou menos, ficam as regras, que explicam melhor.
3. Senão, ganha a que tiver menos falsos alarmes.

## Licença

Apache 2.0. Ver [LICENSE](LICENSE).
