# Retomada

Atualizado em 12/12/2026.

## Estado real

| Item | Estado |
|---|---|
| Plano da V1 aprovado | feito |
| App de diagnóstico | compilado; APKs publicados no pre-release `v0.1.0-diag` |
| Testes unitários (`DndStopRuleTest`) | sem resultado registrado no repositório |
| Testes em aparelho | [resultados](TESTE-DIAGNOSTICO-RESULTADOS.md): 1–13 e 15 validados (com ressalvas em 12 e 13); 14 e 16 não testados |
| V1 | não iniciada |

No aparelho ficou a compilação **debug** (assinatura diferente da release): voltar à release exige desinstalar, o que apaga o áudio escolhido e o registro.

## Build

JDK 17, Android SDK com `platforms;android-37.2` e `build-tools;36.0.0`; `./gradlew testDebugUnitTest assembleDebug`. O `aapt2` oficial é x86_64.

## Assinatura

A chave usada no `v0.1.0-diag` não pode mudar nas próximas releases. Ela fica fora do repositório (`PURRMODE_SIGNING`); mantenha um backup privado.

## Próximos passos

1. **Portão:** o dono aprova os resultados do diagnóstico.
2. Na V1, tratar o disparo que chega enquanto a `ShortcutActivity` ainda está viva (teste 12).
3. Só então construir a V1 (`docs/PLANO.md`).
