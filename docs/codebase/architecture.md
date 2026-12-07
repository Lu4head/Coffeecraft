# Arquitetura do mod

O Coffeecraft usa um único módulo Gradle. O código das mecânicas fica agrupado por funcionalidade, com pontos de entrada para o ciclo de vida do NeoForge. Comece com classes concretas próximas de quem as usa. Introduza uma classe compartilhada quando houver uma regra com mais de um consumidor ou uma responsabilidade que mereça teste próprio.

## Ciclo de vida do mod

O jogo controla o ciclo de vida e chama interações de blocos e itens, ticks e eventos. [CoffeeCraft](../../src/main/java/com/mod/coffeecraft/CoffeeCraft.java) registra o conteúdo comum no barramento do mod. Os `DeferredRegister` em [registry](../../src/main/java/com/mod/coffeecraft/registry/) associam itens, blocos e outros objetos a IDs. Os exemplos abaixo mostram a implementação atual e onde entram responsabilidades previstas. [NeoForge 1.21.1 — Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)

| Responsabilidade | Lugar previsto | Exemplo do Coffeecraft |
| --- | --- | --- |
| Inicialização | `CoffeeCraft` | Conectar os registros comuns aos eventos do NeoForge. |
| Declarações de registro | `registry` | `ModGrinders` declara os moedores, seus itens e tipos de `BlockEntity`. |
| Interação no jogo | Classes da funcionalidade | `GrinderBlock` recebe o clique e encaminha a ação à instância naquela posição. |
| Regras da mecânica | Classes da funcionalidade | `PourOverBlock` valida a sequência do coado e conduz as transições no servidor. |
| Estado de cada instância | Mecanismo de persistência do jogo | `GrinderBlockEntity` guarda grãos e progresso. |
| Apresentação | Assets e traduções, com classes de cliente quando necessário | Modelos do coador variam com o estado do bloco. Futuras telas leem o estado sincronizado. |

Prefira o ponto de extensão mais próximo da mecânica. Use o método de interação do bloco para um clique tratado pelo próprio bloco. Use um listener de evento quando a mecânica depende de um acontecimento global do jogo. Registros declaram conteúdo, enquanto a lógica de uso fica com a funcionalidade. Resolva os objetos registrados no ponto em que são necessários e respeite a ordem do ciclo de vida.

## Limites entre funcionalidades

O pacote `coffee` reúne o fluxo atual, com [guias por mecânica](../gameplay/README.md). Escritório, ritual e Coffeeland pertencem ao [roteiro](../design-coffeecraft.md). A divisão de responsabilidades prevista para essa integração é a seguinte.

- **Cafés e preparo.** O pacote `coffee` cuida do cafeeiro, das estações e das bebidas. O produto final é um item que outras mecânicas podem reconhecer.
- **Escritório.** O pacote `furniture` cuida dos blocos de mobiliário, do assento e da ocupação da poltrona. O ritual consulta a ocupação válida por essa funcionalidade.
- **Ritual.** O pacote `ritual` verifica condições de fim de expediente e abre a entrada. Ele usa a bebida consumida e o estado do escritório, e chama a travessia quando o jogador entra no portal.
- **Coffeeland.** O pacote `coffeeland` cuida do destino dimensional, da chegada segura e do retorno. A geração do mundo começa em recursos de dados, com classes Java quando houver comportamento próprio.

O fluxo esperado vai da conclusão do consumo à avaliação do ritual, e da travessia à transição de dimensão. A receita da máquina decide qual bebida foi produzida. O ritual decide se aquela bebida e o ambiente permitem abrir a entrada. A travessia resolve o destino. Mantenha essas decisões em seus respectivos pacotes para poder evoluir preparo e geração de mundo de forma independente.

## Cliente e servidor

- **Servidor lógico.** Valida ações, consome ingredientes, cria resultados, atualiza o mundo e teleporta jogadores. Revalida os requisitos no momento da ação, inclusive para pedidos vindos da tela de uma estação.
- **Cliente lógico.** Exibe a interface, animações e feedback. Quando uma interação exigir comunicação, envie a intenção do jogador e sincronize o estado necessário para a apresentação.
- **Cliente físico.** Isole imports de `net.minecraft.client.*` e registros de renderização nas classes de cliente. Uma checagem de lado durante a interação cobre a lógica de jogo, enquanto a separação de classes protege o carregamento em servidor dedicado. Single-player também tem um servidor lógico, portanto a validação em cliente local deve ser complementada com servidor dedicado ao mexer nessa fronteira. [NeoForge 1.21.1 — Sides](https://docs.neoforged.net/docs/1.21.1/concepts/sides/)

## Estado, persistência e dados

| Informação | Onde guardar | Exemplo |
| --- | --- | --- |
| Propriedades simples de um bloco | `BlockState` | Orientação da poltrona, estágio do fruto na folha e torrador ligado. |
| Estado de uma estação por posição | `BlockEntity` | Inventário e progresso do torrador. |
| Propriedade que acompanha uma pilha | `DataComponentType` quando o ID do item for insuficiente | Perfil de torra preservado quando os grãos são moídos. |
| Registro persistente consultado entre dimensões | `SavedData` no Overworld para o caso de retorno | Origem da viagem de cada jogador, indexada por UUID. |
| Conteúdo ajustável | Recursos de dados do jogo | Receitas, tags, loot, avanços, biomas e configuração de dimensão. |

Ao alterar a persistência, defina o que acontece ao salvar, reabrir, descarregar um chunk ou remover o bloco. Para uma estação, trate consumo e produção como uma operação do servidor. Se faltar entrada ou espaço de saída, o estado deve continuar válido e o jogador deve poder recuperar seu lote conforme a regra da estação. Use campos estáticos para constantes e referências de registro. O estado mutável de uma partida pertence ao mundo, à instância do bloco, à entidade ou à pilha que o possui. [NeoForge 1.21.1 — Block Entities](https://docs.neoforged.net/docs/1.21.1/blockentities/), [Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/), [Saved Data](https://docs.neoforged.net/docs/1.21.1/datastorage/saveddata/)

Preserve IDs como `coffeecraft:coffeeland` após publicá-los. Mundos salvos e datapacks podem referenciar esses IDs. Ao mudar um formato persistido, decida como ler dados antigos e testar a atualização antes de incorporá-la.

## Exemplo de divisão do torrador

`RoasterBlock` recebe o clique e identifica a instância alvo. `RoasterBlockEntity` possui o lote e aplica regras de inserção, progresso e retirada. Se as faixas de torra precisarem ser usadas por mais de uma estação ou forem complexas o suficiente para teste isolado, um `RoastProfile` ou uma classe de cálculo pode receber o progresso como valor e devolver o perfil. Uma futura `RoasterScreen` mostra o estado recebido do servidor. O primeiro torrador cabe nessas responsabilidades sem precisar de uma hierarquia de máquinas.

Consulte [Testes](../development/testing.md) para validar mudanças nessas fronteiras e [Logs e desempenho](../development/logging.md) para diagnosticar falhas, ticks lentos e travessias.
