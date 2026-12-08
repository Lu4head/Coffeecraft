## Context

O servidor já armazena lote, combustível, tempo ativo e calor. Os dois moedores copiam o perfil para o pó.

## Decisions

Usar slots vanilla com uma pilha real convertida em cada transição de faixa. Sincronizar progresso e calor pelo menu. Reconstituir o item de lotes antigos a partir dos ticks salvos. Conservar o pó reservado até entregar a xícara.

## Risks / Trade-offs

A pilha pode ser dividida, transferida por shift ou retirada enquanto outro jogador observa. Todas as operações usam o mesmo inventário do bloco no servidor.
