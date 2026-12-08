# Cafeteria do Overworld

## Purpose

Dar ao jogador uma cafeteria para provar bebidas e negociar a produção de café, com um ritual descoberto ao investigar o salão.

## ADDED Requirements

### Requirement: Cafeteria gerada no Overworld

O mundo SHALL gerar cafeterias pequenas em clareiras isoladas do Overworld. Cada cafeteria SHALL ter um único salão acolhedor, com janelas iluminadas, mesas, balcão e cardápio.

#### Scenario: Descoberta na clareira

- **WHEN** o jogador se aproxima de uma cafeteria gerada ao anoitecer
- **THEN** consegue reconhecer a fachada iluminada e encontrar a entrada
- **AND** vê o balcão e o cardápio ao entrar no salão.

### Requirement: Barista exclusivo do balcão

Cada cafeteria SHALL ter um Barista exclusivo da estrutura, invulnerável e disponível atrás do balcão de dia e de noite. O Barista SHALL manter a rotina de atendimento durante e depois do ritual.

#### Scenario: Visitas em horários diferentes

- **WHEN** o jogador visita a mesma cafeteria de dia, à meia-noite e após reabrir o mundo
- **THEN** encontra exatamente um Barista atendendo atrás do balcão com a progressão da visita anterior.

#### Scenario: Barista atacado

- **WHEN** um jogador ou mob tenta ferir o Barista
- **THEN** ele permanece vivo e disponível no balcão.

#### Scenario: Ritual diante do Barista

- **WHEN** um jogador ativa o ritual junto ao balcão
- **THEN** o Barista continua atendendo sem resposta especial, inclusive para outros jogadores.

### Requirement: Venda de bebidas por nível

O Barista SHALL vender bebidas em esmeraldas pela interface de trocas. O nível Novato SHALL oferecer Coado da Casa e Descafeinado da Casa. Aprendiz SHALL acrescentar expresso comum, Oficial SHALL acrescentar coado para viagem em caneca e Mestre SHALL acrescentar expresso premium. As ofertas de níveis anteriores SHALL continuar disponíveis.

#### Scenario: Compra na primeira visita

- **WHEN** um jogador negocia com um Barista Novato
- **THEN** pode comprar o coado ou o Descafeinado da Casa sem antes subir de nível.

#### Scenario: Expresso premium

- **WHEN** um Barista chega ao nível Mestre
- **THEN** passa a vender uma xícara de expresso premium com preço de tabela superior ao do expresso comum.

#### Scenario: Coado para viagem

- **WHEN** o jogador compra coado para viagem a partir do nível Oficial e o bebe até o fim
- **THEN** consome mais de um gole e recebe uma caneca vazia reutilizável.

### Requirement: Encomendas fixas de café

O Barista SHALL pagar em esmeraldas por encomendas fixas por nível, iguais entre cafeterias. Cada compra SHALL exigir o insumo e, quando indicadas, a torra e a moagem exatas. O acesso a níveis superiores SHALL preservar as encomendas já liberadas.

#### Scenario: Grãos no Novato

- **WHEN** o jogador negocia com um Barista Novato
- **THEN** pode vender grãos verdes pela oferta desse nível.

#### Scenario: Encomendas dos níveis seguintes

- **WHEN** o Barista alcança Aprendiz, Oficial ou Especialista
- **THEN** acrescenta, respectivamente, a compra de grãos de torra média, pó de torra média e moagem média ou pó de torra média e moagem fina.

#### Scenario: Lote diferente do pedido

- **WHEN** o jogador oferece café com insumo, torra ou moagem diferentes dos exigidos pela oferta selecionada
- **THEN** a troca é recusada e os itens permanecem com o jogador.

### Requirement: Preço de tabela, descontos e estoque

O cardápio SHALL informar os preços de tabela superfaturados. A interface SHALL mostrar o preço aplicável ao jogador, com descontos de reputação conforme as regras de villagers. O Barista SHALL repor as ofertas no próprio balcão.

#### Scenario: Reputações diferentes

- **WHEN** dois jogadores com reputações diferentes consultam a mesma oferta em condições que concedem desconto a apenas um deles
- **THEN** cada um vê o próprio preço e o desconto de um não é aplicado ao outro.

#### Scenario: Dose esgotada

- **WHEN** as vendas esgotam a oferta do Descafeinado da Casa
- **THEN** a compra fica indisponível até a reposição
- **AND** a reposição volta a liberar a venda no mesmo balcão.

### Requirement: Recibo atrás do balcão

Um recibo legível SHALL ficar no chão atrás do balcão, junto aos pés do Barista. Ele SHALL indicar o Descafeinado da Casa, o balcão e a meia-noite como circunstâncias do desaparecimento narrado. A cafeteria SHALL usar o recibo como única pista sobre o horário do ritual.

#### Scenario: Investigar o salão

- **WHEN** o jogador contorna o balcão e lê o recibo
- **THEN** consegue identificar a bebida, o lugar e o horário em que a pessoa mencionada terminou a xícara.

### Requirement: Ritual local do último gole

O servidor SHALL iniciar o ritual apenas quando um jogador termina o último gole do Descafeinado da Casa na área do balcão de uma cafeteria gerada e dentro da janela em torno da meia-noite. O consumo SHALL devolver o recipiente vazio conforme as regras de serviço por goles.

#### Scenario: Último gole válido

- **WHEN** o último gole termina no balcão dentro da janela
- **THEN** o jogador sofre lentidão temporária, escurecimento da visão e som de batimentos
- **AND** os efeitos terminam no salão, sem deslocamento forçado, perda de vida ou perda de inventário causada pelo ritual.

#### Scenario: Bebida, local ou horário diferentes

- **WHEN** o jogador termina um expresso premium, bebe o descafeinado fora da área válida, ou termina a dose fora da janela
- **THEN** o consumo segue normalmente e o ritual permanece inativo.

#### Scenario: Uso interrompido ou gole anterior ao último

- **WHEN** o jogador interrompe o uso ou ainda há um gole após concluí-lo
- **THEN** o ritual permanece inativo e o saldo segue as regras de consumo por goles.

#### Scenario: Dois jogadores no balcão

- **WHEN** dois jogadores concluem consumos no mesmo instante e apenas um atende aos critérios
- **THEN** somente esse jogador recebe a sequência
- **AND** o mesmo balcão pode acionar o ritual para ambos se os dois atenderem aos critérios.
