# Preparo e consumo

Ao obter um fruto de café ou um grão fresco, você desbloqueia no livro as receitas da chaleira e do moedor manual. Para fabricar os dois na bancada, separe quatro lingotes de ferro, uma tábua e um graveto.

1. Faça a chaleira vazia com dois lingotes lado a lado e um terceiro logo abaixo do lingote da esquerda. O padrão em V produz um balde.
2. Faça o moedor manual com o graveto no topo, o quarto lingote no meio e a tábua na base da mesma coluna. Use o moedor para [moer o grão torrado](processing.md).

## Como preparar o coado

1. Encha a chaleira vazia em uma fonte de água, coloque-a sobre uma fogueira acesa e recolha a chaleira quente com clique direito. A tag de fontes de calor também inclui a fogueira das almas.
2. Insira xícara vazia, filtro e pó de moagem média no coador, nessa ordem. Qualquer torra serve. Pó antigo sem ajuste conta como médio. As outras granulometrias ficam na mão e o filtro continua pronto para receber pó.
3. Despeje água da chaleira quente. Em sobrevivência, a chaleira volta ao estado vazio. Aguarde o término do gotejamento e retire a xícara com a mão vazia.
4. Consulte a descrição da xícara para conferir a torra do pó usado, inclusive depois de reabrir o mundo. Beba a xícara de café. Em sobrevivência, o consumo devolve a xícara vazia.

Antes de despejar a água, interaja com a mão vazia enquanto estiver agachado para recuperar o que já colocou. Quebrar o coador também devolve os insumos. A unidade de pó conserva seus componentes, inclusive após recarga. Um coador antigo já carregado devolve pó convencional de moagem média. Ao despejar a água, a infusão consome o filtro e o pó. O coador usa uma propriedade `stage` no `BlockState` para representar o conteúdo e o progresso entre os estados. A passagem do preparo para a xícara pronta usa um tick agendado no servidor. Modelos, partículas e sons dão feedback durante o uso.

Durante o preparo, a textura animada do modelo em uso mostra o café pingando entre o filtro e a xícara. A chaleira solta vapor pelo bico enquanto aquece e mantém um efeito mais suave depois de ferver.

## Serviço por goles

A xícara comporta 1 gole, o copo 2, a caneca 3 e o copão 4. A descrição do item mostra o saldo e a capacidade, inclusive quando está vazio. O coador serve uma xícara de coado por preparo.

| Recipiente novo | Receita de bancada |
| --- | --- |
| Copo | Cinco blocos de vidro em duas linhas, com o centro da linha superior vazio. |
| Caneca | Cinco tijolos no mesmo formato do copo. |
| Copão | Sete blocos de vidro em U, com três blocos na base e dois de cada lado acima dela. |

Cada dose ocupa um gole. Uma recarga exige espaço e a mesma bebida e qualidade. O serviço reserva uma unidade da pilha de recipientes vazios por vez e mantém a estampa. A máquina de expresso aceita os quatro tipos de recipiente.

Segure o botão de uso até terminar de beber, mesmo com fome cheia. Soltar antes conserva o saldo. Em sobrevivência, o último gole devolve o recipiente vazio na mão com a sua estampa. Em criativo, beber conserva o conteúdo. Xícaras de café de mundos antigos contêm um gole de coado.

## Como preparar expresso

| Peça | Receita de bancada |
| --- | --- |
| Máquina | Na primeira linha, ferro, cobre e ferro. Na segunda, cobre nas pontas. Na terceira, três lingotes de ferro. |
| Porta-filtro | Em um quadrado 2×2, dois lingotes de ferro acima de um lingote de cobre e um de ferro, nessa ordem. |
| Regulador de pressão | Cobre, pó de redstone e cobre na primeira linha, com um comparador abaixo da redstone. |

1. No inventário, pegue o pó fino com o cursor e clique com o botão direito sobre o porta-filtro para carregar uma unidade. Com o cursor vazio, o mesmo clique recupera o pó antes do uso.
2. Clique com o botão direito na máquina com a chaleira de água fria, o porta-filtro carregado e um recipiente. A máquina guarda uma carga de água e devolve a chaleira vazia. Uma xícara vazia aceita qualquer resultado.
3. Com as duas mãos vazias, dê um clique direito e solte. A máquina básica termina sozinha e serve expresso comum com pó fino de qualquer torra, inclusive da fornalha.
4. Agache e clique com o botão direito de mãos vazias para recolher o recipiente. O próximo clique agachado recupera o porta-filtro vazio para carregar outra dose.

Antes do início, retire o recipiente e o porta-filtro com os mesmos cliques agachados. Clique na máquina com uma chaleira vazia para recuperar a água. Ao iniciar, a máquina gasta a água e o pó juntos e trava as retiradas. Ao recarregar o mundo, o ciclo continua do tick salvo. Quebrar a máquina durante a extração devolve o recipiente com o saldo anterior e o porta-filtro vazio. Após a entrega, o recipiente cai com o saldo atualizado.

