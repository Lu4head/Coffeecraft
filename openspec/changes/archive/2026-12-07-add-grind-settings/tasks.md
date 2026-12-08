## 1. Ajuste e saída

- [x] 1.1 Implementar seleção e persistência no estado compartilhado dos moedores. Testar os quatro ajustes, bloqueio do lote e NBT antigo com progresso.
- [x] 1.2 Conservar os componentes na saída e rejeitar queimados por mão e funil. Cobrir manual, elétrico com interrupção por redstone, saída inferior cheia e ejeção.
- [x] 1.3 Exibir e traduzir o ajuste nos dois idiomas e descrever controles e automação em docs/gameplay/processing.md. Conferir as mensagens nos dois moedores.

## 2. Coador

- [x] 2.1 Validar granulometria no coador e reter a pilha para cancelamento e quebra. Cobrir moagem inadequada, pó legado e coador antigo já carregado.
- [x] 2.2 Atualizar docs/gameplay/brewing.md e repetir brewAndDrinkCoffee e breakingLoadedBrewerReturnsInputs com conferência dos componentes devolvidos.

## 3. Aceite integrado

- [x] 3.1 Executar `.\gradlew.bat build runGameTestServer` e registrar os resultados. Verificar em sobrevivência a cadeia do forno e a do torrador até uma xícara de coado.

## Resultado do aceite

O wrapper Gradle concluiu `build runGameTestServer` com Java 21 em modo offline. Os 22 GameTests obrigatórios passaram. Com jogadores de teste em sobrevivência, `furnaceBeanToPourOverInSurvival` e `roasterBeanToPourOverInSurvival` partiram do grão verde, verificaram a torra e a moagem no barril e recolheram uma xícara após a infusão. A conferência das mensagens usou os componentes enviados pelo servidor e os arquivos en_us e pt_br.
