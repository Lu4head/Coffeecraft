# Beneficiamento e moagem

A bancada transforma o fruto em grão fresco e o grão fresco em grão verde. Fornalha, defumador e fogueira produzem grãos de torra convencional. Para escolher um perfil de torra, use o torrador.

## Como operar o torrador

1. Na bancada, coloque dois lingotes de ferro nas pontas de uma linha e uma fornalha no centro da linha de baixo.
2. Abra o torrador com clique direito. Coloque até 16 grãos verdes no slot superior e gravetos, carvão mineral ou carvão vegetal no inferior. Cada graveto fornece 100 ticks de calor e cada carvão, 1.600.
3. Acompanhe o grão mudando no slot superior. A barra mostra o avanço na faixa atual e a chama indica o calor disponível. Depois do primeiro tick de aquecimento, só é possível adicionar novos grãos quando o slot esvaziar.
4. Com o cursor vazio, clique no lote para recolher tudo ou use o botão direito para recolher metade. O restante continua torrando mesmo com o menu fechado. A cor da cuba e da faixa lateral também indica o estágio.

| Ticks ativos | Estágio ao retirar |
| --- | --- |
| 0–119 | Verde |
| 120–239 | Torra clara |
| 240–359 | Torra média |
| 360–479 | Torra escura |
| 480 em diante | Queimado, até a retirada |

A 20 TPS, cada janela dura seis segundos. Sem calor, o lote espera por combustível. Descarregar o chunk ou fechar o mundo também pausa o relógio. Ao voltar, o torrador recupera o lote, o estoque e o calor restante. A retirada preserva esse calor para o lote seguinte. Quebrar o bloco devolve o lote no estágio atual e as unidades de combustível ainda no estoque.

## Moagem

Os dois moedores começam na moagem média, pronta para o coador. Com o moedor vazio, clique com a mão principal vazia para passar de média a grossa, fina, média-fina e de volta a média. A mensagem mostra o ajuste selecionado.

- **Manual.** Insira até oito grãos torrados à mão. Cada clique de mão vazia com grãos carregados aciona a manivela para moer um grão em 20 ticks.
- **Elétrico.** Insira até 64 grãos torrados à mão ou por funil. Com sinal de redstone, o motor processa um grão a cada 20 ticks. A perda do sinal pausa o progresso enquanto houver grãos. Clique de mão vazia para consultar o lote.

Enquanto houver grãos, a moagem fica travada. Agache-se e interaja de mão vazia para retirar os grãos restantes. A estação conserva o ajuste entre lotes e ao reabrir o mundo. Moedores de mundos antigos retomam com moagem média e conservam seus grãos e progresso.

Cada grão rende um pó com a moagem selecionada e a torra de origem. Grãos do forno e de mundos antigos produzem pó de torra convencional. Grãos queimados ficam na mão ou no funil de entrada. Coloque um barril ou funil sob qualquer moedor para receber o pó. Quando a saída está cheia ou ausente, o pó cai à frente da estação.

O renderizador do cliente desenha a manivela e o rotor como peças separadas. O estado sincronizado do bloco aciona a rotação e controla a exibição dos grãos. Essas animações são incluídas no JAR do Coffeecraft. [GrinderRenderer](../../src/main/java/com/mod/coffeecraft/client/grinding/GrinderRenderer.java)

## Onde alterar

| Parte | Fonte |
| --- | --- |
| Beneficiamento e torra | [Receitas do mod](../../src/main/resources/data/coffeecraft/recipe/) |
| Fabricação e operação do torrador | [Receita de bancada](../../src/main/resources/data/coffeecraft/recipe/roaster.json) e [pacote roasting](../../src/main/java/com/mod/coffeecraft/coffee/roasting/) |
| Indicação da faixa | [Modelos de torra](../../src/main/resources/assets/coffeecraft/models/block/processing/) e [indicador do cliente](../../src/main/java/com/mod/coffeecraft/client/roasting/RoasterIndicator.java) |
| Registro dos moedores | [ModGrinders](../../src/main/java/com/mod/coffeecraft/registry/ModGrinders.java) |
| Interação, ciclos e dados salvos | [Pacote grinding](../../src/main/java/com/mod/coffeecraft/coffee/grinding/) |
| Aparência | [Modelos dos moedores](../../src/main/resources/assets/coffeecraft/models/block/grinding/) e [texturas dos grãos](../../src/main/resources/assets/coffeecraft/textures/item/processing/) |

## Validação

Os [GameTests do torrador](../../src/main/java/com/mod/coffeecraft/coffee/roasting/RoastingGameTests.java) exercitam a fabricação em sobrevivência, os grãos legados, a retirada nas bordas das faixas, o esgotamento de calor, a recarga, a quebra e a disputa pelo lote. O caso `splitRoastInPlace` retira metade do lote claro, fecha o menu e recupera a outra metade na faixa escura. Para verificar a indicação visual, acompanhe as mudanças de nome e cor mirando no bloco. Para verificar a persistência em servidor dedicado, feche o mundo com um lote carregado, reabra e confira o perfil e a quantidade na retirada.

O GameTest `manualGrinderProducesOneGroundCoffee` cobre a manivela e a produção de um pó. Os [GameTests de moagem](../../src/main/java/com/mod/coffeecraft/coffee/grinding/GrindingGameTests.java) verificam a seleção, o bloqueio após recarga, os dados antigos, a alimentação por funil, a pausa por redstone e os atributos do pó no barril e no chão.

O pó segue para o [preparo no coador](brewing.md).
