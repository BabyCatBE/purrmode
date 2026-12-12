# Decisões de design e movimento

Regras que valem para toda tela do PurrMode. Elas vêm de três fontes, aplicadas ao Jetpack Compose:
as Human Interface Guidelines da Apple (fundamentos), o material de motion do Emil Kowalski e a
filosofia de interfaces fluidas (springs, interrupção, resposta imediata).

## Fundamentos

- **Contraste e legibilidade primeiro.** Toda tela pinta o próprio fundo; texto nunca fica sobre a cor
  da janela. Tema claro e escuro seguem o sistema; o escuro é preto puro (OLED).
- **Hierarquia por tamanho + peso + cor**, não só tamanho. Títulos grandes com tracking negativo leve
  (`-0.6sp` em 32sp, `-0.2sp` em 22sp); corpo sem tracking.
- **Nunca pesos finos.** Regular, Medium, Semibold.
- **Toque mínimo de 48 dp** em qualquer alvo (ícones e chips inclusos, por padding quando preciso).
- **Agrupar com espaço negativo e cartões**, não com divisórias duras. Cantos 26 dp nos cartões, 14 dp
  nos chips e selos.
- **Margem lateral de 20 dp**; a lista respira com 12 dp entre cartões.
- **Divulgação progressiva:** a tela principal mostra ações e o que está tocando; integração, registro e
  atualização ficam em Configurações.
- **Validação em linha**, junto do campo, e não no envio. Arquivo removido avisa no editor e bloqueia
  Salvar/Testar.

## Movimento — o portão antes do código

Para cada animação, nesta ordem: **frequência** (mais de 100 vezes por dia não anima; algumas vezes por
dia ganha feedback sutil; ocasional ganha movimento padrão), **propósito nomeado** (feedback, indicação
de estado, consistência espacial, evitar salto), **ferramenta mais barata** que funciona, **propriedades**
(apenas `scale`, `alpha`, `translation` — nunca tamanho), **curva/duração**, **interrupção** e
**movimento reduzido**.

Na prática, neste app:

- **Feedback de toque** nos cartões: `scale 0.97` no `touch-down`, 110 ms, `ease-out`. Não espera soltar
  o dedo.
- **Mudança de tela:** fade de entrada 190 ms + deslocamento de 1/40 da altura (`ease-out`); saída 120 ms.
  As telas não animam tamanho.
- **Estado "tocando":** três barras que crescem e assentam, pequena amplitude, apenas `scaleY`, e nada
  anima quando o áudio está parado.
- **Barra de topo:** aparece com opacidade (mola criticamente amortecida) quando a lista rola. Rolar
  nunca anima layout.
- **Moldura de movimento:** mola criticamente amortecida, resposta ≈ 0.36 s (`stiffness 420`); para
  superfícies, `stiffness 260`. Sem overshoot, exceto em gesto com velocidade (não há gesto próprio hoje).
- **Nunca `scale(0)`:** entradas partem de `0.95` + `alpha 0`.
- **Não anima o que se repete o tempo todo:** rolagem, digitação, troca de chip.

## Movimento reduzido

Quando o sistema pede menos movimento (escala de animação zero), o app troca movimento por
cross-fade rápido e mantém mudanças de cor e opacidade. As barras de "tocando" ficam estáticas.

## O que ainda precisa de olho humano

Sensação de mola e de tempo não se decide lendo código: revisar em 2× de duração, com o aparelho na mão,
e a captura de tela da JVM serve só para conferir layout, não movimento.
