# Cultivo e obtenção

O jogador encontra cafeeiros silvestres e colhe o fruto com clique direito em folhas maduras. A colheita mantém a folha e reinicia a maturação. Ticks aleatórios fazem o fruto voltar, e farinha de osso adianta a maturação. A muda cresce como árvore e também pode ser fabricada com grão fresco.

A geração usa três grupos de biomas no Overworld. As tags incluem selva, selva esparsa, selva de bambu, floresta comum e savana. O grão fresco também pode aparecer em baús selecionados de casas de vila e minas abandonadas. A madeira tem toras, tábuas e peças de construção registradas.

## Onde alterar

| Parte | Fonte |
| --- | --- |
| Maturação, colheita e farinha de osso | [CoffeeLeavesBlock](../../src/main/java/com/mod/coffeecraft/coffee/cultivation/CoffeeLeavesBlock.java) |
| Blocos e muda | [ModCoffeeWood](../../src/main/java/com/mod/coffeecraft/registry/ModCoffeeWood.java) e [receita da muda](../../src/main/resources/data/coffeecraft/recipe/coffee_sapling.json) |
| Modelos de bloco | [Cafeeiro](../../src/main/resources/assets/coffeecraft/models/block/cultivation/) e [madeira](../../src/main/resources/assets/coffeecraft/models/block/coffee_wood/) |
| Geração | [Features](../../src/main/resources/data/coffeecraft/worldgen/), [tags de bioma](../../src/main/resources/data/coffeecraft/tags/worldgen/biome/) e [modificadores](../../src/main/resources/data/coffeecraft/neoforge/biome_modifier/) |
| Grãos em baús | [Modificador de loot](../../src/main/resources/data/coffeecraft/loot_modifiers/fresh_coffee_in_chests.json) e [tabela](../../src/main/resources/data/coffeecraft/loot_table/chests/fresh_coffee_beans.json) |

## Validação

O GameTest `harvestingFruitLeavesTheTreeIntact` cobre a entrega do fruto e o retorno da folha ao estágio inicial. Para mudanças de maturação, cubra o estágio afetado com condições controladas. Para mudanças de geração, confira árvores e colheita acessível em chunks novos, em múltiplas seeds e nos biomas afetados. Em sobrevivência, verifique a rota do grão de baú até uma muda plantada.

O fruto e o grão fresco entram nas [receitas de beneficiamento](processing.md).
