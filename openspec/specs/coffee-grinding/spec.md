# coffee-grinding Specification

## Purpose

Conservar a torra no pó e permitir que o jogador escolha a granulometria nos dois moedores.

## Requirements

### Requirement: Seleção e bloqueio

Ambos os moedores SHALL oferecer moagem fina, média-fina, média e grossa quando vazios e manter a seleção enquanto houver grãos.

#### Scenario: Primeiro uso e dados antigos

- **WHEN** um moedor novo ou salvo antes desta mudança é usado
- **THEN** o ajuste inicial é médio e os grãos e o progresso já salvos continuam disponíveis.

#### Scenario: Ajuste com grãos

- **WHEN** o jogador tenta alterar a moagem com grãos carregados, inclusive após recarga
- **THEN** recebe indicação de bloqueio e o lote mantém o ajuste.

### Requirement: Resultado e entradas

Cada ciclo SHALL gerar um pó por grão com o perfil de origem e a granulometria selecionada.

#### Scenario: Saída por inventário ou pelo mundo

- **WHEN** um ciclo manual ou elétrico termina
- **THEN** o pó entregue ao inventário inferior ou ejetado leva os mesmos atributos.

#### Scenario: Grão queimado

- **WHEN** o jogador ou um funil oferece grão queimado
- **THEN** o grão fica na origem e o progresso não muda.

#### Scenario: Torra convencional

- **WHEN** um grão torrado sem perfil passa pelo moedor
- **THEN** o pó conserva a torra convencional e recebe o ajuste escolhido.

### Requirement: Entrada do coador

O coador SHALL aceitar pó médio, interpretar pó legado sem granulometria como médio e conservar os atributos na devolução.

#### Scenario: Moagem inadequada

- **WHEN** um jogador oferece pó fino ao coador com filtro
- **THEN** o pó fica na mão e o coador continua aguardando pó.

#### Scenario: Cancelamento

- **WHEN** um coador com pó médio de torra escura é desmontado ou esvaziado antes do preparo
- **THEN** devolve uma unidade média de torra escura junto aos demais insumos recuperáveis.
