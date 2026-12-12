# Resultados do teste de diagnóstico

- **Data:** 12/12/2026
- **App:** PurrMode `0.1.0-diag`
- **Aparelho:** Galaxy S24+ (Android 17 / One UI 8.5)
- **Origem das evidências:** **ADB** (nesta sessão), **dono no aparelho** (informado pelo dono) e **teste automatizado (JVM)** (não executado nesta sessão; não há resultado registrado no repositório).

## Condições do teste por ADB

- A release instalada foi **desinstalada** e substituída pelo APK de debug publicado em `v0.1.0-diag` (SHA-256 `804f99843db91461d2d631af27e161ad63d3905c1d648a82c6d3285d6b21c0df`, conferido antes de instalar). A troca **apagou o áudio escolhido e o registro antigo**.
- Conexão por **depuração sem fio**, não por USB.
- Todos os testes por ADB usaram o **sino de teste embutido**.
- Atalhos disparados por `am start` (`origem=com.android.shell`), **não** por uma rotina da Samsung.
- A permissão de notificação estava **não concedida** depois da reinstalação, durante todos os testes.
- O som ser audível não é verificável por ADB. "Tocando" aqui significa estado do player e da sessão de mídia.

## Os testes do guia

O [guia](TESTE-DIAGNOSTICO.md) tem 16 itens (o roteiro de ADB fala em 14); todos estão listados. Nos itens "dono no aparelho" foi repassada a confirmação, sem as respostas detalhadas.

| # | Título | Classificação | Evidência |
|---|---|---|---|
| 1 | Abrir o app | VALIDADO | dono no aparelho |
| 2 | Tocar pelo botão, sem arquivo | VALIDADO | dono no aparelho |
| 3 | Parar pelo botão | VALIDADO | dono no aparelho |
| 4 | Escolher um áudio | VALIDADO | dono no aparelho |
| 5 | Repetição (loop) | VALIDADO | dono no aparelho |
| 6 | Limpar registro | VALIDADO | dono no aparelho |
| 7 | Atalhos no Modos e Rotinas | VALIDADO | dono no aparelho |
| 8 | Iniciar pela rotina, desbloqueado | VALIDADO | dono no aparelho |
| 9 | Parar pela ação "Parar tudo", desbloqueado | VALIDADO | ADB (sem rotina): parada completa em 122–156 ms |
| 10 | Iniciar bloqueado, tela desligada | VALIDADO | dono no aparelho; reconfirmado por ADB |
| 11 | Parar bloqueado, tela desligada | VALIDADO | dono no aparelho; reconfirmado por ADB |
| 12 | Não duplicar a reprodução | VALIDADO (com ressalva) | ADB: uma sessão e um serviço; o 2º "Tocar" após 1 s não é registrado |
| 13 | Atalho dinâmico | VALIDADO (sem rotina) | ADB: tocou e parou com `[dinâmico]` |
| 14 | Parada: rota 1, "quando a rotina terminar" | NÃO TESTADO (manual) | depende de rotina criada à mão |
| 15 | Parada: rota 2, Não Perturbe desligando | VALIDADO | dono no aparelho, duas vezes em 12/12/2026 |
| 16 | Parada: rota 3, segunda rotina | NÃO TESTADO (manual) | depende de rotina criada à mão |

## Registro literal

### Teste 12: segundo "Tocar" após 1 s (executado duas vezes, mesmo resultado)

A segunda chamada devolveu `Warning: Activity not started, intent has been delivered to currently running top-most instance.`

```
12/12 19:12:11  ATALHO Tocar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:12:11  Não Perturbe: desligado
12/12 19:12:11  serviço criado
12/12 19:12:12  player: tocando
```

`dumpsys`: `Sessions Stack - have 1 sessions`, um único `ServiceRecord` de `PlaybackService`.

### Teste 12: segundo "Tocar" após 4 s (variação extra)

```
12/12 19:12:39  ATALHO Tocar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:12:39  Não Perturbe: desligado
12/12 19:12:39  serviço criado
12/12 19:12:39  player: tocando
12/12 19:12:44  ATALHO Tocar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:12:44  já estava tocando; nada muda
```

### Teste 9: parar

```
12/12 19:13:28  ATALHO Tocar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:13:28  Não Perturbe: desligado
12/12 19:13:28  serviço criado
12/12 19:13:28  player: tocando
12/12 19:13:32  ATALHO Parar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:13:32  parando: atalho Parar
12/12 19:13:32  player: parado/pausado
12/12 19:13:32  serviço encerrado e recursos liberados
```

Intervalo medido no aparelho, do disparo do STOP até a linha `serviço encerrado` existir no arquivo, em três execuções: **122 ms, 130 ms e 156 ms**. Depois: nenhuma sessão de mídia e nenhum serviço (`(nothing)`). Wake locks do app: 2 tocando, 0 depois de parar.

### Teste 9: parar sem nada tocando

```
12/12 19:13:10  ATALHO Parar [estático] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:13:10  nada tocando; nada a parar
```

Sem `serviço criado`, sem `ServiceRecord`.

### Teste 13: atalho dinâmico

