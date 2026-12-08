# Coffeecraft — design e roteiro de desenvolvimento

O Coffeecraft é um mod para Minecraft Java 1.21.1 com NeoForge. No Overworld, o jogador aprende a produzir café da colheita à xícara. Em uma cafeteria gerada pelo mundo, a pior bebida da casa custa caro e, à meia-noite, seu último gole arrasta o jogador para Coffeeland. Lá, ele precisa explorar o bosque e preparar uma boa xícara para abrir a saída.

O projeto prevê uma árvore de café frutífera, quatro métodos de preparo, quatro recipientes, moedores manual e elétrico, chaleira, impressão de estampas, o Baristinha e integrações com mods de cozinha. As regras deste roteiro descrevem a experiência desejada. O [mapa de mecânicas](gameplay/README.md) aponta para o código e os testes do protótipo atual.

## Progressão do jogador

```text
Arvore de cafe -> fruto -> grao fresco -> secagem -> torra -> moagem
                                                                 |
                                                            po de cafe
                                                                 |
Agua -> chaleira ou aquecimento na estacao ----------------------+
                                                                 |
                                      coado / expresso / prensa / italiana

Cafeteria do Overworld -> descafeinado a meia-noite -> cafeteria em ruinas
                                                              |
                                retorno <- dose local <- Bosque das Cerejas
```

As primeiras xícaras ensinam o processo e já servem como recompensa. A máquina básica de ferro e cobre serve expresso comum no Overworld. O primeiro premium combina a melhoria da máquina após obter um comparador com o domínio da torra, da moagem e da pressão. A viagem a Coffeeland começa ao investigar uma cafeteria gerada no Overworld e seguir a pista deixada pelos antigos clientes.

## Do cafeeiro à xícara

| Etapa | O que o jogador faz | Implementação proposta |
| --- | --- | --- |
| Encontrar café | Colhe frutos das folhas de uma árvore de café silvestre. Também pode encontrar grãos frescos em baús de estruturas. | Gerar árvores nos biomas definidos e inserir grãos em tabelas de loot selecionadas. |
| Plantar e colher | Planta uma muda de café em solo próprio para árvores. Colhe as frutas maduras diretamente das folhas e pode voltar depois para outra colheita. | Proposta de colheita por clique, com fruto visível e regeneração por ticks aleatórios. Uma receita de grão fresco para muda preserva a rota de plantio a partir dos baús. |
| Beneficiar | Obtém grãos frescos da fruta e seca esses grãos para preparar a torra. | Usar receitas simples no protótipo. Testar a quantidade por colheita com o tempo de regeneração das folhas e o tamanho da copa. |
| Torrar | Coloca grãos verdes e combustível no torrador. Retira os grãos na faixa clara, média ou escura. Passar da faixa escura gera grãos queimados. | `BlockEntity` com entrada, combustível, progresso e perfil atual. Mostrar o perfil por nome e cor. O slot de grãos permite retirar parte ou todo o lote no ponto exibido. Cronometrar somente durante processamento ativo em chunk carregado. |
| Moer | Seleciona a moagem antes de carregar os grãos. Gira a manivela do manual ou aciona o elétrico com redstone. | Ambos travam o ajuste por lote e preservam a torra. Uma fonte de energia alternativa para o elétrico segue em planejamento. |
| Aquecer | Enche a chaleira e coloca sobre uma fonte de calor. Usa a água quente nas estações que a pedem. | Proposta de chaleira colocável com estados vazia, fria, aquecendo e quente. Começar com fogueira vanilla como fonte de calor e sinalizar o término com vapor e som. |

A ordem acompanha o preparo real em linhas gerais. O jogador seca o grão fresco, torra o grão verde, mói o grão torrado e usa água quente para extrair a bebida. Mais tarde, um secador pode ganhar função própria se o tempo de secagem criar uma escolha interessante para quem cultiva vários lotes.

### Distribuição e crescimento no Overworld

