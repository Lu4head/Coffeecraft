# Como documentar o Coffeecraft

Trate a documentação como parte da implementação. Um guia deve permitir que alguém que chegou depois entenda o comportamento atual, encontre onde ele é definido e saiba como verificá-lo.

## Durante a implementação

1. **Ao começar**, consulte o [índice](../README.md) e identifique as páginas que a mudança pode afetar. Se a mudança tiver uma proposta no OpenSpec, inclua a atualização dos guias afetados entre as tarefas de implementação.
2. **Ao concluir o código**, atualize as páginas na mesma entrega. Revise o que mudou para quem joga ou contribui, como interação, pré-requisitos, receitas, caminhos de recursos, comandos, compatibilidade ou cenários de teste. Se a mudança for interna e os guias continuarem corretos, a revisão basta.
3. **Antes de encerrar**, confira as afirmações contra o código, os recursos e os testes. Valide os links e as âncoras que você adicionou ou alterou. Na descrição da entrega, indique as páginas revistas e as verificações que ficaram pendentes.

Por exemplo, ao mover os modelos do coador, atualize os links do guia de preparo e, se a mudança introduzir uma convenção reutilizável, registre-a no guia de estrutura. Ao mudar a sequência de preparo, atualize o passo a passo e os cenários de validação no guia da mecânica. [Preparo e consumo](../gameplay/brewing.md) · [Estrutura do projeto](../codebase/project-structure.md)

## Onde escrever

Descreva cada assunto em uma página de referência e aponte para ela nos outros guias. Vincule a fonte que mantém o detalhe, como a receita, o registro, o teste ou a configuração do Gradle.

| O leitor precisa saber… | Onde registrar |
| --- | --- |
| O que já é possível fazer, como jogar e onde alterar uma mecânica | [Guias de mecânicas](../gameplay/README.md) |
| Onde colocar uma classe ou um recurso e como o código divide responsabilidades | [Estrutura do projeto](../codebase/project-structure.md) e [Arquitetura](../codebase/architecture.md) |
| Como preparar o ambiente, executar comandos, testar ou diagnosticar | [Guias de desenvolvimento](README.md) |
| O que foi planejado e como a experiência deve evoluir | [Design e roteiro](../design-coffeecraft.md) |
| Quais requisitos e critérios de aceite se aplicam a uma mudança | [OpenSpec](../../openspec/) |
| Onde começar a jogar ou contribuir | [README da raiz](../../README.md) e [índice da documentação](../README.md) |

Use linguagem de comportamento atual para o que já existe no código. Identifique explicitamente trechos planejados e cenários que ainda precisam de validação. Quando uma entrega implementar apenas parte de uma proposta, registre o que entrou no guia da mecânica e mantenha o restante visível no roteiro ou na proposta. Se o código divergir de uma especificação aplicável, registre a divergência e a decisão que a resolve.

## Como escrever

- Escreva em português do Brasil e use Markdown. Preserve nomes de classes, IDs, caminhos e comandos como aparecem no projeto. Use nomes de arquivo em inglês, em minúsculas e com hífens entre palavras, seguindo o padrão das páginas existentes.
- Abra com um título e um parágrafo que explique o assunto. Use seções com nomes específicos, passos numerados para procedimentos e tabelas quando facilitarem localizar fontes ou comparar opções. Use links relativos com rótulos descritivos para arquivos do projeto.
- Nos guias de mecânica, descreva o fluxo do jogador, seus pré-requisitos e os resultados relevantes. Use **Onde alterar** para os links de código e recursos e **Validação** para indicar cenários automatizados e verificações em jogo. Inclua limites, compatibilidade com saves e diferenças entre cliente e servidor quando fizerem parte da mudança.
- Nos guias técnicos, registre responsabilidades, convenções e exemplos extraídos do projeto. Em procedimentos, indique de onde executar os comandos, os pré-requisitos e o resultado esperado quando fizerem diferença para reproduzir o fluxo.

## Como fazer os guias evoluírem

- Amplie a página existente quando o leitor chegar a ela pela mesma tarefa. Crie uma página quando o tema passar a ter um objetivo próprio, como uma nova mecânica com fluxo e validação independentes. Adicione a página ao índice da seção e ao índice geral se ela abrir um novo ponto de entrada.
- Divida uma página quando misturar assuntos que o leitor consulta separadamente. Ao mover ou renomear um guia, atualize os índices e os links que apontavam para ele, incluindo referências a seções.
- Ao substituir ou remover um fluxo, revise os exemplos e as instruções antigas nas páginas afetadas. Mantenha orientações de migração junto da referência atual enquanto forem necessárias para atualizar mundos, configurações ou resource packs.
