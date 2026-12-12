# PurrMode

> **English summary:** PurrMode is an Android app (Kotlin, Jetpack Compose, Media3, minSdk 29) that complements Samsung Modes and Routines. Samsung provides the trigger (a mode, a routine, an alarm); PurrMode runs the actions Samsung does not offer, such as playing an audio file on a loop. The project is in the diagnostic stage (version 0.1.0-diag): the diagnostic build has not completed yet and nothing has been tested on a real device. Build with JDK 17 and `./gradlew testDebugUnitTest assembleDebug`. Licensed under MIT.

PurrMode é um app Android que complementa os **Modos e Rotinas** da Samsung. A Samsung fornece o gatilho (um modo, uma rotina, um horário); o PurrMode executa as ações que a Samsung não oferece.

## Status atual

- **Versão:** 0.1.0-diag (etapa de diagnóstico).
- **O código ainda não compilou por inteiro**: não existe APK. Veja [docs/RETOMADA.md](docs/RETOMADA.md).
- **Nada foi testado em aparelho real ainda.** A integração com os Modos e Rotinas da Samsung é uma hipótese até que os testes em `docs/TESTE-DIAGNOSTICO.md` sejam feitos.
- O app de diagnóstico tem os botões "Tocar", "Parar", "Escolher áudio" (se nenhum arquivo for escolhido, toca um sino de teste embutido) e "Limpar registro", além de um registro de eventos na tela.
- Atalhos expostos: "Tocar teste" e "Parar tudo" (estáticos); "Tocar: Chuva (dinâmico)" e "Parar: Chuva (dinâmico)" (dinâmicos).
- **Planejado, não construído:** V1 (gerenciar várias ações de áudio, volume, repetição, temporizador, atualização dentro do app). Alarmes ficam para depois.

## Para que serve

Ideia central: a Samsung decide **quando** algo acontece; o PurrMode decide **o que** toca e **quando para**. Por exemplo, tocar um áudio em loop enquanto um modo está ativo, e parar quando ele termina.

## Compilar

Requisitos:

- JDK 17
- Android SDK

Comandos:

```sh
./gradlew testDebugUnitTest assembleDebug
```

Assinatura de release é opcional. Para usá-la, defina a variável `PURRMODE_SIGNING` apontando para um arquivo `.properties` **fora do repositório**, com as chaves `storeFile`, `storePassword`, `keyAlias` e `keyPassword`. Sem isso, o build usa a chave de debug.

## Configurar com Modos e Rotinas da Samsung

Caminho esperado (ainda não confirmado em aparelho real):

1. Abra **Modos e Rotinas**.
2. Crie ou edite um modo ou rotina.
3. Adicione uma ação: **Apps** > **"Abrir um app ou executar ação"** > **PurrMode**.
4. Escolha um dos atalhos do PurrMode (estático ou dinâmico).

**Questão em aberto: parar quando o modo termina.** Rotas candidatas, nesta ordem de teste:

1. Usar uma **rotina** (não um modo) com a ação "quando a rotina terminar" executando "Parar tudo".
2. Detecção própria do app: ele para quando o Não Perturbe é desligado depois de ter sido visto ligado. Por isso, o Modo Dormir precisa ter o Não Perturbe ativado.
3. Uma segunda rotina no horário de término, ou quando o alarme for desligado, executando "Parar tudo".

Até que um desses caminhos seja validado no aparelho, não considere a integração com a Samsung comprovada.

## Testar o diagnóstico

Veja o passo a passo em [docs/TESTE-DIAGNOSTICO.md](docs/TESTE-DIAGNOSTICO.md). Os testes são feitos um por vez, e o resultado de cada um deve ser informado.

## Privacidade e princípios

- Sem root, acessibilidade, Shizuku, ADB permanente ou macros de toque.
- Sem serviços permanentes nem verificações periódicas (polling).
- Um único player.
- Funciona offline; a única exceção futura é uma verificação de atualização.
- Sem telemetria e sem anúncios.

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
