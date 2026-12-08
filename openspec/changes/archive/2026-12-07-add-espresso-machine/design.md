## Context

PourOverBlock demonstra interação direta e feedback por fase. A máquina também precisa guardar porta-filtro, recipiente parcial e qualidade da dose.

## Goals / Non-Goals

A máquina decide a receita. O serviço controla capacidade, qualidade compatível e saldo. O escritório avaliará o consumo em outra mudança.

## Decisions

Adotar uma carga de água por ciclo no primeiro protótipo. Abastecer com chaleira fria e devolver a chaleira vazia. Carregar um pó fino no porta-filtro recuperável e encaixá-lo. Validar a montagem no acionamento, reservar o recipiente e comprometer água e pó no mesmo tick do servidor.

Guardar na BlockEntity os itens, a instalação do regulador, a fase e os ticks ativos. A máquina básica conclui a dose automaticamente. Interagir de mão vazia com a máquina regulada durante o fluxo encerra a extração. O servidor usa o tick dessa interação e os insumos comprometidos para determinar a qualidade. Abrir a faixa de acerto após a subida da pressão, por 60 ticks no protótipo, e deixar uma fase tardia antes do encerramento automático. A recarga retoma do tick salvo. Sincronizar o ponteiro e sinalizar a entrada na faixa com som.

Antes do início permitir desencaixe e recuperação de pó e água. Na montagem, exigir espaço e ao menos uma qualidade possível compatível com o recipiente. Travar os encaixes durante a extração. Se o resultado couber, servir e marcar como pronto na mesma transição. Se a qualidade final divergir da bebida no recipiente, guardar uma única dose pronta na máquina e permitir trocar o recipiente. Persistir a dose pendente e bloquear nova extração até servi-la.

O regulador é um item fabricado com cobre, redstone e um comparador e instalado apenas com a máquina ociosa. O componente material define o acesso na progressão típica e permite compartilhar máquinas em multiplayer. Ao quebrar a máquina, devolver o regulador instalado uma vez. Para uma dose solta aguardando troca, a quebra descarta o líquido e devolve os itens com seus saldos.

## Risks / Trade-offs

Uma recarga ou quebra pode coincidir com a entrega. Usar a fase persistida para decidir os drops e marcar a conclusão junto com o novo conteúdo do recipiente. O porta-filtro é reutilizável em todos os ciclos.
