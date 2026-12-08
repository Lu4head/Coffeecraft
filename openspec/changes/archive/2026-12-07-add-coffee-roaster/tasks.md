## 1. Grão e estação

- [x] 1.1 Registrar bloco, item, receita de bancada, grão queimado e componente de torra. Verificar fabricação em sobrevivência e leitura de grão legado.
- [x] 1.2 Persistir inventário, combustível e tempo ativo. Cobrir os dois limites de cada faixa, pausa e retomada por GameTest.

## 2. Retirada e feedback

- [x] 2.1 Implementar retirada e quebra no servidor. Verificar contagens antes da torra, após queimar, com dois operadores e após recarga em cada faixa.
- [x] 2.2 Adicionar modelo, cor e nome do perfil em pt_br e en_us. Conferir legibilidade das janelas no cliente e documentar tempos e combustível em docs/gameplay/processing.md.

## 3. Aceite integrado

- [x] 3.1 Executar `.\gradlew.bat build runGameTestServer` e registrar os resultados. Acompanhar em servidor dedicado um lote da carga à retirada após reabrir o mundo.

## Evidências de aceite

- Em 07/12/2026, `.\gradlew.bat --offline --no-daemon build runGameTestServer` passou com Java 21 e NeoForge 21.1.268. Os 13 GameTests obrigatórios passaram, incluindo os 7 de torra.
- Em um mundo isolado de servidor dedicado, um jogador simulado carregou 7 grãos verdes e 2 gravetos. O servidor encerrou com o lote estacionado em 200 ticks ativos. Outra inicialização leu os mesmos 7 grãos, 200 ticks e zero calor. Um graveto adicional permitiu retirar 7 grãos com perfil médio e deixou a estação vazia.
- Clientes gráficos conectados ao servidor local mostraram os nomes das quatro faixas de torra em português e inglês. No modelo final, as capturas em inglês mostraram também a mudança de cor da cuba e da faixa lateral. Com o debug ativado, o servidor registrou as transições nos ticks 120, 240, 360 e 480.
