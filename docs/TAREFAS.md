# Tarefas

| # | Tarefa | Estado |
|---|---|---|
| 1 | Projeto e código do app de diagnóstico | feito (APK publicado em `v0.1.0-diag`) |
| 2 | README, LICENSE, AGENTS.md, CLAUDE.md, roteiro de testes | feito |
| 3 | Compilar, testar e publicar o APK de diagnóstico | feito |
| 4 | Validar no aparelho (portão) | feito: [resultados](TESTE-DIAGNOSTICO-RESULTADOS.md) |
| 5 | V1: ações, player, telas, atalhos | código escrito, 13 testes JVM passando |
| 6 | Atualizador dentro do app + release assinada | código escrito; release publicada |
| 7 | Homologação dos 13 critérios no aparelho | feito em 12/12/2026: 11 validados, 1 parcial, 1 não testado — [HOMOLOGACAO.md](HOMOLOGACAO.md) |
| 8 | Provar a atualização de versão preservando dados | feito: 1.0.0 → 1.0.1 pelo próprio app |
| 9 | V1.1: alarmes | depois da homologação |

## Pendências conhecidas

- Rotas de parada 1 (`quando a rotina terminar`) e 3 (segunda rotina) nunca foram testadas em rotina real.
- Arquivo inválido ou removido: tratado no código (avisa e bloqueia Testar/Salvar), não testado no aparelho.
- Atalhos dinâmicos depois de desinstalar e reinstalar: não verificado se rotinas já salvas continuam apontando certo.
