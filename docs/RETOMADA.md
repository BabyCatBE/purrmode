# Retomada

Atualizado em 12/12/2026. Desenvolvimento em um servidor Linux (x86_64), sem acesso ao aparelho por USB.

## Estado real

| Item | Estado |
|---|---|
| Diagnóstico da integração Samsung | **aparelho real**: atalhos listados, toca bloqueado e com tela apagada, parada pelo Não Perturbe. Ver [TESTE-DIAGNOSTICO-RESULTADOS.md](TESTE-DIAGNOSTICO-RESULTADOS.md) |
| V1 (código) | escrito: ações, player único, atalhos, telas, atualizador |
| Testes de unidade (JVM) | 13 testes passando (regra do Não Perturbe, versões, JSON, ids de atalho) |
| Capturas de tela na JVM | 6 telas renderizadas por teste (Robolectric + Roborazzi), em `app/build/outputs/roborazzi/` |
| APK de release assinado | gerado com a chave do projeto (certificado `97:4f:0e:7b…`) |
| Homologação da V1 no aparelho | **11 de 13 validados** em 12/12/2026 (critério 4 parcial e 8 não testado). Ver [HOMOLOGACAO.md](HOMOLOGACAO.md) |
| Atualização de uma versão para a seguinte | **VALIDADA**: 1.0.0 → 1.0.1 pelo próprio app, com a ação preservada |

## Ambiente de build (servidor)

1. JDK 17, instalado na pasta do usuário.
2. Android SDK com `platform-tools`, `platforms;android-37.2` e `build-tools;36.0.0`, também na pasta do usuário.
3. `local.properties` com `sdk.dir` (fora do Git).
4. `PURRMODE_SIGNING` apontando para o `.properties` da chave, fora do repositório.
5. `./gradlew testDebugUnitTest assembleDebug assembleRelease`

Com pouca RAM: `-Dorg.gradle.jvmargs=-Xmx1536m` e `--no-daemon`. Servidor ARM64 não serve (o `aapt2`
oficial é x86_64).

## Testes de interface sem aparelho

`./gradlew testDebugUnitTest` grava PNGs das telas reais em `app/build/outputs/roborazzi/`. O plugin do
Roborazzi não suporta o AGP 9, então ele roda como biblioteca (`roborazzi-compose`) com
`roborazzi.test.record=true` nas opções de teste.

## Assinatura

Chave gerada no servidor, **fora do repositório**, com backup privado. Depois do primeiro APK instalado
a chave não pode mudar. O app que está no aparelho hoje é a compilação **debug** do diagnóstico
(assinatura diferente), então a 1.0.0 assinada exige **desinstalar** antes de instalar; isso apaga o
áudio escolhido e o registro de eventos do app.

## Próximos passos

1. Instalar a 1.0.0 e homologar os 13 critérios de [PLANO.md](PLANO.md).
2. Publicar a 1.0.1 e provar a atualização pelo próprio app, com os dados preservados.
3. V1.1: alarmes.

## Consulta

[Plano](PLANO.md) · [Design e movimento](DESIGN.md) · [Roteiro do diagnóstico](TESTE-DIAGNOSTICO.md) · [Resultados](TESTE-DIAGNOSTICO-RESULTADOS.md)
