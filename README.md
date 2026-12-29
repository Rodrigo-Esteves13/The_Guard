# O Segurança (The Guard)

[![CI](https://github.com/Rodrigo-Esteves13/The_Guard/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Rodrigo-Esteves13/The_Guard/actions/workflows/ci.yml)

Aplicação Android que ajuda pessoas idosas, ou com pouca experiência digital, a reconhecer
burlas por mensagem e a reagir. A análise faz-se no telemóvel e não precisa de internet. Com
consentimento, as mensagens verificadas são guardadas numa base de dados, depois de uma limpeza
que tenta tirar os dados de contacto (ver "Base de dados"). Projeto individual de Tópicos
Avançados de Computação.

**Para avaliar**

- O APK descarrega-se na [página de versões](https://github.com/Rodrigo-Esteves13/The_Guard/releases).
  O APK publicado aí não guarda nem envia mensagens.
  Também se compila com `.\gradlew.bat assembleRelease` (antes, [Preparar](#preparar)).
- Três comandos: `.\gradlew.bat test`, `.\gradlew.bat assembleDebug` e
  `.\gradlew.bat installRelease` (com um telemóvel ou emulador ligado).
- Resultado no teste: o Naive Bayes, que a app usa, detetou 38 de 50 burlas com 5 falsos alarmes
  em 50; as regras, 23 de 50 com 2.
- Ver [Demonstração](#demonstração), [Resultados](#resultados-no-conjunto-de-teste) e
  [Limitações](#limitações).

## Estado

A app tem os três percursos completos. "Isto é burla?" analisa uma mensagem: o Naive Bayes decide
se dá alerta e as regras explicam porquê (ver "Como a app decide e explica"). Mostra os motivos,
lê o resultado em voz alta, ajuda a ligar a um familiar e a enviar-lhe o resultado. "É mesmo da
família?" e "Já caí numa burla" são guias. A app tem também um ecrã que mostra as duas
abordagens lado a lado.

Um registo de avisos (desde a 0.4.0) anota no telemóvel cada "Cuidado: pode ser burla", sem a
mensagem, para se resolver depois e para enviar um resumo à família (ver "Avisos recebidos").

A versão final é a 1.0, desenhada para quem está aflito: copiar a mensagem e abrir a app chega para ver
a resposta, que cabe num só ecrã, e "Voltar ao início" está sempre no mesmo sítio, em baixo (ver
"Usar"). A 1.0.1 corrige três problemas vistos ao usar a 1.0.0 num telemóvel: quem tinha uma cópia
antiga não via o exemplo inicial, "Verificar agora" podia mostrar no ecrã uma palavra-passe copiada, e
a quarta resposta de "O que aconteceu?" ficava escondida.

A avaliação no conjunto de teste **já foi feita, uma única vez**, a 21/12/2026 (ver "Resultados
no conjunto de teste"). Pela regra escrita antes, ficou o Naive Bayes.

## Instalar e correr

### Requisitos

- Android Studio (traz o JDK usado para compilar). Ensaiado com o Android Studio 2026.2.2
  (JDK 25.0.4.1); o projeto pede o JDK 25.
- Android SDK Platform 36.
- A pasta do projeto, e todas as pastas acima dela, sem acentos nem outros caracteres fora do
  ASCII (uma pasta como `Tópicos Avançados` não serve). Com acentos no caminho, o projeto não
  compila em Windows.
- Telemóvel ou emulador com Android 8.0 (API 26) ou superior.
- Internet na primeira compilação, para o Gradle descarregar as dependências.
- Git e um clone do repositório, só para "Confirmar o resultado final". O ZIP do GitHub não chega.

### Preparar

Abrir a pasta no Android Studio configura tudo. Na linha de comandos (PowerShell, Windows),
indicar o JDK e o SDK, ajustando os caminhos se necessário:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
```

### Testar e compilar

```powershell
.\gradlew.bat test
```

```powershell
.\gradlew.bat assembleDebug
```

```powershell
.\gradlew.bat assembleRelease
```

```powershell
.\gradlew.bat lint
```

O `lint` é a análise estática. O Gradle não repete testes que já passaram; para os obrigar a
correr outra vez, juntar `--rerun-tasks`.

Em Linux, macOS ou Git Bash (Windows) usar `sh gradlew` em vez de `.\gradlew.bat`, depois de
indicar o JDK e o SDK. Em Git Bash (em Linux ou macOS, ajustar os dois caminhos):

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"
sh gradlew test
```

Na versão 1.0.1 são 767 testes: 215 no `core` e 552 na `app`.

#### Testes que abrem ecrãs

O mesmo `.\gradlew.bat test` abre ecrãs da app na JVM, sem emulador nem telemóvel, com o
Robolectric e o `ui-test-junit4` do Compose (só em `testImplementation`, por isso nada disto vai
no APK). Estão em `app/src/test/kotlin/com/theguard/ui/screens/`:

| Teste | O que prova |
|---|---|
| `AnalysisScreenTest` | Um alerta mostra o aviso e os motivos; «sem sinais» pede para confirmar por outro canal e nunca diz «seguro» |
| `FamilyCheckFlowTest` | «É mesmo da família?» mantém a pergunta depois de ir ao guia e voltar (a app inteira, com armazéns em memória) |
| `ExitTest` | «Voltar ao início» está preso em baixo em todos os ecrãs menos o início, com letra normal, no dobro e com o telemóvel deitado; com o TalkBack vai no fim do ecrã |
| `OneScreenResultTest` | Num telemóvel de 360 por 640 dp, com a letra medida de verdade, o alerta, o «sem sinais», o início e «É mesmo da família?» mostram sem deslocar o que há para fazer |
| `HomeScreenTest` | «Verificar agora» só aparece com uma cópia por verificar; uma palavra-passe copiada não se mostra, não se analisa nem fica nos avisos, e «Liga-me já» analisa-se; a frase do WhatsApp continua com a letra no dobro |
| `TriageScreenTest` | Num telemóvel de 360 por 800 dp, em português e em inglês, as quatro respostas de «O que aconteceu?» veem-se sem deslocar, e o voltar do telemóvel vai ao resultado |
| `FreshCopyFlowTest`, `FreshCopyTest`, `WaitingCopyTest` | A app inteira verifica sozinha a mensagem acabada de copiar, uma só vez; não o faz com uma cópia curta, com mais de 10 minutos, sem hora ou marcada como senha |
| `ContactPickerTest` | Enquanto os contactos abrem o botão diz-o, e carregar outra vez não os abre duas vezes |
| `KnownScamsScreenTest` | Abrir um cartão muda o estado dito ao TalkBack («Fechado» para «Aberto») e só um fica aberto |
| `SpokenVerdictTest` | O veredito, as três ordens e o último passo do exemplo vão no nome de um painel, que o TalkBack diz |
| `PartTwoTest` | O "nada copiado" que sai ao deixar o início e a pré-visualização sem caracteres invisíveis |
| `TutorialTest` | O exemplo do princípio ao fim: não toca na área de transferência nem guarda nada; a oferta aparece uma vez, também a quem tem uma cópia antiga, e não a quem chega por partilha ou com um texto acabado de copiar; a mensagem do exemplo dá alerta; largar cedo mostra o que faltou, um tremor não conta como falha e rodar não perde o passo |
| `TextSizeTest` | A letra escolhida soma-se à do telemóvel e não passa do dobro |
| `AutoReadTest` | A leitura automática está desligada por omissão, não repete nem lê a mensagem e cala-se com o TalkBack |
| `NewCopyScreenTest` | O botão para verificar a mensagem nova só aparece com texto copiado depois da análise (não com uma imagem), e a hora volta com o resultado guardado |
| `NothingCopiedTest` | Sair da app apaga o aviso de "nada copiado" e deixa a ajuda aberta |
| `HowToListenTest` | A ajuda para copiar ouve-se nos dois ecrãs e fechá-la cala a leitura |
| `TrainingTest` | O treino do princípio ao fim: cada resposta tem o seu título, igual no ecrã e na voz, mantém-se ao rodar; a mensagem seguinte diz "Nova mensagem" e o número |
| `ReadableButtonsTest` | Em 320 dp e com a letra no dobro, tudo o que se carrega tem 48 dp ou mais, cabe na largura, e o botão principal vê-se |
| `SecondPersonScreenTest` | Com zero, uma e duas pessoas guardadas: os botões de ligar e os SMS (sem o link nem o código), o "Não" ao apagar e alvos de 48 dp com a letra no dobro |

Para ver só estes: `.\gradlew.bat :app:testDebugUnitTest --tests "com.theguard.ui.screens.*"`.
Com um JDK recente o Robolectric pode mostrar o aviso "A restricted method in java.lang.System has
been called": é inofensivo e os testes passam na mesma.
Para confirmar que o APK não leva as bibliotecas de teste:
`.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath` não mostra `robolectric`
nem `ui-test`.

Os APK ficam em `app/build/outputs/apk/debug/app-debug.apk` e
`app/build/outputs/apk/release/app-release.apk`. O de entrega é o `release`: o de depuração traz
ferramentas de programação (uma atividade de pré-visualização do Compose que outras apps
podem abrir). O `release` é assinado com uma chave própria, se existir um ficheiro
`keystore.properties` na raiz (fora do git, com `storeFile`, `storePassword`, `keyAlias` e
`keyPassword`); senão, com a chave de depuração do computador, que chega para instalar por APK.
Nenhuma chave de assinatura está no repositório.

### Instalar

O mais simples: no telemóvel, abrir a [página de versões](https://github.com/Rodrigo-Esteves13/The_Guard/releases),
descarregar o ficheiro `.apk` e abri-lo (o Android pede para permitir instalar de fora da loja).
Não precisa de computador nem de compilar nada.

Para instalar o que se compilou, com um telemóvel ligado (depuração USB ativa) ou um emulador aberto:

```powershell
.\gradlew.bat installRelease
```

Se o telemóvel já tiver a versão descarregada da página e a assinatura for outra, é preciso
desinstalá-la primeiro.

Ou copiar `app-release.apk` para o telemóvel e abri-lo.

### Instalar no telemóvel de um familiar

Para quem vai instalar e ensinar. O APK está na [página de versões](https://github.com/Rodrigo-Esteves13/The_Guard/releases).
O telemóvel precisa de Android 8.0 ou superior.

1. Abrir o APK e, quando o Android pedir, permitir a instalação de apps desconhecidas à aplicação
   que o abriu. Depois de instalar, voltar a tirar essa permissão.
2. Abrir "O Segurança" pelo ícone. Na primeira abertura a app pergunta "Vamos experimentar uma
   vez?": carregar em "Experimentar" e fazer o exemplo com a pessoa (não envia nem guarda nada).
   Ao carregar em "Começar", a app pergunta "Quem o ajuda?": escolher com a pessoa quem deve ser
   contactado. A segunda pessoa só se escolhe depois da primeira, em "Outras ajudas", "Definições e língua".
3. Copiar com a pessoa uma mensagem de ensaio (ver o passo 5) e abrir a app: a resposta aparece
   sozinha. Se o exemplo foi saltado, ao voltar ao início a app pergunta então "Quem o ajuda?".
4. Numa versão com base de dados, a app pergunta a seguir se pode guardar as mensagens: convém
   decidir ali, com a pessoa.
5. Mostrar como se copia uma mensagem (os três passos do início e, com mais ajuda, "Não consigo
   copiar"), e experimentar o treino em "Outras ajudas", "Aprender e treinar".
6. Analisar "Bom dia", que dá alerta, e explicar com estas palavras: "Vermelho não quer dizer que é
   burla. Quer dizer: para e confirma comigo. Sem vermelho também não quer dizer que está tudo bem.
   Até um 'bom dia' pode dar vermelho."
7. Dizer que "Ligar a" abre o telefone com o número escrito e que falta carregar no botão de ligar.
   Num alerta, se a primeira pessoa não atender, o botão da segunda está em "Saber mais".
8. Se usou uma aplicação de controlo à distância (AnyDesk, TeamViewer) só para instalar,
   desinstalá-la: enquanto lá estiver, a app mostra um aviso no início.
9. Num telemóvel novo nada passa do antigo (as cópias de segurança estão desligadas de propósito):
   instalar e escolher tudo outra vez.
10. Uma versão nova só instala por cima se tiver a mesma chave de assinatura, por isso usar
    sempre os da página de versões. Se o Android recusar, desinstalar apaga os familiares guardados, a língua
    e o passo do guia. Antes disso, numa versão com base de dados, escolher "Não guardar" com
    internet, ou o que já foi enviado fica lá.

## Demonstração

Com a app instalada, em modo de avião. As mensagens são inventadas para este roteiro e não vêm
dos conjuntos de dados. Nomes dos botões em português. Numa versão com base de dados, depois da
primeira análise a app pergunta se pode guardar as mensagens: escolher "Não guardar".

| Passo | Fazer | Resultado |
|---|---|---|
| 0 | Abrir pelo ícone numa instalação nova, "Experimentar", "Sim, leio bem", pôr o dedo na mensagem a fingir até aparecer "Copiar", "Copiar", "Abrir O Segurança", "Começar" | Acaba com "A app avisava assim:" e o alerta de exemplo |
| 1 | Escrever numa app de notas "Olá, quero ficar com o sofá. Para receber o dinheiro, tem de carregar em aceitar na aplicação MB WAY ainda hoje.", copiar e abrir a app | Sem carregar em nada, "Cuidado: pode ser burla", "Não aceite o pedido." e as outras duas ordens. Em "Saber mais", dois motivos (o do MB WAY e o da pressa) e o conselho "Não aceite o pedido. Para receber dinheiro não tem de aceitar nada." |
| 2 | "Ouvir" | Lê o que está no ecrã, não a mensagem |
| 3 | Copiar "Levas o pão para o jantar?" e voltar à app | "Sem sinais detetados" e, por baixo, "Pode ser burla na mesma" |
| 4 | "Voltar ao início" | Os três passos de copiar, sem botão de verificar: a mensagem copiada já foi verificada. "Não consigo copiar" abre a ajuda com desenhos |
| 5 | Copiar e abrir a app: "Boa tarde, fala do apoio ao cliente. Quando puder, ligue-nos de volta para tratarmos de um assunto seu." | "Cuidado: pode ser burla". Em "Saber mais", só o motivo geral ("O conjunto das palavras é mais comum em burlas") e o conselho de que a app pode estar enganada e de confirmar por um número que já tinha: nenhuma regra dispara, mas o Naive Bayes apanha-a. Com as regras sozinhas escapava |
| 6 | "Já caí numa burla", "Paguei ou enviei dinheiro", avançar até ao passo 3, fechar a app e abrir | Retoma no passo 3 de 6 |
| 7 | "Outras ajudas", "Definições e língua", no fim "Para a demonstração: comparar as duas abordagens", analisar "A sua encomenda está retida. Pague 2 euros hoje em https://envio.example" | As duas dão alerta, com motivos diferentes |
| 8 | Voltar ao início, "Outras ajudas", "Avisos recebidos", "Era burla" num aviso, "Enviar resumo à família" | A lista tem os alertas dos passos 1, 5 e 7 menos o da comparação, sem o texto das mensagens; o resumo sai numerado, com o total |

## Usar

O início tem dois estados. Sem nada por verificar, pergunta "Recebeu uma mensagem estranha?" e mostra,
com desenhos, os três passos: carregar na mensagem e não largar, tocar em "Copiar" (no WhatsApp,
primeiro nos três pontos) e voltar à app. Não há botão de verificar, que se carregava cedo demais. Com
um texto copiado que a app não verificou sozinha, mostra "Já copiou. Agora verifique." e um só botão
grande, "Verificar agora". "Já caí numa burla" está sempre à vista; "Outras ajudas" abre "É mesmo da
família?", "Avisos recebidos", "Aprender e treinar" e as definições.

"Verificar agora" só verifica o que tem forma de mensagem: um link ou pelo menos duas palavras com letras
(cinco, se a cópia vier marcada como senha). O resto (uma palavra-passe, um código, um número) não se
analisa, não aparece no ecrã e não fica nos avisos: a app diz "O que está copiado não parece uma
mensagem.", com os passos de copiar e "Prefiro escrever" logo por baixo.

"Voltar ao início" fica preso em baixo, com o mesmo nome e no mesmo sítio, em todos os ecrãs menos o
início. Nas perguntas que aparecem antes do início, esse botão tem o nome da resposta ("Agora não",
"Mais tarde"). Esconde-se enquanto o teclado está aberto. Com o TalkBack ligado vai no fim do ecrã, para
ele não passar por cima dos botões que ainda não se veem.

A app lembra os ecrãs que abriu, por ordem. O voltar do telemóvel e o botão "Voltar" recuam um ecrã
(do guia para "É mesmo da família?" e daí para o resultado, se foi por aí que se chegou); "Voltar ao
início" esquece o caminho. Na pergunta "O que aconteceu?" não há botão "Voltar", para as quatro
respostas caberem no ecrã; o do telemóvel funciona. O voltar do telemóvel anda ainda um passo para
trás dentro do ecrã: do resultado para a mensagem, de um passo do guia para o anterior (e do primeiro
para a pergunta "O que aconteceu?") e de uma pergunta de "É mesmo da família?" para a anterior. Se o Android fechar
a app (por exemplo no marcador), o caminho e o resultado voltam; a mensagem não, porque nunca fica
guardada, e o ecrã diz-o.

- **Verificar o que copiou:** copiar o texto da mensagem e abrir a app. A resposta aparece sozinha,
  com o início da mensagem por cima, porque pode estar copiado outro texto. O que a app lê ao abrir:
  - vê primeiro só o tipo e a hora da cópia, e só com a app à frente (o Android não deixa de outra
    forma);
  - lê o texto se for uma cópia nova, com menos de 10 minutos, que não esteja marcada como senha.
    O Android 12 ou superior avisa quando isso acontece;
  - só o verifica se tiver pelo menos cinco palavras ou um link. Cada cópia é vista uma vez;
  - não interrompe quem está a escrever, num guia ou noutra ajuda, e não envia nada para a base de
    dados.

  Nos outros casos (cópia curta, antiga, sem hora ou marcada como senha) fica o botão "Verificar
  agora", e o texto só é lido nesse toque. Uma linha desliga tudo isto e volta ao toque:
  `AUTO_CHECK_COPIES`, em `clipboard/FreshCopy.kt`.
- **Copiar outra com um resultado no ecrã:** ao voltar, a app verifica a nova. Se não o fizer
  sozinha (por exemplo, por ser curta), aparece no topo "Copiou outra mensagem? Verificar a nova". Para o saber, a app vê só o tipo
  e a hora da cópia; o texto só é lido no toque.
- **Como copiar:** "Não consigo copiar" (no início) e "Como é que copio a mensagem?" abrem os passos do
  WhatsApp e os das SMS, com desenhos, que se podem ouvir. Com a letra muito grande saem os desenhos e
  ficam as frases. Nas Mensagens da Google também se pode partilhar: carregar na mensagem, tocar nos
  três pontos, em "Partilhar" e em "O Segurança".
- **Avisos recebidos:** depois do primeiro alerta, "Outras ajudas" passa a ter esta linha, com quantos
  faltam resolver. Cada aviso mostra o dia, a hora e até três motivos, e resolve-se com "Era
  burla", "Era verdadeira, confirmei" ou "Já paguei ou dei dados" (que abre o guia). Num aviso resolvido, "Mudar resposta" volta
  a pô-lo por resolver, para emendar um engano, e tira a marca "Partilha aberta". "Enviar resumo
  à família" abre a partilha com um texto numerado e o total; a app só sabe que a partilha foi
  aberta, por isso diz "Partilha aberta" e nunca "Enviado". "Apagar registo" pede confirmação.
  Ficam no máximo 50 avisos. O exemplo, o treino e a comparação não registam nada.
- **Experimentar com um exemplo:** na primeira abertura pelo ícone a app pergunta "Vamos
  experimentar uma vez?" (uma só vez; nunca a quem chega por uma partilha, traz um texto acabado de
  copiar ou tem o guia a meio). Uma cópia com mais de 10 minutos não impede a pergunta.
  Pergunta se as letras se leem bem, mostra o gesto de premir (uma mão que toca na mensagem com o
  indicador e um anel a encher; parado com as animações desligadas), pede para pôr o dedo numa
  mensagem a fingir e deixá-lo ficar e depois escolher "Copiar". Enquanto o dedo lá está, a mensagem
  muda de cor e, no lugar da instrução, aparece uma barra a encher; quem larga cedo lê logo o que
  faltou, e "Não consigo, mostre-me" está à vista desde o início. Depois pede para carregar em
  "Abrir O Segurança". Não toca na área de transferência, não passa pelo detetor e não guarda nada.
  Volta a abrir-se em "Aprender e treinar" e em "Não consigo copiar".
- **Tamanho da letra:** nas definições, "Normal", "Maior" ou "Muito maior". Soma-se ao do
  telemóvel e o total não passa do dobro da letra normal.
- **Ler sozinho:** nas definições, em "Voz", "Sempre, em voz alta" lê cada resultado novo, uma
  vez, sem a mensagem. Com o TalkBack ligado não lê. Quem estiver por perto também ouve.
- **Escrever:** no início, "Não consigo copiar" e depois "Prefiro escrever". Escreve-se no campo e
  carrega-se em "Analisar".
- **Partilhar:** noutra app, selecionar o texto, escolher "Partilhar" e depois "O Segurança".
  Abre logo a análise. Nem todas as apps de mensagens oferecem "Partilhar" para texto.
- **Ouvir:** com um resultado no ecrã, em "É mesmo da família?", num passo de "Já caí numa
  burla", na pergunta "O que aconteceu?" ou na pergunta sobre guardar mensagens, carregar em
  "Ouvir". A ajuda para copiar e o treino também têm este botão. Lê textos da app que estão no ecrã, nunca a mensagem recebida. Usa a voz do
  telemóvel na língua da interface; nas definições pode pedir-se que leia mais devagar e há um
  botão para experimentar a voz. Sem voz, a app avisa e o texto continua no ecrã.
- **O resultado:** cabe num só ecrã: o veredito, três ordens curtas (a primeira muda com a mensagem:
  não abrir o link, não instalar nada, não aceitar o pedido), "Já paguei ou abri o link", que abre o
  guia, "Ouvir", "Saber mais" e, presos em baixo, ligar à família e voltar.
  "Saber mais" abre no mesmo ecrã o conselho conforme o tipo de burla (número novo, ameaça, apoio à
  distância, código ou pedido de MB WAY; só com o motivo geral, avisa que pode estar enganada), os
  motivos, as partilhas, "É mesmo da família?", a mensagem inteira, "Acho que esta mensagem é
  verdadeira" e "Quer fazer queixa?", com os mesmos botões de queixa do guia. "Acho que esta mensagem é
  verdadeira" diz como confirmar (ligar para o número que já tinha) e, se a pessoa carregar em
  "Já confirmei: é verdadeira" e tiver autorizado guardar mensagens, regista essa resposta.
  Sem alerta numa mensagem que foi avaliada,
  diz em grande "Pode ser burla na mesma"; com um link ou com uma regra que disparou (fraca, média
  ou forte), o título é "Não dá para ter a certeza" e as regras aparecem em "Pontos a ter em
  atenção". Uma mensagem noutra língua (inglês, espanhol ou francês), ou cortada por ser muito
  longa, sem alerta, diz "Não consegui avaliar" em vez de "Sem sinais detetados".
- **Ligar a um familiar:** nas definições pode guardar-se um familiar, e passa a haver "Ligar a"
  seguido do nome. Sem isso, "Ligar à família" abre a lista de contactos, e enquanto ela não aparece
  o botão diz "A abrir os contactos…". Em qualquer dos casos a app só abre o marcador com o número: é
  a pessoa que carrega no botão de ligar. No resultado o botão fica preso em baixo.
- **Enviar a um familiar:** abre a partilha do Android com o resultado e a mensagem sem os links,
  emails, códigos e palavras-passe que a app reconhece.
  A pessoa escolhe a quem; a app não envia nada sozinha. Com um familiar guardado, há também
  "Enviar SMS a" seguido do nome: abre a app de mensagens para esse número, com o mesmo texto,
  sem permissões (a pessoa carrega em enviar). Sem app de mensagens, diz o que fazer.
- **Quem o ajuda?:** no início, ao voltar de um resultado na mesma utilização ou ao carregar em
  "Começar" no fim do exemplo: "Escolha uma pessoa de confiança. O botão para lhe ligar fica logo à mão. Ninguém é avisado.", com
  "Escolher agora" (o mesmo seletor das definições) ou "Mais tarde". Depois de escolher, mostra quem ficou e
  "Continuar". Depois de uma das duas respostas não volta a aparecer, e não aparece a quem já tem
  familiar guardado. Nunca aparece ao abrir a app, nem quando ela volta do fundo, nem por cima do
  resultado.
  Trocar o familiar nas definições pergunta primeiro.
- **Segunda pessoa (opcional):** com a primeira guardada, as definições mostram por baixo "Segunda
  pessoa", "Para ligar quando o primeiro familiar não atender". Escolher, trocar e apagar funcionam como na
  primeira, com as mesmas perguntas. Com duas guardadas, onde se liga à primeira (resultado, "É
  mesmo da família?", guia) há também "Ligar a" seguido do nome dela; no resultado está em
  "Saber mais", porque o botão preso em baixo é só o da primeira. No resultado há um "Enviar SMS a" para
  cada uma, nunca os dois números numa só mensagem. A mesma pessoa não pode ser guardada duas
  vezes (o número compara-se sem espaços nem indicativo). Apagar a primeira com uma segunda
  guardada faz da segunda a primeira. Com zero ou uma pessoa, os ecrãs são os de antes. Não há
  contas nem aviso automático.
- **Aprender e treinar:** ecrã fixo, sem internet. "Treinar" mostra seis mensagens do conjunto de
  desenvolvimento, quatro burlas e duas verdadeiras: a pessoa escolhe "Desconfio" ou "Parece
  normal" e a app diz o que era (o título muda com a resposta, sem "certo" nem "errado"), o sinal
  e o que fazer, sem pontuação e sem guardar nada
  (`training/Training.kt`). Por baixo, "Burlas que andam por aí", com oito tipos de burla por mensagem
  comuns em Portugal (olá pai, MB WAY, encomenda retida, banco, reembolso, fatura em atraso, falso
  apoio técnico, investimento). Cada cartão abre e fecha (um de cada vez) e diz como aparece, um
  exemplo inventado, o sinal para desconfiar e o que fazer. O ecrã acaba com o botão para "Já caí
  numa burla". Lista em `scams/KnownScams.kt`, textos em
  `strings.xml` (português e inglês), testada em `KnownScamsTest`.
- **É mesmo da família?:** começa por ligar: uma frase a dizer a quem e, logo a seguir, o botão. Depois
  de "Já liguei", uma pergunta de cada vez (atendeu, foi essa pessoa que pediu) e um resultado.
- **Já caí numa burla:** começa por "O que aconteceu?", com as quatro respostas à vista, e mostra só
  os passos que fazem falta (de 5 a 8), um de cada vez. A app lembra a resposta e o passo, mesmo
  depois de fechada. Há botões para abrir o marcador e ligar ao banco, para marcar a Linha Internet
  Segura (800 219 090) e para abrir a Queixa Eletrónica. No passo de pedir ajuda, quem não quer falar com a família tem também o
  botão da Linha Internet Segura.
- **Controlo remoto:** se o telemóvel tem uma aplicação de controlo à distância conhecida
  (AnyDesk, TeamViewer QuickSupport ou Host, AirDroid e as suas versões de apoio e empresa,
  Splashtop SOS, Zoho Assist, RustDesk), há um aviso no início, no resultado de uma mensagem que
  fale disso (com alerta ou sem ele) e no passo "Se instalou uma aplicação". Não encontrar nenhuma não aparece como boa
  notícia: nada se mostra.
- **Duas abordagens:** no fim das definições, "Para a demonstração: comparar as duas abordagens".
  Mostra a mesma mensagem analisada pelas regras e pelo Naive Bayes, cada uma sozinha, com os
  motivos de cada uma (no Naive Bayes, as palavras) e se concordam. É para a demonstração do
  projeto. O ecrã diz que, em "Isto é burla?", o Naive Bayes decide e as regras explicam. O Naive
  Bayes vem já treinado num ficheiro de contagens de palavras (ver abaixo).
- **Link na mensagem:** com alerta, a primeira ordem é não abrir o link; sem alerta, um aviso vermelho
  pede o mesmo. O endereço não é aberto, mostrado à parte nem avaliado.
- **Definições e língua:** por esta ordem, o tamanho da letra, a voz, o familiar a quem ligar, o
  aspeto, português ou inglês, se as mensagens são guardadas (quando há base de dados), como são
  tratados os dados e informação sobre a app.

### Aspeto

Letra grande, botões largos e contraste alto. A app abre em claro, mesmo com o telemóvel em modo escuro; nas definições, "Aspeto", pode escolher-se "Escuro". Cada percurso tem um
desenho próprio, e o resultado tem um triângulo no alerta e uma interrogação quando não há
sinais, para não depender só da cor. Com a letra muito grande (1,5 vezes ou mais) esses dois
desenhos saem e fica o título, que diz o mesmo. Não há verde nem visto de aprovação. Os ecrãs, os
resultados e os passos do guia aparecem suavemente; com as animações desligadas no telemóvel,
aparecem de imediato.

### Acessibilidade

- A letra segue o tamanho escolhido no telemóvel. Com a letra muito grande (1,5 vezes ou mais),
  os desenhos dos cabeçalhos e dos passos de copiar escondem-se, para o texto ter largura. As frases
  ficam todas.
- Em ecrãs largos (tablet ou telemóvel deitado) o texto fica numa coluna ao centro.
- Os dois guias e o resultado têm leitura em voz alta, sem precisar de nenhum leitor de ecrã.
- Para o TalkBack: cada ecrã tem nome, os títulos são cabeçalhos, o resultado é anunciado
  quando aparece e, nas duas abordagens, cada cartão é um bloco à parte.
- Verificação manual a 27/12/2026, na 1.0.0, num emulador temporário (Android 16, 360 por 640 dp):
  copiar nas Mensagens da Google e abrir a app deu o alerta sozinho, ou «Sem sinais detetados» numa
  mensagem normal; com uma cópia curta ou antiga apareceu «Verificar agora». Partilhar a SMS também
  resultou. Viram-se o início, a ajuda, o alerta e «É mesmo da família?» com a letra no dobro, no
  escuro e em inglês; em 320 dp e com o telemóvel deitado, o início e o alerta. Instalada por cima
  da 0.4.0, manteve o familiar e os avisos.
  Com o TalkBack e o gesto de deslizar, o alerta que se abre sozinho é dito em voz alta e os botões
  seguem a ordem do ecrã. Com a barra de baixo presa saltava dois botões em «É mesmo da família?»;
  por isso, com o TalkBack ligado, a barra vai no fim do ecrã. Ficam paragens vazias, sem nada para
  dizer, nos sítios onde a app escreve avisos mais tarde.
- Verificação manual a 20/12/2026, numa versão anterior, num emulador temporário (Android 16, português), com o texto
  que o TalkBack diz mostrado no ecrã: ao abrir um ecrã diz o nome dele («O Segurança»); cada
  botão diz o nome e «Button»; cada cartão de «Burlas que andam por aí» diz o nome e «Fechado»,
  e ao abrir diz «Aberto» (e «Fechado» ao fechar). A rotação mantém a pergunta de «É mesmo da
  família?», o resultado e os cartões. Com a letra a 2,0 em 320 dp o alerta, a lista de burlas e o
  botão de ligar preso no fundo leem-se por inteiro; os botões de várias linhas ficavam em forma de
  balão e passaram a ter cantos fixos. Duas partilhas seguidas: a segunda substitui a primeira, com
  a sua própria mensagem. Numa janela de meia altura (modo livre) com a letra a 2,0 o alerta e o
  botão de ligar vêem-se. **Por ver:** os gestos de deslizar do TalkBack (andou-se com o teclado,
  por isso não se confirmou a navegação por cabeçalhos), o ecrã dividido a sério (o emulador
  trouxe só o modo livre) e tudo num telemóvel verdadeiro.

### Línguas

A interface está em português e em inglês. Até se escolher, segue a língua do telemóvel: inglês
se o telemóvel estiver em inglês, português nos outros casos testados (`pt-PT`, `pt-BR` e
`fr-FR`). Escolhe-se na app, em "Definições e língua" (no Android 13 ou superior, também nas
definições do telemóvel). **A deteção é só de mensagens em português**, nas duas línguas: a
versão inglesa traduz os botões, os motivos, os guias e a voz, e diz isso no ecrã de análise.
Uma mensagem que pareça inglês, espanhol ou francês leva um aviso.
Em inglês a app chama-se "The Guard".

### Privacidade

A app só pede as duas permissões normais da internet, que o Android não pergunta a ninguém, e só as
usa para a base de dados. A mensagem analisada não é registada. Ao abrir, a app pode ler o texto acabado de
copiar, nas condições de "Verificar o que copiou"; dele só guarda a hora da cópia. No Android 13 ou superior a mensagem não
aparece na miniatura dos ecrãs recentes. Sem consentimento (ou sem base de dados), a mensagem fica
só em memória. Só sai do telemóvel se a pessoa carregar em "Enviar a um familiar" e escolher a quem,
ou em "Enviar SMS a" e a enviar na app de mensagens: vai sem os links, emails, códigos e
palavras-passe que a app reconhece, mas os nomes e os telefones ficam. A app não lê a lista de
contactos: o Android só entrega o contacto que a pessoa escolher. No telemóvel fica o passo do guia
"Já caí numa burla", a língua, o aspeto, o tamanho da letra, a velocidade da voz e a leitura
automática, as perguntas do início já respondidas, o familiar ou os dois familiares guardados nas
definições (nome e número), a indicação de que já se verificou uma mensagem (sem o texto), a
resposta sobre guardar mensagens e, para quem disse que sim, o que está descrito em "Base de dados".
Do registo de avisos ficam a hora, os identificadores das regras, a resposta da pessoa e se a
partilha foi aberta: nunca o texto, números, nomes ou links (`IncidentLogTest`). Nada disto vai para
cópias de segurança. As aplicações de controlo remoto são procuradas só pelos nove identificadores
da lista, declarados um a um no manifesto, e o resultado não é guardado; a app não vê as outras
aplicações do telemóvel. O teclado do telemóvel pode aprender o que se escreve no campo da mensagem,
o que a app não controla; colar a mensagem evita-o. A voz é um serviço do telemóvel, que pode
precisar de internet se não tiver instalada a voz da língua da interface.

## Como a app decide e explica

O ecrã "Isto é burla?" usa um detetor feito de dois (`ExplainedDetector`, no `core`; escolhido em
`app/.../detect/ChosenApproach.kt`):

- **Decide o Naive Bayes**, sem nada mudado: dá alerta exatamente nas mesmas mensagens que o
  Naive Bayes medido no teste. Por isso os números do teste valem para o alerta da app. O título
  sem alerta não foi medido no teste: no desenvolvimento, por validação cruzada, cerca de metade
  das legítimas sem alerta mostra "Não dá para ter a certeza", e também 18 das 19 burlas que
  escapam.
- **Explicam as regras.** Com alerta, os motivos são as regras que dispararam; se nenhuma
  disparou, aparece o motivo geral "O conjunto das palavras é mais comum em burlas". Sem alerta,
  as regras que dispararam aparecem em "Pontos a ter em atenção" e o título é "Não dá para ter a
  certeza" (nunca "Sem sinais detetados" se há sinais). Se o Naive Bayes não conhece nenhuma
  palavra, aparece só esse aviso e o título "Não consegui avaliar".
- Nenhum motivo mostrado tem palavras da mensagem: são sempre textos fixos das regras ou do Naive
  Bayes. A recolha (com autorização) continua a guardar só identificadores de regras.
- Os avisos do link, do MB WAY e das aplicações de controlo à distância vêm das regras e
  aparecem com alerta ou sem ele.

Não se escolheu dar alerta quando qualquer das duas dispara: seria uma terceira abordagem,
escolhida depois de ver os resultados do teste, e não teria medida honesta.

### Casos documentados com o detetor da app

Correm com `.\gradlew.bat test` (`AppDetectorTest`, `ExplainedDetectorTest`, `ResultTextTest`,
`AnalysisScreenTest`).

| Caso | Mensagem | Resultado |
|---|---|---|
| Igual ao Naive Bayes | as 200 de desenvolvimento | o mesmo veredito em todas (`AppDetectorTest`, `ExplainedDetectorTest`) |
| Normal: burla típica | "Ola, mudei de numero. Guarda este contacto. Preciso de dinheiro urgente." | alerta, com os motivos do número novo e da pressa |
| Falha: burla que o Naive Bayes deixa escapar | A0-067 do desenvolvimento (saldo promocional com link) | sem alerta; "Não dá para ter a certeza" com os pontos de atenção do link, da pressa e do dinheiro |
| Alerta só com o motivo geral | A0-030 do desenvolvimento (burla calma; o modelo foi treinado com ela e, sem a ter visto, não daria alerta) e a mensagem 5 da demonstração | alerta com "O conjunto das palavras é mais comum em burlas" e o conselho de que a app pode estar enganada; explica pouco |
| Falso alarme | "Querida avó, estou com saudades. Quando é que posso ir aí lanchar contigo?" (inventada; no desenvolvimento o Naive Bayes não tem falsos alarmes, porque foi treinado nelas) | alerta, só com o motivo geral |
| Limite: vazia, só emoji | | não analisada, com o motivo |
| Limite: muito longa | uma frase normal repetida até passar dos 5000 caracteres | sem alerta, "Não consegui avaliar tudo" |
| Limite: inglês | "Your package is waiting. Pay the customs fee today." | o Naive Bayes não conhece as palavras: "Não consegui avaliar" |

## Detetor por regras

Cada regra tem um identificador, um motivo em linguagem simples, um peso (`WEAK` 1 ponto,
`MEDIUM` 2, `STRONG` 3) e a forma de procurar. Os pontos das regras que disparam somam-se: a
partir do limiar (`RuleDetector.ALERT_THRESHOLD`) a mensagem dá alerta com os motivos. Abaixo
do limiar não há alerta, e nunca se diz "segura". O título é "Sem sinais detetados" quando nada
disparou, "Não dá para ter a certeza" quando há um sinal fraco ou um link, e "Não consegui avaliar"
quando a mensagem parece de outra língua ("Não consegui avaliar tudo" se foi cortada). As regras
estão em `core/src/main/kotlin/com/theguard/core/rules/RuleBook.kt` e só procuram no texto: não
analisam sites, domínios nem endereços.

Na app, as regras já não decidem: dão os motivos (ver "Como a app decide e explica"). O que se
segue descreve as regras sozinhas, como foram medidas e como aparecem na arena.

A app mostra o motivo na língua da interface, a partir do identificador da regra. Mudar um
motivo é mudá-lo em `RuleBook.kt` e em `values/strings.xml` (`reason_...`), e rever o inglês em
`values-en/strings.xml`; uma regra nova precisa também de uma linha em `SignalText.kt` e do
identificador na lista de `firestore.rules`, que depois se publica outra vez. Os testes
`SignalTextTest`, `TranslationTest` e `FirestoreRulesTest` falham se algum destes ficheiros ficar
para trás.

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
| `has-link` | fraca | existe um link, com ou sem `http` (o endereço não é analisado) |
| `urgency` | fraca | pressa para agir |
| `money` | fraca | valores em euros ou formas de pagar |

Casos limite tratados antes das regras: mensagem vazia ou só com emoji ou símbolos (não é
analisada), muito longa (só os primeiros 5000 caracteres, com aviso) e noutra língua (inglês,
espanhol ou francês: aviso de que a deteção só foi feita para português). Caracteres invisíveis, espaços especiais e letras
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
| Falha: pedido MB WAY dito de outra forma ("só tem de aceitar o pedido") | escapa, só o sinal fraco do dinheiro | `RuleScenariosTest` |
| Limite: só um sinal fraco | sem alerta, sinal registado | `RuleScenariosTest` |
| Limite: aviso verdadeiro, urgente, com ligação e pagamento | falso alarme | `RuleScenariosTest` |
| Limite: avisos sobre códigos e palavras de ameaça em contexto comum | sem alerta | `RuleScenariosTest` |
| Limite: vazia, só emoji | não analisada, com o motivo | `MessageAnalyzerTest` |
| Limite: muito longa, inglês | analisada com aviso; sem alerta, o título diz que não conseguiu avaliar | `MessageAnalyzerTest`, `ResultTextTest` |

## Detetor Naive Bayes

Escrito de raiz, sem bibliotecas. Treinar é contar as palavras das burlas e das mensagens
legítimas. Cada palavra vale `ln P(palavra | burla) - ln P(palavra | legítima)`, com suavização
"mais um"; a mensagem é burla se a soma, com o ponto de partida do treino, passar de 0.

- Cada link conta como uma só marca (o endereço não é aprendido) e cada número como outra. A
  definição de link é a mesma das regras e do aviso do ecrã (`Links.kt`).
- Palavras nunca vistas são ignoradas. Sem nenhuma palavra conhecida, não há alerta e o motivo
  diz que a mensagem não foi reconhecida.
- Os motivos são as até três palavras que mais puxam para burla. Só se veem em "Duas
  abordagens": em "Isto é burla?" os motivos vêm das regras.
- Usa a mesma interface `Detector` que as regras, por isso a avaliação trata as duas da mesma
  maneira. É o Naive Bayes que decide no ecrã "Isto é burla?".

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
A escolha fez-se com o conjunto de teste, numa única execução.

### Resultados no conjunto de teste

A execução única **já foi feita**, a 21/12/2026, no commit `64d1fba`. Os números são os de
`resultados/teste.txt`, copiados sem arredondar. 100 mensagens (50 burlas, 50 legítimas, 20
difíceis: 10 de cada), escritas por três autores (A1, A2, A3) que não escreveram o
desenvolvimento. O Naive Bayes foi treinado nas 200 de desenvolvimento.

| Teste | Regras | Naive Bayes |
|---|---|---|
| Burlas detetadas | 23 de 50 (46,0%) | 38 de 50 (76,0%) |
| Falsos alarmes | 2 de 50 (4,0%) | 5 de 50 (10,0%) |
| Difíceis: burlas detetadas | 2 de 10 (20,0%) | 5 de 10 (50,0%) |
| Difíceis: falsos alarmes | 2 de 10 (20,0%) | 1 de 10 (10,0%) |
| Precisão | 92,0% | 88,4% |
| F1 | 61,3% | 81,7% |
| Exatidão | 71,0% | 83,0% |
| Sem nenhuma palavra conhecida | | 0 |
| Tempo por mensagem (no computador) | 77 microssegundos | 50 microssegundos |

Matrizes de confusão (linhas: o que a mensagem é; colunas: o que a abordagem disse):

| Regras | com alerta | sem alerta |
|---|---|---|
| burla | 23 | 27 |
| legítima | 2 | 48 |

| Naive Bayes | com alerta | sem alerta |
|---|---|---|
| burla | 38 | 12 |
| legítima | 5 | 45 |

Onde diferem: só as regras acertam em 10 mensagens, só o Naive Bayes em 22, e as duas erram em 7
(A1-14, A2-05, A2-16, A3-07, A3-10, A3-11, A3-14, todas burlas que escapam). A lista completa, só
com identificadores, está no relatório.

**Decisão, pelo passo 1 da regra escrita antes do teste:** fica o Naive Bayes. Deteta 15 burlas a
mais (38 contra 23) com 3 falsos alarmes a mais (5 contra 2), dentro do limite de 5. A hipótese
inicial tinha duas partes. A primeira, o Naive Bayes deteta mais, confirmou-se no teste (38 contra
23). A segunda, as regras explicam melhor, não foi medida: só se sabe que a forma é diferente (uma
frase com o risco contra palavras soltas). A app usa o Naive Bayes para decidir e as regras para
explicar.

**Porque é que as regras caíram de 90% para 46%.** No desenvolvimento as regras apanhavam 90 de 100
burlas, mas foram afinadas a olhar para essas mesmas frases. As expressões foram escritas a partir
delas, de variantes e de fontes públicas, e medidas só aí: perto de metade não aparece em nenhuma
mensagem de desenvolvimento. As mensagens de teste foram escritas por outras pessoas, com outras
palavras, e as expressões não as encontram. Nos casos difíceis apanharam só 2 de 10. O Naive Bayes
caiu menos (81% para 76%) porque o seu número de desenvolvimento já vinha de validação cruzada,
isto é, de mensagens que não tinha visto no treino.

**O que os números não dizem:**

- São 100 mensagens e três autores: cada mensagem vale 2 pontos percentuais. Com outros autores
  os números seriam outros.
- O desenvolvimento foi escrito por uma só pessoa.
- As mensagens de teste foram vistas antes de haver regras, ao serem copiadas para `data/teste/` a
  29/11. As regras foram escritas depois, só com o desenvolvimento, mas o teste não ficou
  perfeitamente isolado.
- Antes de congelar o teste, seis mensagens quase iguais às de desenvolvimento foram reescritas
  pelos autores. Isto torna o teste mais exigente.
- Os tempos são do computador, não do telemóvel.

### Execução no conjunto de teste

Correu uma só vez, a 21/12/2026, com os detetores já fechados. Fica aqui como foi feita, para se
poder confirmar (ver "Confirmar o resultado final"). Os dois commits de 06/12 com "single final
test run" no título criaram o comando; não o correram.


```powershell
.\gradlew.bat :core:finalEvaluation -Pconfirmar=sim
```

Treina o Naive Bayes só no desenvolvimento, mede as duas abordagens no teste, aplica a regra de
decisão e guarda o relatório em `resultados/teste.txt`, com contagens e identificadores, nunca o
texto. Não corre sem a confirmação, com alterações sem commit, se o relatório já existir, ou se
o teste não tiver 50 burlas, 50 legítimas, 20 casos difíceis e pelo menos 3 autores que não escreveram o
desenvolvimento. Nenhuma outra tarefa (`test`, `build`) a corre.

Regra de decisão, escrita antes da execução (`DecisionRule`), por esta ordem:

1. Se uma abordagem detetar pelo menos 3 burlas a mais sem ter mais de 5 falsos alarmes a mais,
   é a escolhida.
2. Senão, se os falsos alarmes diferirem em 2 ou menos, ficam as regras, que explicam melhor.
3. Senão, ganha a que tiver menos falsos alarmes.

### Confirmar o resultado final

A execução final cria `resultados/teste.txt`, com a data, o commit do código, o último commit que
alterou o teste, as medidas e a decisão. No repositório de trabalho o comando recusa correr outra
vez, porque o ficheiro já existe. Para confirmar os números é preciso o Git e um clone do
repositório (com o ZIP do GitHub o comando recusa). Fazer uma cópia no commit escrito em "Versão
do código", onde o relatório ainda não existia:

```powershell
git clone . ..\confirmar
```

```powershell
cd ..\confirmar
```

Trocar `COMMIT` pelo identificador que está no relatório:

```powershell
git checkout COMMIT
```

```powershell
.\gradlew.bat :core:finalEvaluation -Pconfirmar=sim
```

As contagens, a decisão e os identificadores das mensagens falhadas têm de ser os mesmos. Só a
data e os tempos mudam.

## Casos da aplicação

Com `.\gradlew.bat test` (`SharedInputTest`, `AnalysisViewModelTest`, `SpeakerTest`,
`FamilyCallTest`, `ResultTextTest`, `ScamGuideTest`, `NavigationViewModelTest`,
`RemoteControlAppsTest`, `ManifestTest`, `ArenaViewModelTest`, `BundledArenaTest`,
`StringsTest`, `TranslationTest`, `SignalTextTest`, `GuardColorsTest`, `SpokenGuidesTest`,
`AlertAdviceTest`, `BackActionTest`, `SavedRelativeTest`, `OutgoingShareTest`, os testes dos
guias e `BuildConfigurationTest`) e à mão, num telemóvel
ou emulador com a app instalada. Os casos de análise começam em "Isto é burla?" com o campo à vista ("Prefiro escrever"; nomes dos botões em português):

| Caso | Passos | Resultado esperado |
|---|---|---|
| Normal | Escrever "mudei de número, guarda este" e carregar em "Analisar" | "Cuidado: pode ser burla", com o motivo |
| Sem sinais | Escrever "Levas o pão para o jantar?" e analisar | "Sem sinais detetados", pede confirmação |
| Vazia | Analisar com o campo vazio | Pede para colar ou escrever |
| Só emoji | Analisar só com emoji | Diz que não há palavras |
| Muito longa | Colar um texto com mais de 5000 caracteres | Analisa o início e avisa; sem alerta, o título é "Não consegui avaliar tudo" |
| Copiar e abrir | Copiar uma mensagem noutra app e abrir "O Segurança" | O resultado aparece sozinho, com o início da mensagem por cima; rodar ou sair e voltar não a verifica outra vez (`FreshCopyFlowTest`) |
| Nada copiado | Abrir a app sem texto copiado | Os três passos de copiar, sem "Verificar agora" (`HomeScreenTest`) |
| Cópia curta | Copiar "Olá avó" noutra app e abrir | "Já copiou. Agora verifique." e "Verificar agora"; nada é verificado sem o toque (`FreshCopyTest`, `WaitingCopyTest`) |
| Cópia antiga | Copiar uma mensagem, esperar mais de 10 minutos e abrir | "Já copiou a mensagem?", com "Verificar agora" e "Ainda não copiei" (`HomeScreenTest`) |
| Cópia antiga numa instalação nova | O mesmo, com a app acabada de instalar | Primeiro "Vamos experimentar uma vez?"; depois de "Agora não", "Já copiou a mensagem?" (`TutorialTest`) |
| Cópia que não é mensagem | Copiar "Tr0ub4dor&3" (inventada), abrir a app e carregar em "Verificar agora" | "O que está copiado não parece uma mensagem.", com os passos de copiar e "Prefiro escrever"; a palavra-passe não aparece (`HomeScreenTest`) |
| Cópia que desapareceu | Com "Verificar agora" à vista, o Android apagar o que estava copiado, e carregar | "Não há texto copiado. Copie primeiro a mensagem." e a ajuda aberta (`NothingCopiedTest`) |
| Saída sempre à vista | Percorrer todos os ecrãs, também com a letra no dobro e deitado | "Voltar ao início" preso em baixo, menos no início (`ExitTest`) |
| Exemplo | Instalar de novo, abrir pelo ícone, "Experimentar" e seguir os passos | Acaba com o aviso de exemplo; o que estava copiado continua lá (`TutorialTest`) |
| Letra maior | No primeiro passo do exemplo, "Quero maior" | A letra cresce logo; no máximo o botão sai (`TutorialTest`) |
| Ler sozinho | Em "Definições e língua", "Sempre, em voz alta", e verificar uma mensagem | Lê o resultado sem tocar em nada; ao voltar ao ecrã não repete (`AutoReadTest`) |
| Copiar outra mensagem | Com um resultado no ecrã, ir a outra app, copiar uma mensagem e voltar | A nova é verificada; se for curta, no topo aparece "Copiou outra mensagem? Verificar a nova" (`FreshCopyFlowTest`, `NewCopyScreenTest`) |
| Aviso depois de sair | Com o aviso "Não há texto copiado" no ecrã, sair da app e voltar | O aviso já não está; a ajuda continua aberta (`NothingCopiedTest`) |
| Ouvir a ajuda | Abrir "Não consigo copiar" e carregar em "Ouvir" | Lê os passos; fechar a ajuda cala (`HowToListenTest`) |
| Resposta no treino | Em "Treinar", responder "Parece normal" à primeira mensagem | "Esta era uma burla. Da próxima vez, repare neste sinal." (`TrainingTest`) |
| Partilha repetida | Partilhar duas mensagens seguidas | Mostra sempre a última |
| Rotação | Rodar o ecrã com um resultado visível | O resultado mantém-se |
| App fechada pelo sistema | Num alerta, abrir o marcador, fechar a app com `adb shell am kill com.theguard` (ou o sistema) e voltar | O mesmo ecrã, com o resultado e o aviso de que a mensagem não fica guardada (`AnalysisViewModelTest`, `SavedResultTest`); sem resultado, o ecrã vazio |
| Voltar por ecrãs | Num alerta, "É mesmo da família?", responder "Já liguei" e "Sim, atendeu", depois "Já enviei dinheiro ou códigos" (guia); voltar três vezes | Guia, família na pergunta em que ficou, resultado; outra vez, a mensagem. "Voltar ao início" vai ao início de qualquer ecrã (`NavigationViewModelTest`; a pergunta que se mantém é verificação manual) |
| Ouvir | Com um resultado, carregar em "Ouvir" | Lê o que está no ecrã; "Parar" cala |
| Voz indisponível | Desativar o serviço de voz nas definições e carregar em "Ouvir" | Avisa que não conseguiu ler; o texto fica no ecrã |
| Resultado novo a meio | Com a voz a ler, limpar ou analisar outra mensagem | A leitura para |
| Ligar | Carregar em "Ligar à família" e escolher um contacto | O botão diz "A abrir os contactos…" até a lista aparecer (`ContactPickerTest`); depois abre o marcador com o número |
| Familiar guardado | Em "Definições e língua", "Escolher um familiar"; depois analisar uma burla | No fundo do alerta há "Ligar a" com o nome, que abre o marcador |
| Enviar a um familiar | Com um resultado, "Saber mais" e "Enviar a um familiar" | Abre a partilha; o texto leva o resultado e a mensagem sem os links e os códigos que a app reconhece (`OutgoingShareTest`) |
| Quem o ajuda? | Instalar de novo, verificar uma mensagem e voltar ao início | Aparece "Quem o ajuda?" com "Escolher agora" e "Mais tarde"; nunca por cima do resultado (`FirstResultTest`) |
| Abrir a app | Verificar uma mensagem, fechar a app sem voltar ao início e abrir outra vez | Mostra o início com os passos de copiar, sem perguntas (`FirstResultTest`) |
| Voltar no exemplo | A meio do exemplo, usar o voltar do telemóvel; no primeiro passo, "Quero maior" e "Mais pequena" | Recua um passo e no primeiro sai; a letra volta ao que era (`TutorialTest`) |
| Sem sinais e família | Analisar "Olá mãe, já saí do trabalho e vou a caminho.", "Saber mais" e "É mesmo da família?" | Abre a verificação; voltar encontra o resultado (`ResultHelpTest`) |
| Letra grande no resultado | Letra no máximo, verificar uma mensagem | Uma linha com o início da mensagem por cima do veredito; o TalkBack não a lê (`ResultHelpTest`) |
| Sem falar com a família | No guia, passo "Peça ajuda a alguém de confiança" | Há o botão da Linha Internet Segura, que abre o marcador (`ResultHelpTest`) |
| Mais tarde | Em "Quem o ajuda?", carregar em "Mais tarde"; fechar e abrir a app | Mostra o início e o passo não volta; o familiar continua nas definições (`HelperViewModelTest`) |
| Escolher agora | Em "Quem o ajuda?", "Escolher agora" e escolher um contacto com número | Guarda-o, mostra "Guardado:" com o nome e "Continuar", e o passo não volta; "Ligar a" já leva o nome |
| Já tem familiar | Com um familiar guardado nas definições antes da primeira mensagem, verificar e voltar ao início | Não aparece "Quem o ajuda?" |
| Enviar SMS | Com familiar guardado, num resultado, "Saber mais" e "Enviar SMS a" com o nome | Abre a app de mensagens para o número guardado, com o texto da partilha escrito e por enviar (`OutgoingSmsTest`) |
| Segunda pessoa | Com um familiar guardado, em "Definições e língua", "Segunda pessoa", "Escolher a segunda pessoa" e um contacto com outro número | Fica guardada; no alerta, em "Saber mais", há "Ligar a" com o nome dela e "Enviar SMS a" para cada uma (`SecondPersonScreenTest`) |
| Segunda igual à primeira | Escolher como segunda o mesmo contacto da primeira | Diz "Esse número já está guardado" e não guarda (`SavedRelativeTest`) |
| Apagar a primeira | Com duas pessoas, "Apagar este familiar" e "Sim, apagar" | A pergunta avisa que a segunda passa a primeira; depois a segunda é a primeira e a segunda fica por escolher |
| SMS a cada uma | Com duas pessoas, carregar em cada "Enviar SMS a" | Abre a app de mensagens para o número dessa pessoa, nunca para os dois |
| Sem app de SMS | Telemóvel sem app de mensagens, "Enviar SMS a" | Diz para usar "Enviar a um familiar" ou ligar; a app não fecha (não visto no emulador) |
| Trocar o familiar | Nas definições, "Escolher outro familiar" | Pergunta "Trocar este familiar por outra pessoa?"; "Não, voltar atrás" deixa tudo igual (verificação manual: `SavedRelativeTest` só cobre o começo da troca, `startChange`) |
| Burlas que andam por aí | No início, "Outras ajudas", "Aprender e treinar", abrir um cartão, abrir outro, ir a "Já caí numa burla" e voltar | Só um cartão aberto de cada vez; o TalkBack diz "Aberto" ou "Fechado" (`KnownScamsScreenTest`); voltar do guia regressa à lista (`NavigationViewModelTest`, `KnownScamsTest`; o resto é verificação manual) |
| Premir no exemplo | No passo de premir, largar logo; depois pôr o dedo e deixá-lo, a tremer um pouco | Diz "Largou cedo..."; com o dedo em cima, "Isso, não largue…" e a barra; no fim, "Copiar" |
| Exemplo sem animações | Desligar as animações do telemóvel e abrir o passo de premir | O dedo aparece parado sobre a mensagem, com o anel cheio |
| Treino | "Aprender e treinar", "Treinar" e responder às seis mensagens | Explica cada uma sem pontuação nem "errado". "Ver outra mensagem" faz sair a anterior e entrar a nova de lado, com "Nova mensagem" e "2 de 6" no cimo; na última o botão diz "Acabar o treino". No fim, "Treinar outra vez" e "Voltar" (`TrainingTest`) |
| Telemóvel em modo escuro | Pôr o telemóvel em modo escuro e abrir a app | Abre clara; "Escuro" nas definições escurece-a (`AppearanceTest`) |
| Como copiar | No início, "Não consigo copiar" | Os passos do WhatsApp e os das SMS, com desenhos; com a letra no dobro, só as frases |
| Contacto sem número | Escolher um contacto sem número | Explica e deixa escolher outro |
| Sem app de contactos | Telemóvel sem lista de contactos | Abre o marcador vazio |
| Triagem do guia | Em "Já caí numa burla", carregar em "Só respondi ou abri um link, sem dar dados" | Cinco passos, sem os do banco, do aparelho e das palavras-passe |
| App fechada a meio do guia | No guia ("Paguei ou enviei dinheiro"), avançar até ao passo 3, fechar a app nos recentes e abrir outra vez | O início diz "Parou no passo 3 de 6"; o guia abre no passo 3 e oferece recomeçar |
| Terminar o guia | Carregar em "Terminar" no último passo | Volta ao início; o guia recomeça na pergunta |
| Do alerta para o guia | Num alerta, carregar em "Já paguei ou abri o link" | Abre o guia; o voltar do telemóvel regressa ao resultado |
| Acho que é verdadeira | Num alerta, "Saber mais", carregar em "Acho que esta mensagem é verdadeira" e depois em "Já confirmei: é verdadeira" | Mostra como confirmar e depois o agradecimento (nunca "seguro"); com autorização, o documento recebe "não é burla" e o início não volta a perguntar por essa mensagem. Uma mensagem nova volta ao primeiro botão |
| Apoio e queixa | No passo "Faça queixa", e no fim de "Saber mais", num alerta, em «Quer fazer queixa?», carregar em cada botão | Abre o marcador com 800 219 090; abre a página da Queixa Eletrónica |
| É mesmo da família? | Carregar em "Ligar a" e voltar; responder "Já liguei", "Sim, atendeu" e "Não, não foi" | Abre o marcador com o número, por ligar; no fim "É burla", sem pagar; o voltar do telemóvel recua uma pergunta |
| Voltar à análise | Verificar uma mensagem, voltar ao início e abrir a app de novo | O início limpo; o resultado anterior não fica à vista |
| Partilha a meio de um guia | Com um guia aberto, partilhar uma mensagem | Abre a análise; o guia mantém o passo |
| Sair a ouvir | Com a voz a ler, carregar em "Voltar ao início" | A leitura para |
| Sem internet | Em modo de avião, abrir os três percursos | Funcionam; só a voz depende do telemóvel |
| Avisos sem internet | Em modo de avião, verificar "Olá, mudei de número, guarda este contacto", fechar a app, reiniciar o telemóvel e abrir "Avisos recebidos" | O aviso continua lá, por resolver, sem o texto da mensagem |
| Resolver e partilhar | Em "Outras ajudas", "Avisos recebidos", num aviso, "Era verdadeira, confirmei"; depois "Enviar resumo à família" | "Resolvido: era verdadeira, confirmei", sem verde nem visto; abre a partilha e o aviso diz "Partilha aberta" |
| Emendar um engano | Num aviso resolvido e partilhado, "Mudar resposta" | Volta a "Por resolver" com os três botões; "Partilha aberta" sai |
| Apagar o registo | "Apagar registo", "Sim, apagar" | "Não há avisos registados"; no início a linha desaparece |
| Controlo remoto instalado | Instalar uma das aplicações da lista (por exemplo AnyDesk) e abrir o início e o passo "Se instalou uma aplicação" | Cartão com o nome da aplicação |
| Sem controlo remoto | Sem nenhuma dessas aplicações | Nenhum cartão, nenhuma frase de descanso |
| Desinstalar e voltar | Com o cartão visível, desinstalar a aplicação nas definições e voltar à app | O cartão desaparece |
| Arena, burla típica | Nas definições, "Para a demonstração...", escrever "Ola, mudei de numero. Guarda este contacto. Preciso de dinheiro urgente." e analisar | Dois cartões em tons de alerta, os dois com "Dá alerta" e os seus motivos (`BundledArenaTest`) |
| Arena, sem sinais | Escrever "Levas o pao para o jantar?" e analisar | Os dois "Sem alerta", em tons neutros, com a frase a pedir para confirmar por outro canal |
| Arena, palavras desconhecidas | Escrever "zzzzqqqq xxxxwwww" e analisar | O cartão do Naive Bayes diz "Não avaliou" e que não reconhece as palavras; só as regras têm opinião |
| Arena, caso limite | Analisar vazio, só emoji ou um texto enorme | Um só cartão com o motivo, ou os dois com o aviso de corte |
| Arena, sem modelo | Apagar `bayes-model.txt` de `assets/` e compilar de novo (depois, `:core:exportModel` repõe-no) | `BundledArenaTest` e `:core:checkModel` falham. Como o Naive Bayes decide, a app compilada assim não abre "Isto é burla?"; a arena, sozinha, avisa que o Naive Bayes não carregou |
| Interface em inglês | Pôr o telemóvel (ou só a app) em inglês e analisar "mudei de numero, guarda este contacto" | "Warning: this may be a scam", com o motivo em inglês |
| Mensagem em inglês | Analisar um texto em inglês sem sinais | "Não consegui avaliar" e o aviso de que a deteção é só para português |
| Outra língua | Analisar um texto em espanhol ou francês sem sinais | "Não consegui avaliar" e o aviso (`LanguageHintTest`) |
| Número novo | Analisar "mudei de numero, guarda este contacto", "Saber mais" e "É mesmo da família?" | O conselho manda ligar para o número que já tinha; o voltar do telemóvel regressa ao resultado |
| Voltar atrás | Com um resultado, usar o voltar do telemóvel | Volta à mensagem escrita; outra vez, vai para o início |
| Ligar ao banco | No passo "Ligue ao seu banco", carregar em "Ligar ao banco" | Abre o marcador vazio |
| Teclado aberto | Com a letra no dobro, escrever uma mensagem | O botão "Analisar" continua à vista, por cima do teclado |
| Animações desligadas | Nas definições de acessibilidade, remover as animações; analisar e avançar no guia | Tudo aparece de imediato, nada fica invisível |
| Letra no dobro | Aumentar a letra do telemóvel ao máximo e percorrer os ecrãs | O texto cresce, os desenhos saem, o ecrã desloca-se e a saída continua em baixo |
| Ouvir um guia | Em "É mesmo da família?" ou num passo do guia, carregar em "Ouvir" | Lê o que está no ecrã; "Parar" cala |
| Mudar de passo a ouvir | Com a voz a ler um passo, carregar em "Passo seguinte" | A leitura para e o botão volta a "Ouvir" |
| Ecrã largo | Rodar o telemóvel com um resultado no ecrã | O texto fica numa coluna ao centro; o resultado mantém-se |
| TalkBack | Com o TalkBack ligado, abrir cada percurso e analisar uma mensagem | Diz o nome do ecrã e o resultado; deslizar passa por todos os botões, e a saída é o último (por confirmar num telemóvel) |
| Link sem alerta | Analisar "As fotos estão em exemplo.com" | "Não dá para ter a certeza", "Pode ser burla na mesma" e o aviso "Tem um link. Não carregue nele." (`ResultTextTest`, `LinksTest`) |
| Regras sem alerta | Analisar o texto de A0-067 do desenvolvimento | "Não dá para ter a certeza", o aviso do link e, em "Saber mais", "Pontos a ter em atenção", a pressa (`AnalysisScreenTest`) |
| Alerta sem regras | Analisar a mensagem 5 da demonstração | "Cuidado: pode ser burla" e, em "Saber mais", o motivo geral e o conselho "A app não encontrou um sinal claro e pode estar enganada. Antes de responder ou pagar, confirme por um número que já tinha." (`AnalysisScreenTest`, `AlertAdviceTest`) |
| Mudar de língua | Em "Definições e língua", carregar em "English" e reabrir a app | Fica em inglês |
| Sem base de dados | Compilar sem `google-services.json` | Não pergunta nada; o início diz que a app não guarda as mensagens |
| Recusar | Com base de dados, analisar uma mensagem, responder "Não guardar" e analisar outra | Nada é enviado (`CollectorTest`) |
| Guardar sem internet | Responder "Sim" à pergunta, pôr em modo de avião, analisar; depois ligar a rede com a app aberta | O documento aparece na consola, sem os números nem os links |
| Pergunta posterior | Na versão de depuração, esperar um minuto e voltar ao início | "Já confirmou se era burla?", por baixo dos passos de copiar; o excerto só aparece em "Ver a mensagem"; a resposta junta-se ao documento |
| Deixar de guardar | Em "Definições", "Não guardar" | Os documentos daquele telemóvel são apagados |

Os testes da base de dados são `CollectorTest`, `FirestoreRulesTest`, `RedactorTest` e
`LinksTest`. As regras do Firestore só se confirmam num projeto Firebase.

Os testes automáticos cobrem as decisões. As peças que falam com o Android
(`AndroidSpeechEngine`, `PhoneIntents.kt` e `PreferencesProgressStore`) só se verificam à mão;
o botão de ligar e os ecrãs, só em parte (ver "Testes que abrem ecrãs").

## Limitações

- Só analisa texto que a pessoa cola, escreve ou partilha, e a deteção é só para português. Não
  lê capturas de ecrã nem fotografias.
- O registo de avisos não diz de que mensagem é cada aviso, porque não a guarda: só o dia, a hora
  e os motivos. Analisar duas vezes seguidas a mesma mensagem conta um aviso; depois de fechar a
  app, volta a contar.
- Partilhar uma mensagem com "O Segurança" depende da outra app: nas Mensagens da Google dá (visto num
  emulador); no WhatsApp dos ensaios só há "Copiar". Copiar funciona nas duas.
- Ao verificar sozinha, a app pode ler e mostrar no ecrã um texto comprido e privado copiado há menos
  de 10 minutos. Não sai do telemóvel nem fica guardado.
- "Verificar agora" não reconhece uma palavra-passe com duas ou mais palavras, ou copiada com texto à
  volta: essa ainda aparece no ecrã. "Colar mensagem" e "Verificar a nova" mostram sempre o que está
  copiado.
- A verificação automática com o WhatsApp foi vista em poucos ensaios: um com um protótipo e dois com a
  1.0.0.
- As correções da 1.0.1 foram confirmadas só com os testes automáticos: ainda não foram vistas num
  emulador nem num telemóvel.
- Não há atualizações automáticas: uma regra nova ou um modelo novo obrigam a compilar e instalar
  outra versão.
- No teste, a app (que decide com o Naive Bayes) deixou escapar 12 de 50 burlas e deu 5 falsos
  alarmes em 50 legítimas. Sete burlas escapam às duas abordagens.
- Um alerta sem nenhuma regra só diz "O conjunto das palavras é mais comum em burlas", que explica
  pouco (acontece na burla calma da demonstração e no falso alarme de "Querida avó").
- Uma mensagem verdadeira e carinhosa pode dar alerta, e uma burla com link, pressa e dinheiro pode
  não dar: o Naive Bayes conta palavras e não percebe o sentido.
- Cumprimentos banais dão alerta com o motivo geral: "olá", "Bom dia" ou "Feliz Natal e um bom
  ano para toda a família". O Naive Bayes soma pontos por palavra e, nas mensagens de treino, os
  cumprimentos aparecem mais nas burlas do que nas legítimas. Uma mensagem tão curta não tem mais
  nada que puxe para o outro lado.
- Uma frase normal acrescentada a uma burla pode apagar o alerta: com "Pai, podes ir buscar o
  Tiago à escola hoje às 17h? Obrigada" no fim, um aviso falso do banco com um link passa a "Não dá
  para ter a certeza".
- O exemplo de falso apoio técnico de "Burlas que andam por aí", colado na app, não dá alerta:
  aparece "Não dá para ter a certeza".
- Um texto disfarçado (letras de outro alfabeto com o mesmo aspeto, algarismos no lugar de letras,
  gralhas ou emoji dentro das palavras) pode chegar a "Sem sinais detetados".
- Uma mensagem em inglês com palavras que o modelo conhece pode dar alerta, com o aviso de que a
  deteção é só para português.
- As regras, sozinhas, deixavam escapar formas de dizer que não estavam nas expressões (46% no
  teste). Na app já não decidem, mas um motivo só aparece se a regra o encontrar.
- A comparação é desigual: as regras foram afinadas com as mensagens de desenvolvimento e o
  Naive Bayes não.
- O teste tem 100 mensagens de três autores, vistas antes de haver regras (ver "Resultados no
  conjunto de teste").
- O passo 3 da regra de decisão olha só para os falsos alarmes. Uma abordagem com 15 burlas a
  menos e 6 falsos alarmes a menos ganharia. A regra fica como foi escrita, antes do teste.
- A limpeza do texto antes de o guardar não apanha tudo (ver "Base de dados"). Se a app for
  desinstalada sem se escolher "Não guardar", o que foi enviado fica na base de dados.
- A base de dados não apaga nada sozinha: a data que a app anuncia (31 de março de 2027) tem de
  ser cumprida à mão. O aviso sobre os dados ainda não tem o contacto do responsável
  (`owner_contact` em `strings.xml`).
- Os dados são fictícios e poucos, e os de desenvolvimento foram escritos por uma só pessoa.
- Em 2027 o Android vai limitar as apps instaladas fora da loja, sem data para Portugal
  (https://developer.android.com/developer-verification).
- Só são lidos os primeiros 5000 caracteres de uma mensagem.
- Depois de o Android fechar a app a meio, a resposta "Já confirmei: é verdadeira" não é registada
  (nada é enviado sem autorização).
- Não foi experimentada com pessoas idosas. O comportamento com o TalkBack num telemóvel verdadeiro
  e em Android 9 a 12 está por confirmar.

### Trabalho futuro

- **Avisar sozinha quando chega uma SMS.** Uma experiência funcionou num emulador, mas obriga a declarar
  a permissão `RECEIVE_SMS`, e o Android trava apps com ela instaladas fora da loja. Num Redmi em
  Portugal, a 27/12/2026, o APK com essa permissão foi bloqueado; o mesmo APK sem ela instalou-se (um
  telemóvel, uma tentativa de cada). Só faz sentido com a app numa loja e com uma avaliação nova dos
  falsos alarmes.
- **Ler as notificações**, que apanharia também o WhatsApp. Tem o mesmo problema de instalação, e o
  silêncio engana: a app deixa escapar cerca de uma burla em quatro, e quem não recebe aviso pode
  pensar que está tudo bem.
- **"O Segurança" como assistente do telemóvel:** um só gesto por cima da mensagem, sem permissões no
  manifesto. Funcionou num emulador com SMS. Falta vê-lo no WhatsApp, escolher bem qual das mensagens
  do ecrã verificar e pesar que tira o lugar ao assistente que lá está.
- **Letras disfarçadas:** avisar quando uma palavra mistura letras de alfabetos diferentes com o mesmo
  aspeto, ou algarismos no lugar de letras, que hoje enganam as duas abordagens.

## Base de dados (opcional)

Cloud Firestore, no plano gratuito. Serve para juntar exemplos para melhorar a deteção. **Não
altera o resultado das análises**, e as mensagens recolhidas não entram na avaliação das duas
abordagens, que usa só os ficheiros de `data/`.

- **Consentimento:** ao voltar ao início depois de verificar uma mensagem, a app pergunta "Podemos guardar as
  suas mensagens?", com "Como tratamos os seus dados" por baixo. Até haver um "sim" nada é enviado. Nas definições pode mudar-se; escolher "Não guardar" apaga da
  base de dados o que aquele telemóvel enviou, quando a app tiver internet. Se a app for
  desinstalada ou os dados limpos antes disso, os documentos ficam.
- **O que vai:** o texto depois de limpo, se houve alerta, os identificadores das regras, se
  havia link e a hora. Sem conta nem identificador do telemóvel. A limpeza (`Redactor`) tira
  emails, links, nomes de utilizador, IBAN, matrículas, códigos, números com quatro ou mais
  algarismos (mesmo partidos por espaços, vírgulas ou linhas) e o que vem a seguir a "senha",
  "palavra-passe", "código" ou "PIN" quando há "é", ":" ou "=".
- **A limpeza não apanha tudo:** ficam nomes, moradas, números de três algarismos, uma
  palavra-passe escrita sem "é", ":" nem "=", um telefone escrito por extenso, um email escrito
  às prestações e os links escritos de uma forma que a app não reconhece.
- **Sem internet:** a biblioteca do Firestore guarda no telemóvel e envia quando houver rede,
  com a app aberta (se estiver fechada, na próxima vez que se abrir).
- **Pergunta posterior:** um dia depois (um minuto na versão de depuração), o início pergunta
  "Já confirmou se era burla?" sobre uma das mensagens. A resposta junta-se ao documento. Para isso o
  telemóvel guarda os primeiros 90 caracteres já limpos, e apaga-os depois da resposta ou ao fim
  de 30 dias.
- **Resposta já, no alerta:** "Já confirmei: é verdadeira" junta "não é burla" ao documento da
  mensagem que acabou de ser verificada, sem esperar pelo dia seguinte, e essa mensagem deixa de
  ser perguntada. Sem autorização, sem base de dados ou se a mensagem não foi enviada, não faz nada.
- **Mensagens reais** nunca vão para o repositório nem para `data/`, que só tem fictícias.
- **Regras de acesso** (`firestore.rules`): a app só cria, acrescenta a resposta (uma única vez)
  e apaga; ler está fechado. Só se criam documentos antes de 1 de abril de 2027 (00:00 UTC) e com
  um nome da forma dos que o Firebase gera (20 letras ou algarismos); apagar continua aberto depois
  dessa data. **Estas regras só valem depois de o autor as publicar na consola do Firebase:** mudar
  o ficheiro no repositório não muda nada na base de dados. Não há contas: o nome de cada documento
  é ao acaso e só o telemóvel que o criou o conhece. Não há App Check: quem extrair do APK a configuração do projeto pode escrever lixo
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
4. No separador "Regras", colar o conteúdo de `firestore.rules` e publicar. Repetir sempre que o
   ficheiro mudar: até lá, valem as regras antigas.
5. Compilar e instalar outra vez. As mensagens aparecem na consola, na coleção `messages`.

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

## Estrutura

| Caminho | Conteúdo |
|---|---|
| `app/` | Aplicação Android (ecrãs em Jetpack Compose) |
| `app/.../incidents/`, `app/.../ui/incidents/` | Registo de avisos: modelo, armazenamento, resumo para a família e ecrã "Avisos recebidos" |
| `app/.../share/` | Validação do texto que chega por "Partilhar" e texto que sai para um familiar |
| `app/.../clipboard/` | O que foi copiado noutra app: quando se verifica sozinho e quando fica o botão |
| `app/.../ui/analysis/` | Ecrã "Isto é burla?": estado, `ViewModel`, apresentação e o texto de cada motivo (`SignalText`) |
| `app/src/main/res/values/`, `values-en/` | Textos em português e a tradução inglesa |
| `app/.../speech/` | Leitura em voz alta: decisão (`Speaker`) e voz do Android |
| `app/.../family/` | Ligar a um familiar (contactos, marcador, familiar guardado), as perguntas de "É mesmo da família?" e os contactos de apoio |
| `app/.../ui/settings/RelativeSettings.kt` | Cartões da primeira e da segunda pessoa nas definições |
| `app/.../ui/helper/` | Passo "Quem o ajuda?", depois do primeiro resultado: estado (`HelperViewModel`) e ecrã |
| `app/.../training/`, `app/.../ui/training/` | Modo treino: as seis mensagens e o ecrã |
| `app/.../appearance/` | Aspeto claro ou escuro |
| `app/.../guide/` | Guia "Já caí numa burla": situações, passos e progresso guardado |
| `app/.../navigation/` | Que ecrã está aberto |
| `app/.../remote/` | Aplicações de controlo remoto conhecidas e como saber se estão instaladas |
| `app/.../arena/`, `app/.../ui/arena/` | Ecrã "Duas abordagens": leitura do modelo que a app traz, estado e apresentação |
| `app/src/main/assets/bayes-model.txt` | O Naive Bayes já treinado (só contagens de palavras); gerado por `:core:exportModel` |
| `app/.../ui/home/`, `app/.../ui/guide/` | Ecrã de início e ecrã do guia |
| `app/.../ui/family/`, `app/.../ui/common/` | Botão de ligar, "É mesmo da família?" e peças comuns (botões, base dos ecrãs, ouvir em voz alta, aparição suave) |
| `app/.../ui/theme/`, `app/src/main/res/drawable/` | Cores, letras, formas e os desenhos dos ícones |
| `app/src/test/.../ui/screens/` | Testes que abrem ecrãs (Robolectric): resultado, família, segunda pessoa, burlas comuns, botões com letra grande |
| `app/.../collect/` | Recolha: o que se guarda, quando se pergunta e a ligação ao Firestore |
| `app/.../language/`, `app/.../ui/settings/` | Língua escolhida e ecrã das definições |
| `app/.../ui/consent/` | A pergunta antes de guardar mensagens |
| `core/` | Kotlin puro, sem Android: modelo, leitura e validação dos dados, análise de mensagens |
| `core/.../text/` | Preparação do texto (minúsculas, sem acentos, palavras, limite de tamanho) |
| `core/.../detect/` | Resultado da análise, interface comum dos detetores, casos limite, comparação lado a lado (`Arena`) e o detetor da app (`ExplainedDetector`: o Naive Bayes decide, as regras explicam) |
| `core/.../rules/` | Detetor por regras: lista de regras, pesos e limiar |
| `core/.../bayes/` | Detetor Naive Bayes: contagem de palavras, pontuação e ficheiro do modelo (`ModelFile`) |
| `core/.../eval/` | Comparação das duas abordagens, medidas, regra de decisão e execução no teste |
| `core/.../privacy/` | Limpeza do texto antes de sair do telemóvel (`Redactor`) |
| `data/desenvolvimento/` | Mensagens para afinar regras e treinar o modelo |
| `data/teste/` | Mensagens para a avaliação final |
| `gradle/libs.versions.toml` | Versões das dependências |
| `firestore.rules`, `firebase.json` | Regras de acesso à base de dados |
| `relatorio/` | Nota técnica em LaTeX |

## Verificação

| O que se afirma | Como confirmar |
|---|---|
| Os testes passam | `.\gradlew.bat test` (215 no `core` e 552 na app a 27/12/2026, 0 falhas) |
| A app compila e não tem erros de análise estática | `.\gradlew.bat assembleDebug lintDebug` |
| O modelo da app corresponde ao desenvolvimento | `.\gradlew.bat :core:checkModel` |
| Os números do teste | `resultados/teste.txt`; repetir num clone no commit `64d1fba` (ver "Confirmar o resultado final") |
| A app dá o mesmo veredito que o Naive Bayes medido | `AppDetectorTest` e `ExplainedDetectorTest`, nas 200 mensagens de desenvolvimento |
| Nenhum motivo mostrado tem palavras da mensagem | `AppDetectorTest`, `ExplainedDetectorTest`, `AnalysisScreenTest` |
| O resultado sobrevive ao fecho pelo sistema, com o motivo geral | `SavedResultTest` |
| A recolha só envia identificadores de regras aceites pela base de dados | `CollectorTest`, `FirestoreRulesTest` |
| Nunca "seguro" nem verde no resultado | "seguro": `AnalysisScreenTest`, `StringsTest`; verde: à mão (o cartão sem alerta usa as cores neutras do tema, `NeutralCard` em `AnalysisResult.kt`) |

## Integração contínua

O GitHub Actions compila e testa o projeto num Linux limpo (`.github/workflows/ci.yml`), em cada
envio para `main`, em cada pull request e à mão (botão "Run workflow"). Corre `test`,
`assembleDebug`, `lintDebug` e `:core:checkModel`, sem `google-services.json` nem segredos, e não
publica nem guarda nenhum APK. Em [Actions](https://github.com/Rodrigo-Esteves13/The_Guard/actions/workflows/ci.yml), abrir uma execução: os relatórios de
testes e lint estão em "Artifacts", em `relatorios`, durante 5 dias.

A avaliação no conjunto de teste (`:core:finalEvaluation`) não corre aqui: a execução única já
foi feita.

## Uso de IA

Usei o Claude Code para gerar código.

O que fiz eu:

- Tive a ideia da app e das funções além do pedido.
- Ponderei as propostas da IA, pensei noutras e aprovei as que ficaram.
- Escrevi as 200 mensagens de desenvolvimento e recolhi as de teste junto de três pessoas.
- Experimentei a app com duas pessoas e pedi mudanças a partir daí.

Exemplo de sugestão aceite: a regra que decide entre as duas abordagens foi escrita pela IA e
aprovada por mim antes da execução no conjunto de teste (ver
[Resultados](#resultados-no-conjunto-de-teste)).

A IA viu as mensagens de teste antes de haver regras. É uma limitação da avaliação (ver
[Limitações](#limitações)).

## Licença

Apache 2.0. Ver [LICENSE](LICENSE). As bibliotecas que vão no APK e as respetivas licenças estão
em [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
