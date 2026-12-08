# espresso-extraction Specification

## Purpose

Permitir o preparo reproduzível de uma dose de expresso comum ou premium a partir de água e café moído.

## Requirements

### Requirement: Montagem e qualidade

A máquina básica SHALL ser fabricável com ferro e cobre no Overworld e extrair expresso comum com água, porta-filtro com um pó fino e recipiente compatível com espaço.

#### Scenario: Primeiro expresso antes da melhoria

- **WHEN** o jogador aciona a máquina básica abastecida com pó fino de grão da fornalha ou de torra média e xícara vazia
- **THEN** recebe uma dose de expresso comum ao término do ciclo.

#### Scenario: Receita comum

- **WHEN** o jogador usa pó fino de torra clara, escura ou convencional, inclusive em máquina regulada com parada na faixa marcada
- **THEN** a dose servida é expresso comum.

#### Scenario: Montagem incompleta ou incompatível

- **WHEN** falta água, pó fino, porta-filtro encaixado ou recipiente compatível com espaço
- **THEN** a máquina indica a condição pendente e permite recuperar os itens sem gastar água ou pó.

### Requirement: Regulador de pressão reutilizável

A máquina SHALL aceitar uma melhoria permanente fabricada com cobre, redstone e um comparador. A melhoria instalada SHALL continuar disponível entre doses e após reabrir o mundo.

#### Scenario: Instalação única

- **WHEN** um jogador instala o regulador na máquina ociosa e tenta instalar um segundo
- **THEN** somente o primeiro item é consumido e a máquina passa a oferecer controle de pressão.

#### Scenario: Retomar a cafeteria

- **WHEN** o jogador recarrega o mundo e prepara outra dose na máquina regulada
- **THEN** pode operar o regulador já instalado usando somente os insumos da nova extração.

### Requirement: Ponto da extração premium

O premium SHALL exigir regulador instalado, torra média explícita, moagem fina e encerramento manual na faixa marcada. O mostrador SHALL indicar a posição do ponteiro e um som SHALL anunciar a entrada na faixa. No primeiro playtest a faixa dura 60 ticks ativos.

#### Scenario: Limites da faixa

- **WHEN** em ciclos distintos com a montagem premium o jogador encerra o fluxo no primeiro ou no último tick da faixa
- **THEN** cada ciclo produz exatamente uma dose premium.

#### Scenario: Parada antecipada

- **WHEN** o jogador encerra a tentativa um tick antes de entrar na faixa
- **THEN** recebe uma dose comum e a máquina indica que a pressão ainda estava subindo.

#### Scenario: Parada tardia ou automática

- **WHEN** o jogador encerra a tentativa um tick após a faixa ou deixa o ciclo chegar ao fim
- **THEN** recebe uma dose comum e a máquina indica que a extração passou do ponto.

#### Scenario: Qualidade incompatível após a tentativa

- **WHEN** a tentativa termina comum com uma caneca parcialmente cheia de premium encaixada, ou premium com uma caneca parcialmente cheia de comum
- **THEN** o saldo da caneca é preservado e a dose aguarda um recipiente compatível. Servi-la libera a máquina para o próximo ciclo.

### Requirement: Extração única

O servidor SHALL comprometer uma carga de água e um pó por ciclo, bloquear retirada durante a extração e permitir recolher o recipiente pronto uma única vez.

#### Scenario: Dois operadores

- **WHEN** dois jogadores acionam a mesma máquina montada antes de recolher o resultado
- **THEN** ocorre um ciclo e o recipiente ganha apenas um gole.

#### Scenario: Recarga durante a extração

- **WHEN** o mundo é salvo e reaberto com a extração em curso
- **THEN** o ciclo retoma com o recipiente reservado e termina sem cobrar outra carga.

#### Scenario: Quebra durante a extração

- **WHEN** a máquina é quebrada após iniciar e antes de concluir
- **THEN** devolve o porta-filtro vazio e o recipiente com o saldo anterior, sem a dose em preparo nem os ingredientes comprometidos.

#### Scenario: Quebra após conclusão

- **WHEN** a máquina é quebrada enquanto o recipiente pronto aguarda retirada
- **THEN** o recipiente cai com a dose concluída uma única vez e o porta-filtro pode ser recuperado.

#### Scenario: Quebra enquanto a dose aguarda troca de recipiente

- **WHEN** o jogador quebra a máquina com uma dose pronta que ainda aguarda recipiente compatível
- **THEN** o líquido pendente se perde e os itens recuperáveis, inclusive o regulador instalado, caem uma vez com seus conteúdos anteriores.