### Expresso premium

Instale um regulador com clique direito na máquina ociosa. O comparador usa quartzo do Nether. A melhoria fica instalada entre doses e é recuperada ao quebrar a máquina.

Prepare pó fino de torra média no torrador e no moedor. Inicie a extração, mantenha a mira na máquina e clique de novo com as duas mãos vazias quando o ponteiro entrar na faixa verde. Um toque de sino marca o início da faixa. Ela vai do tick ativo 40 ao 99, inclusive, e dura cerca de três segundos a 20 ticks por segundo. Até o tick 39, a pressão ainda está subindo. A partir do tick 100, a extração passou do ponto. A máquina regulada encerra sozinha no tick 130.

O mostrador informa por que saiu expresso comum quando o clique foi cedo ou tarde, quando o ciclo encerrou sozinho ou quando o pó tinha outra torra. Quando a qualidade produzida difere da que já está num recipiente parcial, a máquina preserva seu saldo e guarda uma dose. Clique com um recipiente vazio ou compatível para trocar e servir. Também é possível retirar o recipiente anterior com clique agachado e instalar outro depois. Quebrar a máquina nesse estado devolve os itens e descarta a dose pendente.

## Onde alterar

| Parte | Fonte |
| --- | --- |
| Fabricação e descoberta | [Receita da chaleira](../../src/main/resources/data/coffeecraft/recipe/kettle.json), [receita do moedor](../../src/main/resources/data/coffeecraft/recipe/coffee_grinder.json) e [avanço de descoberta](../../src/main/resources/data/coffeecraft/advancement/recipes/first_coffee.json) |
| Encher, aquecer e recolher | [Pacote brewing](../../src/main/java/com/mod/coffeecraft/coffee/brewing/), [ModKettle](../../src/main/java/com/mod/coffeecraft/registry/ModKettle.java) e [tag de calor](../../src/main/resources/data/coffeecraft/tags/block/heat_sources.json) |
| Ingredientes, sequência e retirada | [PourOverBlock](../../src/main/java/com/mod/coffeecraft/coffee/brewing/PourOverBlock.java) e [ModCoffee](../../src/main/java/com/mod/coffeecraft/registry/ModCoffee.java) |
| Serviço e consumo | [DrinkPortion](../../src/main/java/com/mod/coffeecraft/coffee/drink/DrinkPortion.java) e [CoffeeCupItem](../../src/main/java/com/mod/coffeecraft/coffee/drink/CoffeeCupItem.java) |
| Montagem e ciclo do expresso | [Pacote espresso](../../src/main/java/com/mod/coffeecraft/coffee/espresso/), [ModEspresso](../../src/main/java/com/mod/coffeecraft/registry/ModEspresso.java) e [mostrador](../../src/main/java/com/mod/coffeecraft/client/brewing/EspressoIndicator.java) |
| Aparência e feedback | [Blockstate do coador](../../src/main/resources/assets/coffeecraft/blockstates/pour_over.json), [modelos de preparo](../../src/main/resources/assets/coffeecraft/models/block/brewing/), [eventos de som](../../src/main/resources/assets/coffeecraft/sounds.json), [áudio](../../src/main/resources/assets/coffeecraft/sounds/brewing/) e [traduções](../../src/main/resources/assets/coffeecraft/lang/) |

## Validação

Os [GameTests de recipientes](../../src/main/java/com/mod/coffeecraft/coffee/drink/DrinkGameTests.java) verificam receitas, saldo, recargas, recusas, consumo, modos de jogo e persistência da estampa.

Os [GameTests de expresso](../../src/main/java/com/mod/coffeecraft/coffee/espresso/EspressoGameTests.java) cobrem receitas, preparo com grão da fornalha, recuperação antes do início, parada nos limites da faixa e conclusão automática. Também exercitam dois operadores, recarga, quebra e troca de recipiente quando uma dose aguarda serviço.

Em `BrewingGameTests`, `firstCoffeeUnlocksEquipment` verifica o desbloqueio das duas receitas com cada item de descoberta. `craftStarterEquipmentWithFourIngots` monta as receitas carregadas da chaleira, do balde e do moedor e confere os três resultados.

`brewAndDrinkCoffee` cobre aquecimento, esvaziamento da chaleira, preparo, consumo, devolução da xícara e ausência de uma segunda porção. `breakingLoadedBrewerReturnsInputs` cobre a devolução da xícara, do filtro e do pó ao quebrar o coador carregado antes do preparo, incluindo os componentes de torra escura e moagem média. Os testes de sobrevivência também percorrem os caminhos da fornalha e do torrador até a entrega de uma xícara. Os dois casos estão em [BrewingGameTests](../../src/main/java/com/mod/coffeecraft/coffee/brewing/BrewingGameTests.java). Para alterações de apresentação, verifique o estado visual e o som no cliente. Para a entrega da primeira xícara, verifique também a cadeia completa em sobrevivência.
