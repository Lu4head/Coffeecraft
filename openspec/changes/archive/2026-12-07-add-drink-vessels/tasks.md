## 1. Recipientes e serviço

- [x] 1.1 Registrar receitas, itens, modelos e textos em pt_br e en_us. Verificar fabricação dos três recipientes novos e descrição do saldo nos quatro tamanhos.
- [x] 1.2 Implementar enchimento de uma unidade por dose e leitura de componentes. Automatizar primeira dose, recarga parcial, capacidade máxima, estampa e recusa de mistura sem perda.

## 2. Consumo e continuidade

- [x] 2.1 Adaptar o término de uso no servidor. Testar 1/2/3/4 usos, fome cheia, interrupção, inventário cheio, criativo e xícara legada.
- [x] 2.2 Gravar e reler uma caneca parcial estampada e testar o último gole. Atualizar docs/gameplay/brewing.md com capacidades e verificar a descrição em jogo.

## 3. Aceite integrado

- [x] 3.1 Executar `.\gradlew.bat build runGameTestServer` e registrar os resultados. Conferir em jogo o consumo da xícara do coador e o retorno do recipiente ao beber com fome cheia.

## Resultado do aceite

O wrapper executou `build runGameTestServer` em Java 21. Os 27 GameTests obrigatórios passaram, incluindo fabricação, recarga e recusa, consumo em sobrevivência e criativo e restauração da caneca estampada com expresso comum. Em um mundo isolado do cliente NeoForge 1.21.1 em pt_br, um jogador em sobrevivência retirou uma xícara do coador pronto, bebeu com fome 20 e recebeu a xícara vazia na mão. A descrição da caneca exibiu “2/3 goles”.
