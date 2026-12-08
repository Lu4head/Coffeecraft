# Design da cafeteria

## Context

O consumo em `CoffeeCupItem.finishUsingItem` distingue os goles intermediários do último gole no servidor e devolve o recipiente vazio. `DrinkPortion` já armazena bebida, qualidade e saldo. Torra e moagem têm representações próprias, e a máquina de expresso define as porções comum e premium. A [proposta](proposal.md) delimita a entrega e a [spec](specs/overworld-cafe/spec.md) descreve o comportamento observável.

## Goals / Non-Goals

- Reaproveitar os contratos de bebida, recipiente e trocas de villager. Validar no servidor o acesso às ofertas, o pagamento e o início do ritual.
- Concentrar a apresentação do ritual no jogador que bebeu. Reservar dimensões, origem de viagem, teleporte e persistência de travessia para Coffeeland.

## Decisions

### Estrutura, balcão e recibo

Usar uma estrutura registrada no Overworld, com template NBT único, espaçamento por conjunto de estruturas e biomas elegíveis por tag. A cafeteria ocupa um salão compacto. A porta abre para o salão com mesas junto às janelas, balcão ao fundo e passagem pela lateral. Escolher terreno com apoio para a fundação e acesso desobstruído à porta. Uma clareira deve tornar a fachada visível, inclusive em biomas com árvores.

Guardar no template as posições relativas do balcão, do Barista e do recibo. Aplicar a mesma rotação a todas as referências. Um marcador da estrutura identifica o balcão gerado, associa o comerciante à cafeteria e delimita a pequena área válida para beber. Vincular a verificação a esse balcão e à estrutura registrada, para que mover ou copiar peças decorativas para outra construção não crie outro local ritual. A área deve incluir o espaço de atendimento voltado ao salão. O recibo fica baixo no chão atrás do balcão e abre o texto localizado ao interagir. Usar `pt_br` e `en_us` para o cardápio, o recibo, o Barista e as bebidas.

### Comércio e reposição

Introduzir uma variante dedicada de villager criada pelo template. Reutilizar interface, XP, níveis, reputação, estoque e lógica de troca onde preservarem o comportamento da spec. Fixar a área de trabalho atrás do balcão e manter ativa a lógica que repõe as ofertas. Uma entidade com toda a IA desativada precisaria de uma rotina própria de reposição. O Barista mantém seu vínculo, nível, reputação e ofertas no save. A inicialização por estrutura deve ser idempotente entre geração, carregamento de chunks e reabertura do mundo.

Compor as ofertas por nível a partir de uma tabela fixa. Nenhuma estação de trabalho em vilas cria um Barista. Usar os componentes do café nas ofertas de compra e validar a combinação exigida no servidor, inclusive contra lotes legados sem o perfil solicitado. Reutilizar as representações de porção da máquina para que o expresso comprado e o preparado tenham a mesma identidade. Registrar o Descafeinado da Casa como bebida distinta, com um gole servido em xícara. O cardápio mostra a tabela da casa. A interface de trocas calcula o valor efetivo por jogador.

Os preços e as quantidades para o primeiro playtest são valores de partida:

| Nível | Compra do Barista | Venda acrescentada | Preço de tabela |
| --- | --- | --- | ---: |
| Novato | Grãos verdes | Coado da Casa em xícara e Descafeinado da Casa em xícara | 8 e 40 esmeraldas |
| Aprendiz | Grãos de torra média | Expresso comum em xícara | 16 esmeraldas |
| Oficial | Pó de torra média e moagem média | Coado para viagem em caneca, com três goles | 24 esmeraldas |
| Especialista | Pó de torra média e moagem fina | Mantém as bebidas liberadas | |
| Mestre | Mantém as encomendas liberadas | Expresso premium em xícara | 56 esmeraldas |

### Janela e sequência do ritual

Integrar a cafeteria ao ramo servidor que efetivamente consome o último gole, incluindo o caminho que devolve a xícara ao inventário se o stack original ainda tiver outros itens. Verificar identidade da bebida, dimensão e posição no balcão registrado nesse instante. Usar a fase do dia no Overworld, em vez do relógio do cliente. Para o playtest, partir de `16800 <= floorMod(dayTime, 24000) < 19200`. É uma janela de 2400 ticks de tempo do mundo centrada no tick 18000, equivalente a dois minutos a 20 ticks por segundo com o ciclo normal ativo.

Iniciar uma sequência breve por jogador. Aplicar lentidão temporária e disparar escurecimento e som de batimentos somente para o cliente que cumpriu o ritual. Encerrar os efeitos com o jogador no salão e a xícara já devolvida. Permitir novos rituais após a sequência, sem sobrepor duas sequências para o mesmo jogador. Cancelar a apresentação em caso de morte, desconexão ou troca de dimensão provocada por outro sistema. Guardar o estado transitório da sequência fora do save e limpar apenas efeitos pertencentes ao ritual.

## Risks / Trade-offs

- **Terreno e rotação.** Testar seeds e orientações distintas para evitar portas soterradas, edifícios suspensos e marcadores deslocados. O ritual deve consultar só a região da posição do jogador, apenas ao terminar a bebida relevante, sem carregar outros chunks.
- **Trocas com componentes e estoque.** Exercitar transações reais no servidor para confirmar que ofertas parecidas distinguem perfis, que ofertas cheias ou indisponíveis preservam os itens e que reconexão e reposição preservam o nível.
- **Dupla ativação e diagnóstico.** Registrar transições do ritual no debug existente, com posição, hora do mundo e motivo de uma recusa relevante, sem log por tick. Usar aviso para inconsistências de geração ou vínculo, como um balcão registrado sem Barista inicializado. Conferir custo e volume com debug ligado e desligado.

## Migration Plan

Gerar cafeterias em terreno novo elegível. Não reescrever chunks existentes nem exigir migração de recipientes ou lotes legados.

## Open Questions

- Ajustar no playtest a frequência de geração, os biomas elegíveis e a folga necessária ao redor da fundação.
- Calibrar quantidades, pagamentos por encomenda, preços de tabela, ritmo da reposição e duração dos efeitos com uma partida em sobrevivência. O nível Mestre começa com a venda do premium e as encomendas herdadas. Uma encomenda adicional nesse nível pode ser avaliada depois.
