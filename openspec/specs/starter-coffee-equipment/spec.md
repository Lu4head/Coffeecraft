# starter-coffee-equipment Specification

## Purpose

Permitir que quem encontrou café no Overworld fabrique a chaleira e o moedor manual com o ferro de uma pequena coleta inicial.

## Requirements

### Requirement: Custo da chaleira em sobrevivência

A receita de bancada `coffeecraft:kettle` SHALL produzir uma chaleira vazia com exatamente três lingotes de ferro e ingredientes disponíveis no Overworld. O moedor manual SHALL continuar fabricável com um lingote, uma tábua e um graveto.

#### Scenario: Quatro lingotes para os dois equipamentos

- **WHEN** o jogador dispõe de quatro lingotes, uma tábua e um graveto e fabrica a chaleira e o moedor pelas respectivas receitas
- **THEN** recebe uma chaleira vazia e um moedor manual e gasta os quatro lingotes.

#### Scenario: Descoberta do preparo inicial

- **WHEN** o jogador obtém seu primeiro fruto de café ou grão fresco em sobrevivência
- **THEN** encontra no livro as receitas da chaleira e do moedor manual para iniciar o coado.

#### Scenario: Distinção entre chaleira e balde

- **WHEN** o jogador coloca três lingotes na disposição da receita vanilla do balde
- **THEN** a bancada oferece o balde, e a disposição indicada no livro para a chaleira oferece a chaleira.
