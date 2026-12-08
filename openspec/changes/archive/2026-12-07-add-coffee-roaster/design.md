## Context

As receitas existentes entregam roasted_coffee_bean sem metadados. O torrador introduz a primeira escolha de perfil.

## Goals / Non-Goals

A torra define o grão. A granulometria será atribuída pelo moedor.

## Decisions

Guardar quantidade, combustível reservado, calor restante e ticks ativos na BlockEntity. Fixar o lote ao iniciar o aquecimento. O indicador deriva dos mesmos limiares que determinam a retirada. Usar intervalos contíguos e semiabertos, com o último estado terminal. O relógio global contaria tempo fora do chunk.

Persistir o perfil em Data Component do grão torrado. A ausência representa torra convencional, distinguindo os grãos existentes dos retirados na faixa média. Representar o queimado com item distinto para que os moedores atuais já o rejeitem.

## Risks / Trade-offs

Uma janela curta dificulta a retirada em servidor. Centralizar os limiares em ticks e calibrar com cliente conectado. Na quebra, liquidar o lote pelo perfil atual e devolver o combustível ainda em estoque.
