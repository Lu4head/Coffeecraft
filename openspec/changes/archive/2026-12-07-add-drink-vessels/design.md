## Context

ModCoffee registra empty_cup empilhável e coffee_cup unitária. CoffeeCupItem devolve a xícara no fim do uso. O coador hoje monta apenas uma xícara.

## Goals / Non-Goals

Oferecer enchimento e consumo compartilhados. O catálogo e a aplicação de estampas pertencem à impressora futura.

## Decisions

A capacidade deriva do tipo do recipiente. Guardar bebida, qualidade e saldo na pilha preenchida com componentes persistentes e sincronizados. Preservar a estampa nas conversões. Reservar uma unidade da pilha vazia por enchimento. Pilhas com bebida são unitárias.

Manter os IDs atuais. Interpretar coffee_cup sem componente como coado de um gole. O coador continua servindo sua xícara. Exercitar o serviço de copo, caneca e copão pelo mesmo contrato que será usado na máquina.

## Risks / Trade-offs

O consumo padrão de alimento já reduz a pilha. Centralizar a transição de saldo no término do uso para evitar duas reduções. Preservar a semântica criativa atual e testar inventário cheio no último gole.
