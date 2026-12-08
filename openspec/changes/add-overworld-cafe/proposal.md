# Cafeteria do Overworld

## Why

A cafeteria dá ao jogador um lugar para provar as bebidas do mod e vender parte da colheita. O contraste entre o salão acolhedor, o cardápio superfaturado e o recibo caído atrás do balcão cria uma descoberta para quem decide investigar.

## What Changes

- Gerar uma cafeteria pequena em clareiras do Overworld, com salão único, balcão, cardápio e um recibo no chão.
- Introduzir o Barista, um villager exclusivo da estrutura, invulnerável e sempre presente atrás do balcão.
- Vender bebidas em esmeraldas e comprar grãos e pós com exigências fixas por nível. Usar reputação e reposição de estoque nas trocas e reservar o expresso premium para o nível Mestre.
- Acionar o ritual local no último gole do Descafeinado da Casa junto ao balcão na janela da meia-noite. A sequência termina com o jogador no salão.
- Reservar Coffeeland, a cafeteria correspondente e a travessia para uma mudança futura.

## Capabilities

### New Capabilities

- `overworld-cafe` — geração da cafeteria, comércio do Barista, descoberta do recibo e ritual local.

### Modified Capabilities

## Impact

A estrutura usa recursos de geração do Overworld. O comércio depende das representações de torra, moagem, recipientes e qualidade do expresso. O ritual integra o consumo por goles e tem apresentação no cliente com início decidido pelo servidor. O fluxo completo exige o contrato de extração comum e premium de `add-espresso-machine`.

O [roteiro atual](../../../docs/design-coffeecraft.md#o-descafeinado-da-casa) atribui o ritual ao Descafeinado da Casa. A [proposta do expresso](../add-espresso-machine/proposal.md) ainda atribui esse papel ao premium. Esta change segue o roteiro para a bebida ritual e inclui o premium no comércio do Barista.
