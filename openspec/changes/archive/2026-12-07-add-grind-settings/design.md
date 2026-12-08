## Context

GrinderBlockEntity guarda beans e progress e cria um pó genérico em grindOne. O coador guarda apenas stage e reconstrói os itens na retirada.

## Goals / Non-Goals

A moagem compartilha a mesma regra nos dois moedores. A alimentação elétrica continua sob o controle de redstone do protótipo.

## Decisions

Acionar o seletor com mão vazia no moedor vazio. Com grãos carregados, preservar manivela, consulta do elétrico e retirada agachada. Exibir o ajuste travado ao operar o lote. Persistir a seleção junto de beans e progress, com média como leitura padrão.

Ler a pilha extraída antes de montar a saída. Copiar a torra e gravar a granulometria no pó em ambas as rotas de entrega. No coador, associar uma BlockEntity ao stage para reter a pilha inserida. Um enum de estágios sozinho não representa os componentes do pó.

## Risks / Trade-offs

Um coador antigo pode abrir em GROUNDS sem pilha salva. Recuperar uma unidade convencional de moagem média nesse estado. Remover o pó reservado ao comprometer a infusão.
