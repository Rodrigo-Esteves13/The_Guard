# O Segurança (The Guard)

Aplicação Android que ajuda pessoas idosas, ou com pouca experiência digital, a reconhecer
burlas por mensagem e a reagir. Funciona no telemóvel, sem servidor e sem permissão de acesso
à internet. Projeto individual de Tópicos Avançados de Computação.

## Estado

Fase inicial: a app mostra um primeiro ecrã e o módulo `core` lê e valida os ficheiros de
mensagens. A análise de mensagens ainda não está implementada.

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
| `core/` | Kotlin puro, sem Android: modelo, leitura e validação dos dados |
| `data/desenvolvimento/` | Mensagens para afinar regras e treinar o modelo (por recolher) |
| `data/teste/` | Mensagens para a avaliação final (por recolher) |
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

## Licença

Apache 2.0. Ver [LICENSE](LICENSE).
