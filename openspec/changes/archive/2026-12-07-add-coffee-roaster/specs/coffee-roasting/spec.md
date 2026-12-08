# Torra controlada

## Purpose

Permitir que o jogador escolha o perfil dos grãos observando a torra e retirando o lote no momento desejado.

## ADDED Requirements

### Requirement: Faixas observáveis

O torrador SHALL indicar por nome e cor a passagem do grão verde pelas faixas clara, média, escura e queimada, nessa ordem.

#### Scenario: Retirada nos limites

- **WHEN** o jogador retira o lote no primeiro ou no último tick de uma faixa
- **THEN** recebe um grão daquela faixa por grão inserido e o torrador encerra o lote.

#### Scenario: Lote queimado

- **WHEN** um lote ultrapassa a faixa escura
- **THEN** fica queimado e disponível para uma única retirada.

### Requirement: Progresso do lote

O lote SHALL progredir somente com calor disponível e enquanto o chunk estiver em processamento.

#### Scenario: Combustível esgotado

- **WHEN** o combustível acaba antes da faixa desejada
- **THEN** o indicador para e o reabastecimento retoma do mesmo ponto.

#### Scenario: Reabertura do mundo

- **WHEN** um lote é salvo e recarregado em qualquer faixa
- **THEN** quantidade, progresso e combustível restante são restaurados sem contabilizar o intervalo desligado.

### Requirement: Recuperação dos insumos

A retirada e a quebra SHALL devolver o conteúdo uma única vez, conforme o estado do lote.

#### Scenario: Quebra antes da primeira faixa

- **WHEN** o torrador é quebrado com grãos ainda verdes
- **THEN** caem os grãos verdes e o combustível ainda armazenado.

#### Scenario: Dois jogadores

- **WHEN** dois jogadores tentam retirar o mesmo lote já torrado
- **THEN** somente o primeiro recebe os grãos no perfil indicado.
