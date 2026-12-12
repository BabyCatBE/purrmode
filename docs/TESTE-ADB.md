# Fechar os testes de diagnóstico por ADB

Instruções para o agente de código (Claude Code) que tem o aparelho conectado por USB.
Objetivo: executar os testes que faltam do [TESTE-DIAGNOSTICO.md](TESTE-DIAGNOSTICO.md) com evidência
objetiva, e publicar o resultado em [TESTE-DIAGNOSTICO-RESULTADOS.md](TESTE-DIAGNOSTICO-RESULTADOS.md).

O dono já respondeu, no aparelho, os testes 1 a 8, 10 e 11 do guia. **Faltam: 9, 12 e 13.**
Não repita o que já está confirmado; no máximo reconfirme por ADB sem gastar tempo.

## Regras que não podem ser quebradas

- O repositório é **público**. É proibido publicar: número de série, IMEI, IP, MAC, ADB ID, digital do build,
  nome do aparelho, caminho de máquina, nome de arquivo de música do dono, captura de tela do aparelho,
  ou qualquer dado pessoal. No relatório, o aparelho é apenas **"Galaxy S24+ (Android 17 / One UI 8.5)"**.
- Não instale, não configure e não altere nada fora do app. Sem root, sem Shizuku, sem acessibilidade.
- Não altere o código do app para "fazer o teste passar". Se algo falhar, registre o que aconteceu.
- Não crie release, não faça push de APK, não toque nas configurações do GitHub.
- Commit com `user.name=BabyCatBE` e `user.email=105180474+BabyCatBE@users.noreply.github.com`.
- Antes de cada push, rode a varredura de dados pessoais e cole o resultado no relatório:
  ```sh
  grep -rniE "/home/|/Users/|@gmail|@hotmail|[0-9]{1,3}(\.[0-9]{1,3}){3}|[0-9A-F]{14,}" \
    --include=*.md --include=*.kt --include=*.xml --include=*.kts docs app README.md AGENTS.md || echo "limpo"
  ```

## Preparação do aparelho

O app de diagnóstico grava o registro em arquivo interno, legível por ADB **só na compilação debug**
(a release não é debuggable, então `run-as` não funciona nela).

```sh
adb devices              # exatamente um dispositivo, estado "device"
adb install -r -t app-debug.apk     # ./gradlew assembleDebug gera app/build/outputs/apk/debug/app-debug.apk
adb shell pm list packages | grep purrmode
```

Instalar a debug sobre a release exige desinstalar antes (assinatura diferente). Isso apaga o registro e
o áudio escolhido do app: **é aceitável**, é o app de diagnóstico. Avise no relatório que a troca ocorreu.

Leitura do registro e limpeza:

```sh
adb shell run-as com.babycatbe.purrmode cat files/events.log
adb shell run-as com.babycatbe.purrmode rm -f files/events.log
```

Acesso à tela do app (para escolher um áudio, se precisar de um arquivo real em vez do sino embutido):

```sh
adb shell am start -n com.babycatbe.purrmode/.ui.MainActivity
```

Disparo dos atalhos, exatamente como a Samsung faz (mesma activity, mesma action):

```sh
adb shell am start -a com.babycatbe.purrmode.PLAY -n com.babycatbe.purrmode/.shortcuts.ShortcutActivity
adb shell am start -a com.babycatbe.purrmode.STOP -n com.babycatbe.purrmode/.shortcuts.ShortcutActivity
# variante dinâmica (o extra é o que o atalho dinâmico envia):
adb shell am start -a com.babycatbe.purrmode.PLAY -n com.babycatbe.purrmode/.shortcuts.ShortcutActivity --es source dinâmico
```

## Teste 12 — não duplicar a reprodução

1. Limpe o registro.
2. Dispare PLAY, espere 1 s, dispare PLAY de novo.
3. Espere 3 s e leia o registro; depois dispare STOP.

