# Testes automatizados e aceite

Cada etapa do [roteiro](../design-coffeecraft.md#roteiro-de-implementação) deve ter testes automatizados para as regras verificáveis das funcionalidades entregues. Defina os cenários no planejamento e implemente os testes junto do código. Mudanças de comportamento atualizam a cobertura afetada. Para um bug reproduzível, crie um teste que falhe com o comportamento anterior e passe após a correção. Ajustes de texto e documentação usam verificações focadas no que mudou.

## Escolha o nível do teste

| Caso | Validação |
| --- | --- |
| Cálculo puro ou regra isolada, como faixas de torra | Teste unitário em `src/test/java` quando o projeto adotar um executor. Cubra limites e entradas relevantes. |
| Comportamento com blocos, entidades, inventário, ticks ou recursos do jogo | GameTest que exercite a interação do jogador ou o ponto de entrada real do servidor. |
| Persistência ou compatibilidade com saves | Automatize gravação e leitura com dados representativos, inclusive de formatos anteriores quando afetados. Exercite também recarga ou reinício no servidor quando depender do ciclo de vida do mundo. |
| Rede, sincronização e troca de dimensão | Automatize as regras e os efeitos testáveis no servidor. Verifique o fluxo com um cliente conectado ao servidor dedicado, inclusive reconexão quando aplicável. |
| Visual, áudio, controles, balanceamento e geração em diferentes seeds | Automatize invariantes reproduzíveis e complemente com playtest no ambiente apropriado. |

## Como escrever os casos

- Cubra o fluxo principal, uma condição de recusa relevante e os limites da regra. Conforme o risco, verifique consumo e produção únicos, inventário cheio, quebra ou cancelamento, dois jogadores, recarga de chunk e dados antigos.
- Exercite comportamento observável. Após a ação, confira o estado, os itens e os efeitos pertinentes. Ao testar uma recusa, confirme que entradas e progresso foram preservados conforme a regra.
- Mantenha os casos independentes. Use estruturas e dados mínimos, limpe efeitos que atinjam outros testes e controle ticks, hora do mundo e aleatoriedade quando o resultado depender deles. Use a espera do GameTest com timeout em ticks para ações agendadas. Evite esperas por tempo de relógio.
- Nomeie cada caso pelo comportamento que ele comprova. As mensagens de falha devem indicar qual resultado era esperado. Reaproveite o código de produção e fixtures existentes quando fizerem sentido. Testes de aceite devem gerar falha na execução quando uma regra for quebrada.

## Configuração atual

Os GameTests registrados ficam junto do código da mecânica em `src/main/java`. Siga o padrão de `@GameTestHolder(CoffeeCraft.MODID)` e `@GameTest(template = "...")`. As estruturas NBT ficam em `src/main/resources/data/coffeecraft/structure/`. [NeoForge 1.21.1 — Game Tests](https://docs.neoforged.net/docs/1.21.1/misc/gametest/)

A classe `BrewingGameTests` usa a estrutura `brewing_test` para testar colheita, moagem manual, aquecimento com preparo e consumo e recuperação dos insumos do coador ao quebrá-lo. [Casos existentes](../../src/main/java/com/mod/coffeecraft/coffee/brewing/BrewingGameTests.java) · [Estrutura de teste](../../src/main/resources/data/coffeecraft/structure/brewing_test.nbt)

```powershell
.\gradlew.bat runGameTestServer
```

O torrador usa a mesma estrutura para validar a receita em sobrevivência, as janelas de retirada, o combustível, a recuperação do lote e a compatibilidade com grãos legados. [RoastingGameTests](../../src/main/java/com/mod/coffeecraft/coffee/roasting/RoastingGameTests.java)

Em Linux e macOS, use `./gradlew runGameTestServer`. O [build do projeto](../../build.gradle) registra essa execução separadamente. A [CI](../../.github/workflows/build.yml) executa `./gradlew build`. A suíte GameTest é executada explicitamente, e o projeto ainda não tem suíte unitária configurada.

## Evidência de conclusão

1. Relacione os critérios de aceite aos testes que os cobrem.
2. Execute a suíte automatizada aplicável pelo wrapper. Confirme que os testes esperados foram descobertos, que passaram e que os casos de regressão exercitam o problema.
3. Complete as verificações em cliente, servidor ou sobrevivência exigidas pelo fluxo e revise os [diagnósticos](logging.md) da mudança.
4. Informe os comandos, resultados e pendências. Se um cenário relevante só puder ser verificado manualmente, registre o motivo e o resultado. Se uma verificação obrigatória estiver bloqueada, deixe o aceite correspondente pendente.
