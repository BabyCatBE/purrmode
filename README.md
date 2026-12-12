# PurrMode

> **English summary:** PurrMode is an Android app (Kotlin, Jetpack Compose, Media3, minSdk 29) that complements Samsung Modes and Routines. Samsung provides the trigger (a mode, a routine, an alarm); PurrMode runs the actions Samsung does not offer, such as playing an audio file on a loop. Version 1.0.0 adds actions, a single background player, Samsung shortcuts and in-app updates. Build with JDK 17 and `./gradlew testDebugUnitTest assembleDebug`. Licensed under MIT.

PurrMode é um app Android que complementa os **Modos e Rotinas** da Samsung. A Samsung fornece o gatilho (um modo, uma rotina, um horário); o PurrMode executa as ações que a Samsung não oferece.

## Status atual

- **Versão 1.0.0.** Cada ação é um áudio local com nome, volume próprio, repetição ou uma vez, e timer opcional.
- A integração com os Modos e Rotinas foi testada em aparelho real na etapa de diagnóstico (versão 0.1.0-diag): a Samsung lista os atalhos, o áudio toca com o celular bloqueado e a tela apagada, e a parada pelo Não Perturbe funciona. Resumo em [docs/TESTE-DIAGNOSTICO-RESULTADOS.md](docs/TESTE-DIAGNOSTICO-RESULTADOS.md).
- A V1 em si aguarda homologação no aparelho (13 critérios em [docs/PLANO.md](docs/PLANO.md)).
- Alarmes ficam para a V1.1.

## Para que serve

A Samsung decide **quando** algo acontece; o PurrMode decide **o que** toca e **quando para**. Exemplo: chuva em loop enquanto o Modo Dormir está ativo, parando quando ele termina.

## Compilar

Requisitos: JDK 17 e Android SDK (platform 37.2, build-tools 36.0.0).

```sh
./gradlew testDebugUnitTest assembleDebug    # testes de unidade + APK de debug
./gradlew assembleRelease                    # APK de release (precisa da chave)
```

Os testes de unidade também renderizam as telas reais em PNG na JVM (Robolectric + Roborazzi), em
`app/build/outputs/roborazzi/`. Serve para revisar o visual sem aparelho. O plugin Gradle do Roborazzi
ainda não suporta o AGP 9 usado aqui, então ele roda como biblioteca simples.

Assinatura de release é opcional. Para usá-la, defina `PURRMODE_SIGNING` apontando para um arquivo
`.properties` **fora do repositório**, com `storeFile`, `storePassword`, `keyAlias` e `keyPassword`.
Sem isso, o build usa a chave de debug.

## Configurar com Modos e Rotinas da Samsung

1. Abra **Modos e Rotinas**.
2. Crie ou edite um modo ou rotina.
3. Adicione uma ação: **Apps** > **"Abrir um app ou executar ação"** > **PurrMode**.
4. Escolha **Tocar: nome da ação** (e, se quiser, **Parar: nome da ação**).

**Parar quando o modo termina** — o que já foi comprovado em aparelho:

1. **Rota 2 (comprovada, duas vezes):** o modo liga o Não Perturbe; quando ele desliga, o PurrMode para. O Modo Dormir precisa ter o Não Perturbe ativado.
2. **Rota 1 (não testada):** usar uma **rotina** com "quando a rotina terminar" executando **Parar tudo**.
3. **Rota 3 (não testada):** uma segunda rotina no horário de término, ou ao desligar o alarme, executando **Parar tudo**.

## Atualização

O app verifica as releases públicas deste repositório e só instala quando o SHA-256 do arquivo baixado
confere com o publicado. Sem conta, sem token.

## Privacidade e princípios

- Sem root, acessibilidade, Shizuku, ADB permanente ou macros de toque.
- Sem serviços permanentes, sem polling, um único player; ao parar, player, serviço, wake lock e notificação são liberados.
- Funciona offline; a única exceção é a verificação de atualização.
- Sem telemetria, sem anúncios, nenhuma credencial embutida.

## Licença

MIT. Veja [LICENSE](LICENSE).
