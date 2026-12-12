# Retomada

Atualizado em 12/12/2026. Desenvolvimento pausado na primeira máquina; continua em um servidor Linux (Ubuntu 24.04, x86_64).

## Estado real

| Item | Estado |
|---|---|
| Plano da V1 aprovado | feito |
| Código do app de diagnóstico | escrito, **não compilado** |
| Testes unitários (`DndStopRuleTest`) | escritos, **nunca executados** |
| APK | não existe |
| Testes em aparelho e integração Samsung | não testados |

A primeira compilação falhou porque o Compose 1.13.1 exige compileSdk 37.1 ou mais. O `app/build.gradle.kts` foi ajustado para 37.2, mas a compilação seguinte foi interrompida: trate o ajuste como não verificado. Podem aparecer outros erros.

## Preparar o servidor

1. JDK 17.
2. Android SDK command-line tools, com as licenças aceitas, e os pacotes `platform-tools`, `platforms;android-37.2` e `build-tools;36.0.0`.
3. `local.properties` com `sdk.dir=/caminho/do/sdk` (ou `ANDROID_HOME`).
4. `./gradlew testDebugUnitTest assembleDebug`

Com pouca RAM, reduza `-Xmx` em `gradle.properties` e use swap. Um servidor ARM64 não serve: o `aapt2` oficial é x86_64.

## Assinatura

Nenhum APK foi distribuído, então ainda dá para escolher a chave sem quebrar atualizações. Gere uma fora do repositório (ou traga a já criada por canal privado), aponte `PURRMODE_SIGNING` para o arquivo `.properties` e guarde uma cópia. Depois do primeiro APK instalado, a chave não pode mudar.

## Testar sem cabo

O servidor não alcança o aparelho por USB. Publique o APK de diagnóstico como pre-release neste repositório, com SHA-256, e o dono instala pelo navegador do celular. O atualizador dentro do app continua sendo requisito da V1.

## Próximos passos

1. Fazer compilar e passar os testes.
2. Publicar o APK de diagnóstico.
3. **Portão:** o dono segue `docs/TESTE-DIAGNOSTICO.md`, um teste por vez.
4. Só então construir a V1 (`docs/PLANO.md`).
