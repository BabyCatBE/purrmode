# Plano da V1

## Objetivo

Os Modos e Rotinas da Samsung dão o gatilho; o PurrMode executa o que falta. Primeiro caso: ligar o Modo Dormir toca um áudio local em repetição; desligar o modo para o áudio.

V1 só com áudio. Alarmes na V1.1. A música para junto com o modo, com timer opcional. Controle de mídia na notificação apenas enquanto toca.

## Viabilidade (nada confirmado em aparelho)

| Ponto | Situação |
|---|---|
| Samsung acionar atalho do app | Provável |
| Parar ao desligar o modo | Maior risco: relatos indicam que um Modo não executa ações ao terminar |
| Iniciar com o celular bloqueado | A testar (restrições de áudio do Android 17) |
| App ligar/desligar o modo da Samsung | Sem API pública conhecida |
| Apagar alarmes do Relógio da Samsung | Não é confiável; o app terá alarme próprio |

## Desenho

- Atalho → tela transparente `showWhenLocked` → `MediaController` → `MediaSessionService` com um único ExoPlayer; a tela fecha quando o áudio começa.
- Parada, nesta ordem de teste: rotina com "quando a rotina terminar"; desligamento do Não Perturbe (só enquanto toca, depois de tê-lo visto ligado); segunda rotina. Se nada funcionar, reportar ao dono sem trocar o requisito.
- Pacotes: `ui`, `data` (DataStore com JSON), `actions` (modelo com tipo e executor determinístico), `playback`, `shortcuts` (ID = UUID da ação, imutável), `update`.
- Atalhos dinâmicos com o nome da ação; se a Samsung não os listar, posições fixas. Sempre um "Parar tudo".

## Regras da V1

- Criar, editar e excluir ações de áudio: nome, arquivo (Storage Access Framework, acesso persistente), volume do player, única ou infinita, timer, testar e parar.
- Repetir "Tocar" não cria outro player; outra ação substitui; "Parar" sem nada tocando não abre serviço.
- Não alterar volume do sistema. Interrupção curta pausa e retoma; outro app de mídia ou fone desconectado encerra.
- Parou: liberar player, serviço, wake lock e notificação.
- Arquivo removido ou inválido: avisar.
- Interface no estilo One UI, claro/escuro, preto OLED, cor de destaque; português e inglês.
- Atualização pelo próprio app via Releases deste repositório, sem token, conferindo SHA-256.
- Sem root, Shizuku, ADB permanente, acessibilidade, toques simulados, telemetria ou anúncios.

## Critérios de aceite

1. APK gerado. 2. Arquivo persiste. 3. Toca offline. 4. Repete. 5. Toca com tela apagada. 6. Para e libera recursos. 7. Sem players duplicados. 8. Trata arquivo inválido. 9. Samsung reconhece os atalhos. 10. Inicia com o Modo Dormir. 11. Encerra ao desativá-lo. 12. Funciona bloqueado. 13. Configurações sobrevivem a reinício e atualização.

Classificar cada um como VALIDADO, PARCIAL, BLOQUEADO ou NÃO TESTADO, separando teste automatizado, emulador e aparelho.

## Fontes

- https://forum.developer.samsung.com/t/routines-and-modes-custom-task-support/33868
- https://us.community.samsung.com/t5/Galaxy-S25/Mode-Off-functionality/td-p/3411840 (relato de usuário)
- https://developer.android.com/about/versions/17/changes/bg-audio
- https://developer.android.com/develop/background-work/services/fgs/service-types