```
12/12 19:13:14  ATALHO Tocar [dinâmico] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:13:14  Não Perturbe: desligado
12/12 19:13:14  serviço criado
12/12 19:13:14  player: tocando
12/12 19:13:17  ATALHO Parar [dinâmico] origem=com.android.shell bloqueado=false tela=acesa
12/12 19:13:17  parando: atalho Parar
12/12 19:13:17  player: parado/pausado
12/12 19:13:17  serviço encerrado e recursos liberados
```

### Testes 10 e 11: bloqueado, tela apagada

O `am start` não acendeu a tela.

```
12/12 19:13:58  ATALHO Tocar [estático] origem=com.android.shell bloqueado=true tela=apagada
12/12 19:13:58  Não Perturbe: desligado
12/12 19:13:58  serviço criado
12/12 19:13:58  player: tocando
12/12 19:14:01  ATALHO Parar [estático] origem=com.android.shell bloqueado=true tela=apagada
12/12 19:14:01  parando: atalho Parar
12/12 19:14:01  player: parado/pausado
12/12 19:14:01  serviço encerrado e recursos liberados
```

### Variação extra: "Parar" 1 s depois de "Tocar" (três vezes, mesmo resultado)

```
12/12 19:14:24  ATALHO Tocar [estático] origem=com.android.shell bloqueado=true tela=apagada
12/12 19:14:24  Não Perturbe: desligado
12/12 19:14:24  serviço criado
12/12 19:14:24  player: tocando
12/12 19:14:25  ATALHO Parar [estático] origem=com.android.shell bloqueado=true tela=apagada
12/12 19:14:25  parando: atalho Parar
12/12 19:14:25  player: parado/pausado
12/12 19:14:25  serviço encerrado e recursos liberados
```

## Falhas e limitações

- **Disparo repetido em cerca de 1 s é descartado sem registro.** A `ShortcutActivity` continua viva por 1,5 s depois de o áudio começar; o Android entrega o segundo intent a ela, e ela não o trata (não há `onNewIntent`). Para "Tocar" repetido não há efeito indesejado, mas o registro mostra uma linha `ATALHO` só. "Parar" nessa janela funcionou. Na V1, qualquer segundo comando igual ou outra ação "Tocar" nessa janela precisa ser tratado. Não foi verificado se o disparo pela Samsung se comporta como o `am start`.
- **Testes 9 e 13 não passaram por uma rotina da Samsung** nesta sessão.
- **Arquivo inválido ou removido:** NÃO TESTADO. Não havia como simular sem mexer em arquivos do dono.
- **Rotas de parada 1 e 3:** NÃO TESTADO (manual).
- **Rota 2** exige que o modo ligue o Não Perturbe.
- **Atalhos dinâmicos depois da reinstalação:** foram republicados abrindo o app (dois atalhos dinâmicos presentes no `dumpsys shortcut`). Não foi verificado se rotinas já salvas continuam apontando para os atalhos depois de desinstalar e reinstalar.

## Critérios de aceite

| # | Critério | Classificação | Ambiente |
|---|---|---|---|
| 1 | APK gerado | VALIDADO | aparelho (APK publicado instalado) |
| 2 | Arquivo persiste | PARCIAL | aparelho (dono escolheu e tocou); persistência após reinício não testada |
| 3 | Toca offline | NÃO TESTADO | — |
| 4 | Repete | VALIDADO | aparelho (dono) |
| 5 | Toca com tela apagada | VALIDADO | aparelho (dono e ADB) |
| 6 | Para e libera recursos | VALIDADO | aparelho (ADB: sem sessão, serviço ou wake lock) |
| 7 | Sem players duplicados | VALIDADO | aparelho (ADB) |
| 8 | Trata arquivo inválido | NÃO TESTADO | — |
| 9 | Samsung reconhece os atalhos | VALIDADO | rotina Samsung (dono) |
| 10 | Inicia com o Modo Dormir | VALIDADO | rotina Samsung (dono, teste 15) |
| 11 | Encerra ao desativá-lo | VALIDADO (via Não Perturbe) | rotina Samsung (dono); teste JVM da regra não executado nesta sessão |
| 12 | Funciona bloqueado | VALIDADO | aparelho (dono e ADB) |
| 13 | Configurações sobrevivem a reinício e atualização | NÃO TESTADO | — |

## Varredura de dados pessoais

Saída da varredura definida em [TESTE-ADB.md](TESTE-ADB.md), rodada antes do push:

```
docs/TESTE-ADB.md:21:  grep -rniE "/home/|/Users/|@gmail|@hotmail|[0-9]{1,3}(\.[0-9]{1,3}){3}|[0-9A-F]{14,}" \
docs/TESTE-DIAGNOSTICO-RESULTADOS.md:10:- A release instalada foi **desinstalada** e substituída pelo APK de debug publicado em `v0.1.0-diag` (SHA-256 `804f99843db91461d2d631af27e161ad63d3905c1d648a82c6d3285d6b21c0df`, conferido antes de instalar). A troca **apagou o áudio escolhido e o registro antigo**.
```

As duas ocorrências são falsos positivos: o próprio comando de varredura no roteiro e o SHA-256 público do APK. Este bloco repete as duas quando a varredura roda de novo. Nenhum dado pessoal.
