# Guia para agentes do Coffeecraft

O Coffeecraft é um mod para Minecraft Java 1.21.1 com NeoForge e Java 21. O projeto usa o wrapper Gradle, o namespace `coffeecraft` e o pacote base `com.mod.coffeecraft`.

## Por onde começar

| Guia | Quando consultar |
| --- | --- |
| [Índice da documentação](docs/README.md) | Encontrar guias por tarefa e seguir para as fontes pertinentes. |
| [Mecânicas implementadas](docs/gameplay/README.md) | Localizar o fluxo atual, seu código e os casos de validação. |
| [Arquitetura](docs/codebase/architecture.md) e [estrutura](docs/codebase/project-structure.md) | Definir responsabilidades, persistência, fronteiras entre lados e localização de arquivos. |
| [Testes](docs/development/testing.md) e [logs](docs/development/logging.md) | Definir a cobertura de aceite e os diagnósticos de uma mudança. |
| [Como documentar](docs/development/documentation.md) | Identificar os guias afetados e atualizar a documentação junto da implementação. |
| [Design e roteiro](docs/design-coffeecraft.md) | Entender a experiência desejada e as próximas entregas. |

Comece pelo pedido atual e pela documentação da mecânica afetada. Siga os links para o código, os recursos e os testes necessários. Quando houver uma especificação aplicável, consulte-a para entender o comportamento esperado. Confira a implementação nas fontes e registre como foi validada. Trate divergências entre roteiro, especificação e código de forma explícita.

## Fluxo de trabalho

1. Faça ajustes localizados diretamente e valide o que foi afetado. Para uma nova mecânica ou mudanças relevantes em regras, persistência, rede ou integração, consulte as especificações e propostas relacionadas em [OpenSpec](openspec/). Use esse fluxo para registrar decisões e critérios de aceite da mudança.
2. Preserve os padrões da mecânica. Mantenha a alteração focada, revise o impacto nos guias em cada implementação e atualize os trechos afetados na mesma entrega. Siga o [guia de documentação](docs/development/documentation.md) para escolher as páginas e validar as alterações.
3. Inclua testes automatizados junto de funcionalidades novas e mudanças de comportamento. Acrescente um teste de regressão ao corrigir um bug reproduzível. Execute os casos aplicáveis pelo wrapper e complemente com verificações em jogo conforme [Testes](docs/development/testing.md).
4. Em caminhos com falhas inesperadas, transições difíceis de reproduzir ou risco de lentidão, inclua diagnósticos no ponto responsável. Revise níveis, ativação do debug e custo do registro conforme [Logs e desempenho](docs/development/logging.md).
5. Ao concluir, informe os testes e cenários efetivamente executados, o impacto documental e as verificações ainda pendentes.

## Regras essenciais

- Organize código de jogo por funcionalidade. Mantenha os pontos de entrada `@Mod` focados no ciclo de vida e crie pacotes conforme surgirem classes para ocupá-los.
- Faça o servidor lógico decidir e aplicar alterações de mundo, inventário e progressão. Mantenha APIs de renderização e telas em classes carregadas somente no cliente físico.
- Preserve IDs registrados, formatos salvos e comportamento existente fora do escopo pedido. Trate mudanças incompatíveis como parte explícita do trabalho.
- Use nomes de código em inglês e traduções para mensagens exibidas ao jogador. Inclua `en_us` e `pt_br` ao introduzir texto do mod.
