# Preparo e consumo

1. Encha a chaleira vazia em uma fonte de água, coloque-a sobre uma fogueira acesa e recolha a chaleira quente com clique direito. A tag de fontes de calor também inclui a fogueira das almas.
2. Insira xícara vazia, filtro e pó no coador, nessa ordem.
3. Despeje água da chaleira quente. Em sobrevivência, a chaleira volta ao estado vazio. Aguarde o término do gotejamento e retire a xícara com a mão vazia.
4. Beba a xícara de café. Em sobrevivência, o consumo devolve a xícara vazia.

Antes de despejar a água, interaja com a mão vazia enquanto estiver agachado para recuperar o que já colocou. O coador usa uma propriedade `stage` no `BlockState` para representar o conteúdo e o progresso entre os estados. A passagem do preparo para a xícara pronta usa um tick agendado no servidor. Modelos, partículas e sons dão feedback durante o uso.

Durante o preparo, a textura animada do modelo em uso mostra o café pingando entre o filtro e a xícara. A chaleira solta vapor pelo bico enquanto aquece e mantém um efeito mais suave depois de ferver.

## Onde alterar

| Parte | Fonte |
| --- | --- |
| Encher, aquecer e recolher | [Pacote brewing](../../src/main/java/com/mod/coffeecraft/coffee/brewing/), [ModKettle](../../src/main/java/com/mod/coffeecraft/registry/ModKettle.java) e [tag de calor](../../src/main/resources/data/coffeecraft/tags/block/heat_sources.json) |
| Ingredientes, sequência e retirada | [PourOverBlock](../../src/main/java/com/mod/coffeecraft/coffee/brewing/PourOverBlock.java) e [ModCoffee](../../src/main/java/com/mod/coffeecraft/registry/ModCoffee.java) |
| Consumo | [CoffeeCupItem](../../src/main/java/com/mod/coffeecraft/coffee/drink/CoffeeCupItem.java) |
| Aparência e feedback | [Blockstate do coador](../../src/main/resources/assets/coffeecraft/blockstates/pour_over.json), [sons](../../src/main/resources/assets/coffeecraft/sounds.json) e [traduções](../../src/main/resources/assets/coffeecraft/lang/) |

## Validação

`brewAndDrinkCoffee` cobre aquecimento, esvaziamento da chaleira, preparo, consumo, devolução da xícara e ausência de uma segunda porção. `breakingLoadedBrewerReturnsInputs` cobre a devolução da xícara, do filtro e do pó ao quebrar o coador carregado antes do preparo. Os dois casos estão em [BrewingGameTests](../../src/main/java/com/mod/coffeecraft/coffee/brewing/BrewingGameTests.java). Para alterações de apresentação, verifique o estado visual e o som no cliente. Para a entrega da primeira xícara, verifique também a cadeia completa em sobrevivência.
