# Coffeecraft — design e roteiro de desenvolvimento

O Coffeecraft é um mod para Minecraft Java 1.21.1 com NeoForge. No Overworld, o jogador aprende a produzir café da colheita à xícara. Ao tomar um café expresso premium sentado na poltrona do escritório, no fim do dia, ele abre um portal para Coffeeland. A dimensão recompensa a exploração com ingredientes e materiais que o jogador pode trazer de volta à sua cafeteria.

O Tropicraft é a referência para a ideia de chegar a outro mundo por meio de um ritual cotidiano. O Coffeecraft desenvolve essa ideia com mecânicas de café, paisagens, criaturas e recursos próprios.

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
                                                                 |
                                       expresso premium -> escritorio
                                                                 |
                                                     Coffeeland -> recursos
```

As primeiras xícaras ensinam o processo e já servem como recompensa. O primeiro expresso premium funciona como prova de que o jogador aprendeu a controlar torra e moagem. Um avanço do jogo (“Fim de expediente”) dá a pista sobre mesa, poltrona e pôr do sol. Equilibrar o preparo deve exigir que o jogador entenda o equipamento, enquanto o ritual deve exigir que ele construa um lugar onde queira voltar.

## Do cafeeiro à xícara

| Etapa | O que o jogador faz | Implementação proposta |
| --- | --- | --- |
| Encontrar café | Colhe frutos das folhas de uma árvore de café silvestre. Também pode encontrar grãos frescos em baús de estruturas. | Gerar árvores nos biomas definidos e inserir grãos em tabelas de loot selecionadas. |
| Plantar e colher | Planta uma muda de café em solo próprio para árvores. Colhe as frutas maduras diretamente das folhas e pode voltar depois para outra colheita. | Proposta de colheita por clique, com fruto visível e regeneração por ticks aleatórios. Uma receita de grão fresco para muda preserva a rota de plantio a partir dos baús. |
| Beneficiar | Obtém grãos frescos da fruta e seca esses grãos para preparar a torra. | Usar receitas simples no protótipo. Testar a quantidade por colheita com o tempo de regeneração das folhas e o tamanho da copa. |
| Torrar | Coloca grãos verdes e combustível no torrador. Retira os grãos na faixa clara, média ou escura. Passar da faixa escura gera grãos queimados. | `BlockEntity` com entrada, combustível, progresso e perfil atual. Mostrar o perfil por nome e cor. Ação explícita de retirada encerra o lote e entrega o resultado. Cronometrar somente durante processamento ativo em chunk carregado. |
| Moer | Ajusta a moagem e gira a manivela do moedor manual. Com o moedor elétrico, insere os grãos, seleciona a moagem e aciona o motor. | Regras de moagem compartilhadas, preservando a torra. Travar o ajuste por lote. Proposta de usar energia no elétrico com pausa e retomada diante de interrupções. A fonte inicial de energia ainda precisa ser definida. |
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
| Máquina de expresso | Colocar pó fino no porta-filtro, encaixar a peça, abastecer o reservatório de água e acionar a extração. | Porta-filtro travando, vapor, som de pressão e jato curto. |
| Prensa francesa | Adicionar pó grosso e água quente. Depois da infusão, pressionar o êmbolo e servir. | Mudança de cor durante a infusão e êmbolo descendo sob comando do jogador. |
| Cafeteira italiana | Colocar água fria na base e pó médio-fino no cesto. Fechar, colocar sobre uma fonte de calor e servir quando terminar. | Vapor, borbulhamento e som final de preparo. |

- **Expresso premium.** A regra proposta continua sendo extrair pó fino de torra média na máquina. A primeira entrega do ritual usa uma dose em xícara. A máquina atende aos dois resultados, comum e premium, e indica os requisitos de cada um.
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

## O ritual de fim de expediente

### O que conta como escritório

A proposta inicial define o escritório como uma poltrona do mod com uma escrivaninha do mod próxima. Começar com até quatro blocos em distância horizontal e diferença de altura de até um bloco. O jogador deve estar montado no assento associado à poltrona, no Overworld, quando terminar de beber o expresso premium. Usar uma janela de horário do mundo de `12000` inclusivo a `14000` exclusivo no ciclo de `24000` ticks. A pista no avanço ensina a combinação e a mensagem de interação aponta a condição que falta.

Medir um dia de trabalho por mineração, fabricação ou colheita acrescentaria rastreamento por jogador e faria o ritual depender do estilo de jogo. A janela do pôr do sol traduz o fim do expediente em uma regra visível. Uma alternativa para testar depois é dar ao conjunto poltrona e escrivaninha um requisito de ambiente interno, caso o mobiliário sozinho seja pouco expressivo.

### Abertura e travessia

1. Ao terminar o último gole de uma xícara de expresso premium, o servidor confere o horário, o assento, a escrivaninha e a disponibilidade de Coffeeland. Se faltar uma condição, o jogador ainda recupera a xícara vazia. A mensagem indica o motivo.
2. O servidor busca um espaço com piso e duas posições livres para um portal de dois blocos perto da escrivaninha. Começar pela frente da escrivaninha e verificar as demais posições adjacentes em ordem fixa. Se todas estiverem ocupadas, pedir espaço livre. O portal ocupa ar e preserva a construção do jogador.
3. A abertura tem som próprio, partículas de vapor e textura animada. O portal fica aberto por uma janela inicial de 60 segundos de jogo e permite a passagem de outros jogadores no servidor. Um novo ritual no mesmo escritório reaproveita o portal ativo sem criar cópias ou estender a duração.
4. Ao atravessar, cada jogador desembarca em uma clareira de chegada segura e recebe um registro próprio de retorno. O registro guarda a dimensão, a posição da poltrona e a orientação de saída. O portal de retorno na clareira permanece disponível mesmo após o fechamento do portal de entrada.
5. A volta procura um espaço seguro perto da poltrona registrada. Se o escritório foi destruído, ficou inacessível ou o registro está ausente, o destino é uma posição segura no Overworld próxima ao ponto de reaparecimento global. Remover o registro após uma volta bem-sucedida. Adotar um intervalo curto entre travessias e desembarcar fora do volume do portal.

### Regras de servidor e persistência

- Implementar o assento como entidade sem renderização associada à posição da poltrona. O servidor controla ocupação, desmontagem e remoção de assentos órfãos. O jogador pode se levantar com a interação vanilla de desmontar.
- Avaliar o ritual ao finalizar o último gole, inclusive quando o jogador começou a beber sentado e se levantou antes de terminar. O consumo da xícara produz no máximo uma tentativa de abertura.
- Persistir a identificação e validade do portal com o bloco responsável e validar a expiração ao carregar o chunk e antes de aceitar travessia. Usar um registro persistente por jogador, indexado por UUID em `SavedData` no Overworld, para sobreviver a reconexões. Testar também morte e reaparecimento dentro de Coffeeland. [NeoForge 1.21.1 — Saved Data](https://docs.neoforged.net/docs/1.21.1/datastorage/saveddata/)
- Usar uma política explícita de permissão para criar blocos de portal em servidores com proteção de terrenos. Validar o destino e iniciar a transição no servidor com `ServerPlayer.changeDimension(DimensionTransition)` na 1.21.1. [Mapeamentos de Minecraft 1.21.1 — ServerPlayer](https://mappings.dev/1.21.1/net/minecraft/server/level/ServerPlayer.html)

## Coffeeland

A primeira região é o **Bosque das Cerejas**, com copas verdes e vermelhas, chão de folhas e trilhas que saem de um pequeno **Posto de Torra**. O posto funciona como área segura de chegada, abriga o portal de retorno e ensina ao jogador o que procurar na dimensão. Uma variedade local da árvore de café rende frutos e mudas que podem ser cultivadas de volta no Overworld. Seus grãos acrescentam uma bebida própria em uma atualização posterior. Um molde de estampa do bosque é uma opção de recompensa para levar para casa.

| Camada | Primeira visita jogável | Expansão |
| --- | --- | --- |
| Terreno | Uma dimensão, um bioma, um conjunto pequeno de plantas e um ponto protegido de chegada. | Encostas de plantação e um rio cor de café, com terreno próprio para cada região. |
| Exploração | Trilhas, cafeeiro silvestre e um Posto de Torra com uma pista sobre o bosque. | Fazendas abandonadas, torrefações antigas e estruturas com variedades regionais. |
| Criaturas | Avaliar a atmosfera usando ambiente, vegetação e sons. | Uma criatura dispersora de sementes com comportamento próprio e sons originais. |
| Retorno ao Overworld | Levar sementes e material decorativo para casa. | Desbloquear novos perfis, receitas e mobiliário com o que se encontra em Coffeeland. |

Primeiro criar uma dimensão de teste de bioma único com gerador vanilla e fazer uma ida e volta em servidor dedicado. Depois introduzir a vegetação, o posto e a geração temática. A região de chegada precisa funcionar em seeds diferentes e preservar construções em visitas seguintes. O ID proposto é `coffeecraft:coffeeland`. A dimensão, o tipo de dimensão e o bioma são recursos de dados registrados, com JSON em `data/coffeecraft/dimension/`, `data/coffeecraft/dimension_type/` e `data/coffeecraft/worldgen/biome/`. [NeoForge 1.21.1 — Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)

## Estrutura técnica

Os guias de [arquitetura](codebase/architecture.md) e [estrutura](codebase/project-structure.md) descrevem o ciclo de vida do mod, a persistência e a organização de código e recursos. As diretrizes abaixo orientam a evolução das mecânicas.

- **Registros e apresentação.** Usar os `DeferredRegister` existentes como ponto de partida. Organizar por funcionalidade à medida que surgirem cultivo, estações, mobiliário e portal. Manter renderização, modelos e telas no lado cliente. Preparar textos em `pt_br` e `en_us`. [NeoForge 1.21.1 — Registries](https://docs.neoforged.net/docs/1.21.1/concepts/registries/)
- **Receitas e itens.** Usar itens distintos para fruto, grão fresco, grão verde, grão torrado, pó e cada tipo de recipiente. A proposta é guardar bebida, goles restantes e estampa em Data Components persistentes e sincronizados. O tipo de recipiente determina a capacidade. O perfil de torra acompanha o grão torrado e o pó. Manter receitas de bancada, tags, loot e avanços em dados. [NeoForge 1.21.1 — Data Components](https://docs.neoforged.net/docs/1.21.1/items/datacomponents/), [NeoForge 1.21.1 — Recipes](https://docs.neoforged.net/docs/1.21.1/resources/server/recipes/)
- **Estações.** Usar estado de bloco para direção e aparência de atividade. Usar `BlockEntity` para inventário e progresso. O servidor valida interações, insumos, espaço para saída e mudanças de fase, enquanto o cliente anima o estado sincronizado. Começar com interação direta. Compartilhar regras de água, moagem ou serviço à medida que mais estações precisem delas. [NeoForge 1.21.1 — Block Entities](https://docs.neoforged.net/docs/1.21.1/blockentities/)
- **Recursos.** Manter modelos, texturas, sons e traduções em `src/main/resources`. Usar o diretório `src/generated/resources` já configurado para recursos produzidos pelo datagen. Incrementar as artes com cada entrega para que ela possa ser testada durante uma partida.

## Roteiro de implementação

Cada etapa termina com uma experiência demonstrável. No início da implementação, transforme as regras verificáveis de cada critério de aceite em testes automatizados. Na conclusão, execute pelo wrapper os casos aplicáveis e registre as verificações em jogo que completam o aceite. Inclua e verifique os [diagnósticos](development/logging.md) pertinentes a falhas, mudanças de estado e desempenho. Os [critérios de testes](development/testing.md) detalham as evidências esperadas.

A primeira xícara testa a cadeia completa em uma estação. A primeira ida a Coffeeland depende da máquina de expresso e das condições do ritual. Os outros métodos, a personalização, o Baristinha e as integrações podem avançar sem bloquear essa travessia.

| Etapa | Depende de | Entrega | Critério de aceite |
| --- | --- | --- | --- |
| 0. Base do mod | Template | Aba criativa, registros iniciais e conteúdo de exemplo removido. | O projeto compila e entra em um mundo local. O servidor dedicado carrega o mod. |
| 1. Primeiro café coado | 0 | Árvore frutífera, madeira básica, grãos em baús, beneficiamento, torra inicial em forno, moedor manual, chaleira, coador animado e xícara. | Em sobrevivência, o jogador colhe e replanta a árvore, esquenta água, opera o coador e recupera a xícara depois de beber. As folhas voltam a dar fruto. |
| 2. Expresso e serviço | 1 | Torrador com perfis, máquina de expresso animada e quatro recipientes. | A máquina produz expresso comum e premium de forma previsível. Os quatro recipientes devolvem o item vazio após exatamente 1, 2, 3 ou 4 goles. |
| 3. Escritório e portal | 2 | Poltrona, escrivaninha, avanço, condições do ritual e portal temporário. | O portal abre após o consumo sob as condições corretas. Hora errada, bebida comum, assento vazio e área obstruída não abrem o portal. Duas pessoas podem usar o mesmo escritório seguindo a regra de ocupação. |
| 4. Ida e volta | 0 para o protótipo técnico, 3 para integrar | Dimensão mínima e retorno persistente. | É possível ir e voltar em servidor dedicado. Reconexão, expiração do portal de entrada e remoção do escritório têm o comportamento de retorno previsto. |
| 5. Primeira região | 4 | Bosque das Cerejas, Posto de Torra, mudas e material decorativo. | Em seeds diferentes, o jogador chega em segurança, encontra um recurso exclusivo e o leva de volta ao Overworld. |
| 6. Métodos e oficina | 2 | Prensa francesa, cafeteira italiana, moedor elétrico, família de madeira e impressora de canecas. | Cada método tem interação e animação próprias. O moedor elétrico retoma o lote após falta de energia. A caneca conserva a estampa em todo o ciclo. |
| 7. Baristinha | 2 | Contratação, fornecimento de café, vínculo com estação e aceleração. | Uma fornalha vinculada processa mais rápido enquanto o ajudante está ativo e volta ao ritmo normal após o efeito. |
| 8. Integrações opcionais | 1 para começar, 6 para validar o conjunto | Farmer's Delight e Cooking for Blockheads. | Os fluxos escolhidos funcionam com cada mod e com ambos. A cadeia de café também funciona com o Coffeecraft sozinho. |
| 9. Expansão de Coffeeland | 5 | Variedades, receitas, regiões, estruturas e criaturas da dimensão. | Cada adição oferece uma razão concreta para explorar ou mudar a forma de preparar café. |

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

- [ ] **2.1 — Torrador.** Definir persistência, combustível, faixas de torra e retirada. Verificar salvar e recarregar em cada faixa.
- [ ] **2.2 — Máquina de expresso.** Implementar porta-filtro, abastecimento, extração animada e resultado premium. Verificar retirada, quebra, saída ocupada e operação simultânea por dois jogadores.
- [ ] **2.3 — Recipientes.** Implementar copo, caneca e copão sobre a regra já usada pela xícara. Verificar consumo interrompido, enchimento, salvamento e retorno vazio no último gole.
- [ ] **3.1 — Mobiliário.** Criar poltrona e escrivaninha com modelos próprios. Validar ocupação, montagem e desmontagem, morte, desconexão e quebra da poltrona.
- [ ] **3.2 — Ritual.** Implementar pré-requisitos no término do consumo, indicação de falha, abertura em espaço livre e expiração. Validar limites do horário, desligamento do servidor com portal aberto e consumo simultâneo no mesmo escritório.
- [ ] **4.1 — Dimensão de teste.** Em paralelo ao trabalho nas estações, prototipar o carregamento de uma dimensão e a transição entre mundos com `DimensionTransition`. Conferir cliente local e servidor dedicado.
- [ ] **4.2 — Vínculo e retorno.** Integrar o portal do ritual à chegada segura e ao registro de retorno. Testar dois escritórios de origem, morte, desconexão, dimensão indisponível e volta após a destruição da origem.
- [ ] **5.1 — Geração e chegada.** Criar bioma, vegetação e clareira com Posto de Torra. Validar múltiplas seeds e confirmar que novas visitas não sobrescrevem a posição de chegada.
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
| Quanto esforço deve custar o primeiro café? | Encontrar um cafeeiro frutífero em um bioma elegível ou obter grãos em baús e plantar uma muda. | Quanto tempo leva para colher os primeiros frutos, preparar uma xícara e renovar a colheita. |
| Os quatro métodos têm identidade? | Uma ação e um movimento reconhecíveis em cada bloco. | Se o jogador entende em que fase o preparo está e o que precisa fazer para continuar. |
| Quanto vale dar café ao Baristinha? | Aceleração de uma fornalha por período limitado. | Se o rendimento justifica parte da produção de café em uma partida comum. |
| Quanto controle deve haver no expresso? | Perfil de torra e moagem determinam a primeira receita premium. | Se o jogador entende por que o resultado foi comum e sabe o que ajustar na próxima tentativa. |
| O que torna o escritório reconhecível? | Poltrona com escrivaninha por perto e o avanço dando a pista. | Se o jogador monta o espaço sozinho e encontra lugar para o portal. |
| O portal deve convidar amigos? | Entrada temporária compartilhada e retorno individual. | Se a janela permite ao grupo se reunir e se a volta de cada pessoa continua previsível. |
| O que vale a primeira viagem? | Mudas do Bosque das Cerejas e um material decorativo exclusivo. | Se o jogador sai da clareira para explorar e usa o que trouxe de volta. |
