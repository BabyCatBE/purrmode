# Teste do app de diagnóstico do PurrMode

Este guia leva você, dono do aparelho, por uma sequência de testes do app de diagnóstico (versão 0.1.0-diag). Faça **um teste de cada vez**, na ordem. Ao final de cada um, anote o resultado e informe ao desenvolvedor.

Antes de começar: instale o app de diagnóstico do PurrMode no aparelho. Tenha um arquivo de áudio curto pronto para o teste (opcional; sem ele, o app toca um sino de teste embutido).

---

## 1. Abrir o app

**Fazer:** abra o app PurrMode.
**Resultado a informar:** o app abriu? Apareceram os botões "Tocar", "Parar", "Escolher áudio" e "Limpar registro" e a área de registro de eventos?

## 2. Tocar pelo botão, sem escolher arquivo

**Fazer:** toque em "Tocar" sem escolher nenhum áudio.
**Resultado a informar:** você ouviu o sino de teste? Apareceu uma linha de evento no registro?

## 3. Parar pelo botão

**Fazer:** enquanto o sino estiver tocando (aumente o som se precisar), toque em "Parar".
**Resultado a informar:** o som parou? O registro mostrou a parada?

## 4. Escolher um áudio

**Fazer:** toque em "Escolher áudio" e selecione um arquivo de áudio curto. Depois toque em "Tocar".
**Resultado a informar:** o arquivo escolhido tocou (e não o sino)?

## 5. Repetição (loop)

**Fazer:** com o áudio escolhido, deixe tocar até o fim.
**Resultado a informar:** ele recomeçou sozinho? Quantas vezes você ouviu a repetição, aproximadamente?

## 6. Limpar registro

**Fazer:** toque em "Limpar registro".
**Resultado a informar:** o registro ficou vazio?

## 7. Atalhos aparecem no Modos e Rotinas

**Fazer:**
1. Abra **Modos e Rotinas**.
2. Crie ou edite uma rotina e toque em adicionar ação.
3. Vá em **Apps** e procure o **PurrMode** em "Abrir um app ou executar ação".
4. Veja a lista de ações.

**Resultado a informar:** aparecem os atalhos "Tocar teste" e "Parar tudo"? Aparecem "Tocar: Chuva (dinâmico)" e "Parar: Chuva (dinâmico)"? Informe cada um separadamente. Se algum não aparecer, diga qual.

Não salve a rotina de teste se não quiser que ela execute ações; pode descartá-la ao final.

## 8. Iniciar pela rotina, com o celular desbloqueado

**Fazer:** na rotina de teste, adicione a ação "Tocar teste" do PurrMode. Desbloqueie o celular, deixe a tela ligada e execute a rotina (manualmente, se a Samsung permitir).
**Resultado a informar:** o som tocou? Houve algum atraso perceptível? Tocou só uma vez, ou duas?

## 9. Parar pela rotina, com o celular desbloqueado

**Fazer:** com o som tocando, execute a ação "Parar tudo" pela rotina de teste.
**Resultado a informar:** o som parou? Em quanto tempo, aproximadamente?

## 10. Iniciar com o celular bloqueado e a tela desligada

**Fazer:** bloqueie o celular, desligue a tela e execute a rotina de teste com a ação "Tocar teste".
**Resultado a informar:** o som tocou mesmo com a tela desligada? Algo foi exibido na tela?

## 11. Parar com o celular bloqueado e a tela desligada

**Fazer:** com o som tocando e a tela desligada, execute a ação "Parar tudo" pela rotina.
**Resultado a informar:** o som parou?

## 12. Não duplicar a reprodução

**Fazer:** execute a ação "Tocar teste" duas vezes seguidas, sem parar entre elas.
**Resultado a informar:** você ouviu duas reproduções sobrepostas, ou apenas uma? Quantas linhas "ATALHO ..." aparecem no registro?

## 13. Atalho dinâmico em ação

**Fazer:** execute "Tocar: Chuva (dinâmico)" pela rotina de teste e depois "Parar: Chuva (dinâmico)".
**Resultado a informar:** tocou e parou corretamente? Apareceu a linha "ATALHO ..." no registro?

## 14. Parar quando o modo termina: rota 1

Esta rota usa uma **rotina** (não um modo), com a ação "quando a rotina terminar" executando "Parar tudo".

**Fazer:**
1. Crie uma rotina de teste com a ação "Tocar teste" do PurrMode como ação inicial.
2. Adicione a condição de término: "quando a rotina terminar", com a ação "Parar tudo" do PurrMode.
3. Execute a rotina e deixe o término acontecer.

**Resultado a informar:** o som parou quando a rotina terminou? A Samsung ofereceu a opção "quando a rotina terminar"? Se não ofereceu, diga o que apareceu no lugar.

## 15. Parar quando o modo termina: rota 2

Esta rota depende da detecção do app: ele para quando o **Não Perturbe** é desligado, depois de ter sido visto ligado. Por isso, o Modo Dormir precisa ter o Não Perturbe ativado.

**Fazer:**
1. Configure o Modo Dormir para ativar o Não Perturbe.
2. Inicie o modo com a ação "Tocar teste" do PurrMode.
3. Deixe o modo terminar, desligando o Não Perturbe.

**Resultado a informar:** o som parou sozinho quando o Não Perturbe foi desligado? Você viu o Não Perturbe ligado antes de desligar?

## 16. Parar quando o modo termina: rota 3

Esta rota usa uma **segunda rotina**, no horário de término ou quando o alarme for desligado, executando "Parar tudo".

**Fazer:**
1. Crie uma rotina no horário de término (ou no desligamento do alarme), com a ação "Parar tudo" do PurrMode.
2. Deixe o áudio tocando a partir da primeira rotina.
3. Espere o horário (ou desligue o alarme).

**Resultado a informar:** o som parou no horário ou ao desligar o alarme? Em quanto tempo, aproximadamente?

---

## Depois dos testes

Informe ao desenvolvedor o resultado de cada número, na ordem. Se algum teste falhar, diga qual foi e o que aconteceu. Não envie capturas de tela nem registros do aparelho se eles mostrarem dados pessoais.

Ao terminar, apague as rotinas de teste que você criou, se não quiser mantê-las.
