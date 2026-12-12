# Homologação da V1 no aparelho

Registro do que foi observado no aparelho do dono, em 12/12/2026, com o app instalado pelo navegador
(1.0.0 e, depois, atualizado para 1.0.1 pelo próprio app). Aparelho: Galaxy S24+ (Android 17 / One UI 8.5).

Evidência: observação do dono no aparelho. Nenhum teste abaixo foi executado por automação nesta rodada.
Itens marcados com "JVM" têm teste automatizado além da observação.

| # | Critério | Estado | Evidência |
|---|---|---|---|
| 1 | APK gerado e instalado | VALIDADO | instalação pelo navegador; assinado com a chave do projeto |
| 2 | Arquivo escolhido persiste | VALIDADO | ação manteve nome e áudio após reiniciar o celular e após atualizar de 1.0.0 para 1.0.1 |
| 3 | Toca offline | VALIDADO | modo avião ativo, Modo Dormir ligado, áudio tocou |
| 4 | Repete continuamente | PARCIAL | repetição observada na etapa de diagnóstico (0.1.0-diag); na V1 o padrão é repetir, mas a confirmação de uma volta completa do arquivo escolhido não foi pedida |
| 5 | Toca com a tela apagada | VALIDADO | Modo Dormir ligado com a tela apagada |
| 6 | Para e libera recursos | VALIDADO | som parou ao desligar o modo e o controle de mídia desapareceu |
| 7 | Sem players duplicados | VALIDADO | dois disparos seguidos do atalho resultaram em uma única reprodução |
| 8 | Arquivo inválido ou removido | NÃO TESTADO | o dono preferiu não renomear o arquivo; o código avisa e bloqueia Testar/Salvar |
| 9 | Samsung lista os atalhos | VALIDADO | "Tocar" e "Parar" aparecem em Modos e Rotinas e no menu do ícone |
| 10 | Inicia com o Modo Dormir | VALIDADO | áudio começou ao ligar o modo |
| 11 | Encerra ao desativar o modo | VALIDADO | parada pelo Não Perturbe desligando junto com o modo |
| 12 | Funciona com o aparelho bloqueado | VALIDADO | tocou e parou com tela apagada e celular bloqueado |
| 13 | Configurações sobrevivem a reinício e atualização | VALIDADO | reinício manteve a ação; atualização 1.0.0 → 1.0.1 pelo próprio app manteve a ação |

## O que ainda falta

- Confirmar uma volta completa do arquivo em repetição (critério 4) para fechar o estado.
- Testar arquivo removido ou corrompido (critério 8).
- Rotas de parada 1 (`quando a rotina terminar`) e 3 (segunda rotina): nunca testadas em rotina real; a rota 2 é a comprovada.
- Sensação de movimento e tempos: revisar com o aparelho na mão, comparando com o desenho em `docs/DESIGN.md`.

**Decisão do dono (12/12/2026):** encerrar a bateria de testes e passar a usar o app no dia a dia, com
estes itens em aberto. Qualquer falha observada em uso real entra aqui e vira correção, não teste novo.

## Atualização pelo próprio app

1.0.1 foi publicada e instalada a partir de Configurações → Verificar atualização → Baixar e instalar.
O app confere o SHA-256 publicado antes de instalar. A ação criada continuou intacta depois da
atualização.