Esperado no registro, em ordem: `ATALHO Tocar`, `serviço criado`, `player: tocando` e, no segundo disparo,
`já estava tocando; nada muda` — **sem** um segundo `serviço criado`.

Confirme por fora do app que só existe uma sessão e um serviço:

```sh
adb shell dumpsys media_session | grep -i -A3 purrmode
adb shell dumpsys activity services com.babycatbe.purrmode
```

Classifique como VALIDADO só se houver **uma** sessão de mídia e **um** `serviço criado`.

## Teste 9 — parar pela ação "Parar tudo"

1. Dispare PLAY e confirme `player: tocando`.
2. Registre a hora do sistema antes de disparar STOP (`date +%H:%M:%S`).
3. Dispare STOP e meça o intervalo até o `serviço encerrado e recursos liberados` no registro.

Esperado: `ATALHO Parar`, `parando: atalho Parar`, `player: parado/pausado`, `serviço encerrado e recursos liberados`,
sem sessão de mídia nem serviço remanescente. Classifique pelo intervalo real medido.

Confirme também o caso sem nada tocando: limpe o registro, dispare STOP e verifique que aparece
`nada tocando; nada a parar` e que **nenhum** serviço foi criado (`serviço criado` não pode aparecer).

## Teste 13 — atalho dinâmico

1. Limpe o registro.
2. Dispare PLAY com `--es source dinâmico`; espere 3 s; dispare STOP.
3. No registro, as linhas `ATALHO Tocar [dinâmico]` e `ATALHO Parar [dinâmico]` devem existir, com tocagem e parada reais entre elas.

## Verificações extras, só se baratas

- **Tela apagada e bloqueada (reconfirmação do 10):** `adb shell input keyevent 223` (apaga a tela),
  dispare PLAY, espere 3 s, leia o registro e procure `bloqueado=true tela=apagada`. Depois STOP.
  Se o `am start` acender a tela no aparelho, registre isso — não é falha do app.
- **Arquivo inválido:** escolha um áudio curto pela tela do app, dispare PLAY, e depois
  `adb shell run-as com.babycatbe.purrmode ls files` para listar o que o app guardou. Não apague arquivos
  do dono. Se não houver como simular arquivo removido com segurança, marque **NÃO TESTADO** — não invente.

## O que **não** dá para fazer por ADB — deixe explícito

- Criar ou editar rotinas no app Modos e Rotinas da Samsung.
- Confirmar som audível pelo ouvido humano.
- As rotas de parada 1 (`quando a rotina terminar`) e 3 (segunda rotina por horário/alarme) do guia,
  que dependem de rotina criada à mão. Marque as duas como **NÃO TESTADO (manual)**.
  A rota 2 (Não Perturbe desligando) já foi confirmada pelo dono **duas vezes** em 12/12/2026.

## Relatório

Escreva `docs/TESTE-DIAGNOSTICO-RESULTADOS.md` com:

1. Data, versão do app (`0.1.0-diag`), aparelho no formato permitido, e a origem de cada evidência:
   **ADB**, **dono no aparelho** ou **teste automatizado (JVM)**.
2. Uma tabela com os 14 testes do guia: número, título, classificação
   (`VALIDADO`, `PARCIAL`, `BLOQUEADO`, `NÃO TESTADO`) e a evidência resumida.
   Use as respostas já dadas pelo dono para 1–8, 10 e 11; não as transforme em teste novo.
3. Trechos literais do registro que sustentam cada classificação (sem nomes de arquivo de música).
4. Falhas e limitações reais, sem maquiar.
5. Os 13 critérios de aceite do plano, cada um com a mesma classificação e a indicação do ambiente
   (JVM, aparelho, rotina Samsung).
6. Resultado da varredura de dados pessoais.

Depois de publicar: atualize `docs/RETOMADA.md` (estado real + próximo passo) e `docs/TAREFAS.md`,
faça commit a cada marco e push na `main`. **Não** comece a V1: a V1 depende de o dono aprovar o resultado
do diagnóstico.