- **Geração natural.** A árvore de café é pequena o suficiente para o jogador alcançar os frutos do chão. Usar `PlacedFeature` para a colocação e Biome Modifiers para associá-la a tags de biomas. Todos os cafeeiros do Overworld fornecem o mesmo fruto. [NeoForge 1.21.1 — Biome Modifiers](https://docs.neoforged.net/docs/1.21.1/worldgen/biomemodifier/)
- **Baús.** Grãos frescos podem aparecer em baús de vilas, em vagões com baú de minas abandonadas e, futuramente, em outras estruturas escolhidas. Usar um Global Loot Modifier com condições para as tabelas alvo, preservando os saques já oferecidos pelas estruturas. [NeoForge 1.21.1 — Global Loot Modifiers](https://docs.neoforged.net/docs/1.21.1/resources/server/loottables/glm/)
- **Cultivo e colheita.** A proposta é usar a mesma árvore para geração silvestre e plantio. As folhas maduras voltam ao estado sem fruto após a colheita. O intervalo até frutificar e a quantidade por folha ficam para playtest.
- **Madeira de café.** Começar com tora, tora descascada, tábuas, laje e escada. Completar a família com madeira, madeira descascada, cercas, portões, portas, alçapões, placas, placas suspensas, botão, placa de pressão, barco e barco com baú. Usar receitas e tags vanilla onde se aplicarem.

| Biomas da primeira entrega | Frequência proposta | Distribuição |
| --- | --- | --- |
| Selva (`minecraft:jungle`), selva esparsa (`minecraft:sparse_jungle`) e selva de bambu (`minecraft:bamboo_jungle`) | Alta | Pequenos grupos no sub-bosque e nas clareiras. |
| Floresta comum (`minecraft:forest`) | Média | Grupos pequenos entre árvores e às bordas das clareiras. |
| Savana (`minecraft:savanna`) | Baixa | Pés isolados, com preferência por áreas próximas de acácias ou trechos mais verdes. |

### Qualidade e ritmo

| Estação | Interação proposta | Feedback no bloco |
| --- | --- | --- |
| Coador | Colocar filtro, pó de moagem média e xícara. Verter água quente da chaleira. | Fio de água, gotejamento e nível da xícara subindo. |
| Máquina de expresso | Colocar pó fino no porta-filtro, abastecer, encaixar o recipiente e iniciar. Na máquina regulada, encerrar o fluxo pela posição do ponteiro. | Trava, vapor e jato curto. O mostrador marca a faixa de pressão e um som indica quando ela começa. |
| Prensa francesa | Adicionar pó grosso e água quente. Depois da infusão, pressionar o êmbolo e servir. | Mudança de cor durante a infusão e êmbolo descendo sob comando do jogador. |
| Cafeteira italiana | Colocar água fria na base e pó médio-fino no cesto. Fechar, colocar sobre uma fonte de calor e servir quando terminar. | Vapor, borbulhamento e som final de preparo. |

- **Expresso premium.** Instalar uma vez na máquina o regulador feito com cobre, redstone e um comparador. O quartzo do comparador situa essa melhoria após a primeira ida ao Nether na progressão típica. Com pó fino de torra média, encerrar a extração dentro da faixa marcada rende premium. Parar cedo, tarde ou esperar o fim automático rende comum com indicação do motivo. Começar o playtest com uma faixa de 60 ticks (cerca de três segundos).
- **Erros recuperáveis.** Pó grosso na máquina ou grão queimado no moinho deve receber feedback e ficar disponível para retirada. Uma extração em andamento tem uma única saída. Retirar itens durante o preparo deve seguir uma regra visível.
- **Tempo de espera.** Cada faixa de torra deve durar o suficiente para ler o indicador e reagir sob latência de servidor. Começar com lotes pequenos e tempos curtos. Variar as interações de cada método para que o ritmo dependa também do que o jogador faz.

## Recipientes e estampas

| Recipiente | Capacidade |
| --- | --- |
| Xícara | 1 gole |
| Copo | 2 goles |
| Caneca | 3 goles |
| Copão | 4 goles |

A proposta é que cada consumo concluído retire um gole, mesmo com a barra de fome cheia. No último gole, o mesmo recipiente volta ao estado vazio, preservando a estampa. O rendimento do equipamento determina quanto pode ser servido. A capacidade maior permite guardar mais café, e enchimento e consumo alteram o saldo de goles. O primeiro protótipo deve informar esse saldo na descrição do item.

A **impressora de canecas** recebe uma caneca vazia, um molde de estampa e pigmento. A primeira versão usa um catálogo de estampas originais com prévia e confirmação. Armazenar o identificador da estampa na caneca e preservá-lo no serviço, no consumo e ao reabrir o mundo. A seleção de estampas, o custo e a origem dos moldes ficam para o protótipo.

## Baristinha

O jogador contrata o Baristinha e fornece café pronto para ativar a aceleração. A proposta inicial usa uma contratação paga uma vez e uma porção de café por período de trabalho. Começar com uma fornalha vinculada pelo jogador e sinalizar quando o ajudante está trabalhando ou aguardando café. Definir como ele aparece, o custo e a duração durante o protótipo.

O servidor valida o vínculo e aplica um bônus limitado a uma estação carregada e apta a trabalhar. O bônus preserva os requisitos normais de combustível, receita e espaço de saída. Dois ajudantes na mesma estação usam um único bônus. Verificar a integração com a fornalha vanilla antes de adicionar outras estações, bem como salvar o vínculo e o tempo restante e tratar a remoção do bloco.

## Compatibilidade opcional

- **Farmer's Delight.** Prototipar uma receita de beneficiamento do fruto na tábua de corte, em paralelo à rota própria do Coffeecraft. Testar as receitas condicionadas à presença do mod. [Farmer's Delight para Minecraft 1.21.1](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/all?version=1.21.1)
- **Cooking for Blockheads.** Prototipar a integração pela cozinha, começando com receitas de equipamentos e recipientes que possam ser exibidas ou fabricadas pelo fluxo suportado. Validar os pontos de extensão disponíveis na versão-alvo antes de decidir como conectar estações ou armazenagem. As interações especiais continuam nos blocos de café. [Cooking for Blockheads para NeoForge 1.21.1](https://modrinth.com/mod/cooking-for-blockheads/version/ZjiYlt4A)
- Testar o Coffeecraft sozinho, com cada integração separada e com os dois mods juntos. Manter referências opcionais isoladas do carregamento normal.

## O Descafeinado da Casa

### A cafeteria no Overworld

Cafeterias aparecem pelo Overworld como dungeons que o jogador pode investigar durante o dia. No balcão, uma placa anuncia o **Descafeinado da Casa** por um preço absurdo em esmeraldas. A dose é velha, requentada e vendida como luxo. Um recibo ou bilhete deixado na cozinha relata o sumiço de alguém que terminou a bebida ali à meia-noite.

### O último gole

Ao terminar a dose dentro da cafeteria, na janela da meia-noite, o jogador sofre lentidão, a visão escurece e o som de batimentos some quando a tela apaga. A sequência dura poucos segundos e termina com a travessia forçada para Coffeeland. O personagem chega com vida e inventário preservados. Quem estiver por perto no Overworld ouve a xícara bater no chão e vê o jogador desaparecer.

## Coffeeland

### A cafeteria em ruínas

O jogador reaparece em segurança atrás do balcão da cafeteria correspondente. A planta e os pontos de referência continuam reconhecíveis. O cardápio está caído, parte do teto cedeu, blocos da dimensão compõem o piso e as paredes, e raízes de um cafeeiro atravessam a estrutura. Pela janela ou pela abertura na parede, já se vê o **Bosque das Cerejas**, com copas verdes e vermelhas e uma trilha que parte da ruína. A cafeteria serve de abrigo e guarda as ferramentas para o desafio.

### A xícara de volta

1. Seguir a trilha e colher cerejas maduras de um cafeeiro local.
2. Voltar à cafeteria e usar as estações para beneficiar, torrar, moer e preparar a dose. Um caderno manchado no balcão orienta o preparo. No primeiro playtest, experimentar pistas de cor e aroma para comunicar a torra adequada.
3. Servir a dose correta no mesmo balcão onde o descafeinado foi comprado. A partir daí, a porta da frente permite ao jogador voltar ao Overworld quando quiser. Uma tentativa malsucedida deixa disponíveis os meios para colher mais frutos e preparar outra dose.

A primeira visita ensina a reconhecer como uma variedade de grão pede outro preparo. O jogador pode continuar explorando depois de liberar a saída e levar mudas para cultivar no Overworld. Um molde de estampa do bosque é uma opção de recompensa adicional.

### Regras de travessia e questões de playtest

- O servidor avalia bebida, estrutura e horário no último gole. Cada viagem registra a origem e o estado de liberação da saída por jogador. A volta procura uma posição segura na cafeteria de origem, com uma posição segura perto do ponto de reaparecimento global como alternativa se a origem estiver inacessível.
- Testar preço, frequência das cafeterias, largura da janela e clareza das pistas. Avaliar também o ponto de reaparecimento após morte e a retomada após desconexão para manter o desafio recuperável.
- A direção narrativa inicial deixa a causa da punição em aberto. A própria cafeteria parece reagir ao jogador.

A expansão da dimensão pode acrescentar encostas de plantação, um rio cor de café, fazendas abandonadas e torrefações com variedades regionais. Uma criatura dispersora de sementes ajuda a dar vida ao bosque. Ingredientes e materiais locais podem render perfis, receitas e mobiliário próprios.

## Estrutura técnica

Os guias de [arquitetura](codebase/architecture.md) e [estrutura](codebase/project-structure.md) descrevem o ciclo de vida do mod, a persistência e a organização de código e recursos. As diretrizes abaixo orientam a evolução das mecânicas.

- **Registros e apresentação.** Usar os `DeferredRegister` existentes como ponto de partida. Organizar por funcionalidade à medida que surgirem cultivo, estações, estruturas e travessia. Manter renderização, modelos e telas no lado cliente. Preparar textos em `pt_br` e `en_us`. [NeoForge 1.21.1 — Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- **Receitas e itens.** Usar itens distintos para fruto, grão fresco, grão verde, grão torrado, pó e cada tipo de recipiente. A proposta é guardar bebida, goles restantes e estampa em Data Components persistentes e sincronizados. O tipo de recipiente determina a capacidade. O perfil de torra acompanha o grão torrado, o pó e o coado. Manter receitas de bancada, tags, loot e avanços em dados. [NeoForge 1.21.1 — Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/), [NeoForge 1.21.1 — Recipes](https://docs.neoforged.net/docs/1.21.1/resources/server/recipes/)
- **Estações.** Usar estado de bloco para direção e aparência de atividade. Usar `BlockEntity` para inventário e progresso. O servidor valida interações, insumos, espaço para saída e mudanças de fase, enquanto o cliente anima o estado sincronizado. Começar com interação direta. Compartilhar regras de água, moagem ou serviço à medida que mais estações precisem delas. [NeoForge 1.21.1 — Block Entities](https://docs.neoforged.net/docs/1.21.1/blockentities/)
- **Recursos.** Manter modelos, texturas, sons e traduções em `src/main/resources`. Usar o diretório `src/generated/resources` já configurado para recursos produzidos pelo datagen. Incrementar as artes com cada entrega para que ela possa ser testada durante uma partida.

## Roteiro de implementação

Cada etapa termina com uma experiência demonstrável. No início da implementação, transforme as regras verificáveis de cada critério de aceite em testes automatizados. Na conclusão, execute pelo wrapper os casos aplicáveis e registre as verificações em jogo que completam o aceite. Inclua e verifique os [diagnósticos](development/logging.md) pertinentes a falhas, mudanças de estado e desempenho. Os [critérios de testes](development/testing.md) detalham as evidências esperadas.

A primeira xícara testa a cadeia completa em uma estação. O ritual depende do consumo por goles. O desafio em Coffeeland usa o que o jogador aprendeu sobre preparo e apresenta uma variedade local de café.

| Etapa | Depende de | Entrega | Critério de aceite |
| --- | --- | --- | --- |
| 0. Base do mod | Template | Aba criativa, registros iniciais e conteúdo de exemplo removido. | O projeto compila e entra em um mundo local. O servidor dedicado carrega o mod. |
| 1. Primeiro café coado | 0 | Árvore frutífera, madeira básica, grãos em baús, beneficiamento, torra inicial em forno, moedor manual, chaleira, coador animado e xícara. | Em sobrevivência, o jogador colhe e replanta a árvore, esquenta água, opera o coador e recupera a xícara depois de beber. As folhas voltam a dar fruto. |
| 2. Expresso e serviço | 1 | Torrador com perfis, máquina de expresso, regulador de pressão e quatro recipientes. | A máquina básica produz comum com grãos da fornalha. Na máquina regulada, o jogador consegue repetir o premium controlando a extração. Os quatro recipientes devolvem o item vazio após exatamente 1, 2, 3 ou 4 goles. |
| 3. Cafeteria e ritual | 2 para o serviço por goles | Estrutura no Overworld, Descafeinado da Casa, pistas e sequência de punição. | O último gole aciona a sequência apenas na cafeteria e na janela da meia-noite. O jogador consegue deduzir onde e quando beber pelas pistas da estrutura. |
| 4. Ida e volta | 0 para o protótipo técnico, 3 para integrar | Dimensão mínima, cafeteria correspondente e retorno individual. | Em servidor dedicado, cada jogador chega em segurança à cafeteria correspondente e pode voltar à origem quando a saída é liberada. |
| 5. Primeira região | 4 | Bosque das Cerejas, desafio de preparo, mudas e material decorativo. | O jogador encontra os grãos locais, consegue repetir o preparo após um erro e abre a saída ao servir a dose correta. Pode explorar antes de voltar com recursos. |
| 6. Métodos e oficina | 2 | Prensa francesa, cafeteira italiana, moedor elétrico, família de madeira e impressora de canecas. | Cada método tem interação e animação próprias. O moedor elétrico retoma o lote após falta de energia. A caneca conserva a estampa em todo o ciclo. |
| 7. Baristinha | 2 | Contratação, fornecimento de café, vínculo com estação e aceleração. | Uma fornalha vinculada processa mais rápido enquanto o ajudante está ativo e volta ao ritmo normal após o efeito. |
| 8. Integrações opcionais | 1 para começar, 6 para validar o conjunto | Farmer's Delight e Cooking for Blockheads. | Os fluxos escolhidos funcionam com cada mod e com ambos. A cadeia de café também funciona com o Coffeecraft sozinho. |
| 9. Expansão de Coffeeland | 5 | Variedades, receitas, regiões, estruturas e criaturas da dimensão. | Cada adição oferece uma razão concreta para explorar ou mudar a forma de preparar café. |

### Propostas OpenSpec da etapa 2

Antes da etapa 2, a mudança [Custo da primeira xícara](../openspec/changes/lower-first-cup-cost/specs/starter-coffee-equipment/spec.md) propõe reduzir a chaleira de seis para três lingotes. Com o lingote do moedor manual, os dois equipamentos passam de sete para quatro lingotes. O objetivo é preparar o coado na primeira sessão de sobrevivência.

Os dois moedores preservam a torra e permitem selecionar quatro granulometrias. O elétrico usa redstone. O pó médio serve para o coado e o pó fino alimenta o porta-filtro da máquina de expresso. Consulte o [mapa de mecânicas](gameplay/README.md) para os fluxos e testes existentes.

| Ordem | Mudança | Resultado a demonstrar |
| --- | --- | --- |
| 1 | [Torrador com perfis](../openspec/specs/coffee-roasting/spec.md) | Retirar um lote na faixa média e conservar o perfil depois de salvar. |
| 2, após o torrador | [Ajuste de moagem](../openspec/specs/coffee-grinding/spec.md) | Dividir os grãos de mesma torra entre dois lotes e obter pó médio para o coador e fino para o expresso. |
| Em paralelo a 1 e 2 | [Serviço por goles](../openspec/specs/drink-service/spec.md) | Servir doses sucessivas, consultar o saldo e recuperar cada recipiente no último gole. |
| 3, após moagem e serviço | [Máquina de expresso](../openspec/specs/espresso-extraction/spec.md) | Extrair um expresso comum e um premium, repetindo a receita premium em uma xícara. |

Cada mudança contém proposta, decisões de design e tarefas junto à spec. A próxima rodada de especificação pode detalhar a cafeteria e o ritual da meia-noite. A dimensão mínima pode ser prototipada em paralelo. A proposta da máquina de expresso ainda cita o ritual anterior como motivação. O roteiro atual trata o premium como conquista do preparo.

### Subtarefas da primeira entrega

- [ ] **0.1 — Ambiente.** Executar `gradlew.bat build` com Java 21 e validar `runClient` e `runServer` no template.
- [ ] **0.2 — Identidade.** Substituir aba, registros e configuração de exemplo conforme entram os registros reais. Conferir nome público e traduções.
- [ ] **1.1a — Árvore e colheita.** Registrar a muda, folhas frutíferas, fruto, tora e tábuas. Implementar maturação, colheita direta e renovação das folhas. Verificar plantio e crescimento da muda.
- [ ] **1.1b — Cafeeiro silvestre.** Adicionar geração nos cinco biomas. Verificar múltiplas seeds, incluindo partidas iniciadas longe de selvas, e confirmar que as árvores geradas têm folhas frutíferas acessíveis.
- [ ] **1.1c — Baús.** Incluir grãos frescos em tabelas selecionadas de vilas e minas abandonadas. Validar a rota dos grãos de baú até a obtenção de uma muda de café.
- [ ] **1.2 — Beneficiamento e torra.** Registrar grão verde e torrado. Adicionar receitas de preparação e torra provisória no forno.
- [ ] **1.3 — Moedor manual e chaleira.** Implementar ajuste de moagem, manivela, enchimento e aquecimento. Verificar mudança de ajuste durante o uso e recuperação da água ao cancelar uma ação inválida.
- [ ] **1.4 — Coador e xícara.** Implementar filtro, água quente, gotejamento animado, serviço e consumo de um gole. Adicionar modelos, sons, traduções e os avanços que ensinam o preparo.
- [ ] **1.5 — Partida de verificação.** Fazer a cadeia completa em um mundo de sobrevivência sem comandos. Conferir crescimento e colheita, receitas, inventário cheio e o resultado após reabrir o mundo.

### Subtarefas das próximas entregas

- [x] **2.1 — Torrador.** Lotes com combustível, faixas de torra e retirada. Os GameTests cobrem a recarga em cada faixa. [Operação e validação](gameplay/processing.md#como-operar-o-torrador)
- [ ] **2.2 — Máquina de expresso.** Fabricar a máquina básica e o regulador, montar o porta-filtro e servir expresso. Testar a parada nos limites da faixa, o encerramento automático, a troca de recipiente, a quebra e a operação simultânea.
- [x] **2.3 — Recipientes.** Xícara, copo, caneca e copão usam o [serviço por goles](gameplay/brewing.md#serviço-por-goles), com recarga, persistência e retorno vazio no último gole.
- [ ] **3.1 — Cafeteria do Overworld.** Gerar a estrutura, oferecer o descafeinado e incluir pistas sobre o local e o horário da travessia.
- [ ] **3.2 — Ritual.** Validar bebida, local e horário no último gole. Testar os limites da janela, a interrupção do consumo e o consumo simultâneo.
- [ ] **4.1 — Dimensão de teste.** Em paralelo ao trabalho nas estações, prototipar o carregamento de uma dimensão e a transição entre mundos com `DimensionTransition`. Conferir cliente local e servidor dedicado.
- [ ] **4.2 — Vínculo e retorno.** Integrar a transição à cafeteria correspondente e ao desbloqueio individual da saída. Testar duas origens, morte, reconexão, dimensão indisponível e volta após a destruição da origem.
- [ ] **5.1 — Bosque e desafio.** Criar bioma, vegetação, trilha e estações na cafeteria em ruínas. Validar múltiplas seeds, tentativas de preparo e visitas posteriores.
- [ ] **5.2 — Recompensa e playtest.** Adicionar cafeeiro silvestre e material decorativo, validar cultivo de volta no Overworld e jogar a progressão completa em servidor dedicado.
- [ ] **6.1 — Prensa francesa.** Implementar infusão, êmbolo animado e serviço manual.
- [ ] **6.2 — Cafeteira italiana.** Implementar carregamento de água e pó, aquecimento, borbulhamento e serviço.
- [ ] **6.3 — Moedor elétrico.** Escolher a fonte inicial de energia e implementar operação, pausa e retomada com a mesma regra de moagem do manual.
- [ ] **6.4 — Marcenaria e impressão.** Completar a família de madeira. Implementar a aplicação e a renderização das estampas, e verificar sua persistência ao encher, beber e salvar.
- [ ] **7.1 — Baristinha.** Criar modelo, comportamento, contratação, alimentação e identificação do jogador responsável.
- [ ] **7.2 — Vínculo e aceleração.** Prototipar aceleração segura da fornalha. Verificar falta de combustível, saída cheia, quebra da estação, recarga do mundo e dois ajudantes no mesmo alvo.
- [ ] **8.1 — Farmer's Delight.** Prototipar o beneficiamento na tábua de corte e validar a receita condicional.
- [ ] **8.2 — Cooking for Blockheads.** Verificar descoberta ou fabricação de receitas compatíveis e documentar os fluxos suportados. Testar o mod nos quatro cenários de instalação.
- [ ] **9.1 — Variedades.** Usar os grãos silvestres em uma receita exclusiva e avaliar como apresentar seus requisitos. Verificar se o cultivo e o transporte entre dimensões sustentam a receita.
- [ ] **9.2 — Regiões e estruturas.** Prototipar as encostas de plantação com uma fazenda abandonada. Testar se a paisagem orienta o jogador até a estrutura e se a recompensa vale o desvio.
- [ ] **9.3 — Fauna.** Prototipar um dispersor de sementes com modelo, som e comportamento próprios. Medir o efeito da dispersão na densidade dos cafeeiros antes de ampliar a fauna.

## Decisões para os primeiros playtests

| Pergunta | Ponto de partida | O que observar |
| --- | --- | --- |
| Quanto esforço deve custar o primeiro café? | Fabricar chaleira e moedor manual com quatro lingotes ao encontrar café no Overworld. | Se o jogador conclui o coado na primeira sessão e se precisa interromper o preparo para minerar mais ferro. |
| Os quatro métodos têm identidade? | Uma ação e um movimento reconhecíveis em cada bloco. | Se o jogador entende em que fase o preparo está e o que precisa fazer para continuar. |
| Quanto vale dar café ao Baristinha? | Aceleração de uma fornalha por período limitado. | Se o rendimento justifica parte da produção de café em uma partida comum. |
| Quanto controle deve haver no expresso? | Instalar o regulador e encerrar o fluxo na faixa de pressão usando torra média e moagem fina. | Se o jogador entende o motivo do resultado comum e consegue repetir o premium duas vezes seguidas em servidor. |
| O jogador entende a pista do ritual? | Recibo ou bilhete na cafeteria aponta para o descafeinado, o balcão e a meia-noite. | Se o jogador descobre as condições durante a exploração e quanto tempo espera pela janela. |
| A punição e a chegada funcionam? | Transição curta e chegada atrás do mesmo balcão, com vista para o bosque. | Se o jogador entende que sobreviveu, reconhece a cafeteria e percebe que está em outra dimensão. |
| O que vale a primeira viagem? | Mudas do Bosque das Cerejas e um material decorativo exclusivo. | Se o jogador sai da clareira para explorar e usa o que trouxe de volta. |
