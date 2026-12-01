# O Segurança (The Guard)

Aplicação Android que ajuda pessoas idosas, ou com pouca experiência digital, a reconhecer
burlas por mensagem e a reagir. Funciona no telemóvel, sem servidor e sem permissão de acesso
à internet. Projeto individual de Tópicos Avançados de Computação.

## Estado

Em desenvolvimento: a app mostra um primeiro ecrã. O módulo `core` lê e valida os ficheiros de
mensagens e analisa uma mensagem com o detetor por regras. A app ainda não usa o detetor.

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

Em Linux ou macOS usar `sh gradlew` em vez de `.\gradlew.bat`.

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Instalar

Com um telemóvel ligado (depuração USB ativa) ou um emulador aberto:

```powershell
.\gradlew.bat installDebug
```

## Estrutura

| Caminho | Conteúdo |
|---|---|
| `app/` | Aplicação Android (ecrãs em Jetpack Compose) |
| `core/` | Kotlin puro, sem Android: modelo, leitura e validação dos dados, análise de mensagens |
| `core/.../text/` | Preparação do texto (minúsculas, sem acentos, palavras, limite de tamanho) |
| `core/.../detect/` | Resultado da análise, interface comum dos detetores, casos limite |
| `core/.../rules/` | Detetor por regras: lista de regras, pesos e limiar |
| `data/desenvolvimento/` | Mensagens para afinar regras e treinar o modelo |
| `data/teste/` | Mensagens para a avaliação final |
| `gradle/libs.versions.toml` | Versões das dependências |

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

## Licença

Apache 2.0. Ver [LICENSE](LICENSE).
