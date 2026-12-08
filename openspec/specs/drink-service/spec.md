# drink-service Specification

## Purpose

Controlar o volume servido e consumido nos quatro recipientes e permitir ao jogador consultar o saldo.

## Requirements

### Requirement: Enchimento por dose

O serviço SHALL somar um gole por dose disponível até a capacidade da xícara (1), copo (2), caneca (3) ou copão (4). O item SHALL exibir o saldo e a capacidade.

#### Scenario: Primeira dose no copão

- **WHEN** uma estação serve uma dose em copão vazio
- **THEN** o copão indica 1/4 e a estação gasta uma dose.

#### Scenario: Recarga compatível

- **WHEN** uma caneca com dois goles recebe outra dose da mesma bebida e qualidade
- **THEN** passa a indicar 3/3.

#### Scenario: Recusa sem perda

- **WHEN** o recipiente está cheio ou contém outra bebida ou qualidade
- **THEN** o serviço preserva o recipiente e a dose disponível.

### Requirement: Consumo concluído

Em sobrevivência, concluir o uso SHALL retirar exatamente um gole mesmo com fome cheia e devolver o recipiente vazio de mesmo tipo e estampa no último gole.

#### Scenario: Quatro capacidades

- **WHEN** o jogador bebe até o fim de cada recipiente inicialmente cheio
- **THEN** obtém respectivamente um recipiente vazio após 1, 2, 3 e 4 usos completos.

#### Scenario: Interrupção

- **WHEN** o jogador solta o controle antes de terminar de beber
- **THEN** o saldo e a estampa permanecem iguais.

### Requirement: Continuidade entre sessões

O recipiente SHALL conservar tipo de bebida, qualidade, goles e estampa na gravação e leitura.

#### Scenario: Retomar caneca

- **WHEN** o mundo é reaberto com uma caneca estampada contendo dois goles de expresso comum
- **THEN** o jogador encontra a mesma caneca e pode consumir os dois goles.

#### Scenario: Xícara do protótipo

- **WHEN** uma coffee_cup sem dados de bebida é carregada
- **THEN** contém um gole de coado e o consumo devolve empty_cup.
