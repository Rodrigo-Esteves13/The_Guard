# O Segurança (The Guard)

Aplicação Android que ajuda pessoas idosas, ou com pouca experiência digital, a reconhecer
burlas por mensagem e a reagir. Funciona no telemóvel, sem servidor e sem permissão de acesso
à internet. Projeto individual de Tópicos Avançados de Computação.

## Estado

Fase inicial: o projeto compila e mostra um primeiro ecrã. A análise de mensagens ainda não
está implementada.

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
| `gradle/libs.versions.toml` | Versões das dependências |

## Licença

Apache 2.0. Ver [LICENSE](LICENSE).
