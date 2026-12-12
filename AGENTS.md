# AGENTS.md

Instruções para agentes de código neste repositório. Antes de agir, leia [docs/RETOMADA.md](docs/RETOMADA.md) e [docs/PLANO.md](docs/PLANO.md).

## Projeto

PurrMode é um app Android (Kotlin, Jetpack Compose, Media3, package `com.babycatbe.purrmode`, minSdk 29) que complementa os Modos e Rotinas da Samsung. Versão 1.0.0: ações de áudio, player único em segundo plano, atalhos com ids estáveis e atualização pelo próprio app.

## Regras técnicas

- Nunca usar root, acessibilidade, Shizuku, ADB permanente ou macros de toque.
- Sem polling nem serviços permanentes.
- Um único player.
- Funcionar offline; a única exceção futura é a verificação de atualização.
- Sem telemetria e sem anúncios.
- Nunca commitar chaves, segredos, logs, capturas de tela de aparelho real ou dados pessoais.
- Não afirmar que a integração com a Samsung foi validada sem teste em aparelho real.

## Build

```sh
./gradlew testDebugUnitTest assembleDebug
```

Requer JDK 17 e Android SDK.
