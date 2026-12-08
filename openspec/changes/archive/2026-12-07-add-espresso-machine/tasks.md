## 1. Montagem e receita

- [x] 1.1 Registrar máquina de ferro e cobre, porta-filtro e regulador de cobre, redstone e um comparador. Verificar receitas na bancada, instalação única, recarga da melhoria e devolução na quebra.
- [x] 1.2 Implementar carga, encaixe, validação e recuperação antes da extração. Cobrir em GameTest o comum da fornalha, torra média na máquina básica, montagem incompleta e saída cheia.

## 2. Ciclo e entrega

- [x] 2.1 Persistir e sincronizar fases, insumos comprometidos e recipiente. Testar dois acionamentos, tentativa de retirada durante o ciclo, recarga e quebra antes e depois da conclusão.
- [x] 2.2 Implementar parada manual pelo servidor e encerramento automático. Testar os ticks anterior, inicial, final e posterior à faixa, a torra incorreta, a ausência de intervenção e duas paradas simultâneas. Verificar qualidade e dose única em cada caso.
- [x] 2.3 Guardar a dose que aguarda recipiente compatível. Testar troca, recarga e quebra com caneca parcial, verificando saldo, qualidade e consumo único.
- [x] 2.4 Sincronizar mostrador, vapor, jato e som. Traduzir o motivo de cada resultado em pt_br e en_us, conferir com cliente conectado e documentar os controles em docs/gameplay/brewing.md.

## 3. Aceite integrado

- [x] 3.1 Executar `.\gradlew.bat build runGameTestServer` e registrar os resultados. Em sobrevivência, preparar comum antes do Nether, instalar o regulador após obter quartzo e repetir duas doses premium consecutivas. Servir numa caneca e consumir uma xícara premium. Registrar se o jogador entendeu o motivo do erro e se os 60 ticks funcionaram com a latência do servidor.

### Evidência de aceite

- O build com Java 21 e `.\gradlew.bat --offline --no-daemon build runGameTestServer` aprovou 37 GameTests. A suíte cobriu os ticks 39, 40, 99 e 100, o encerramento automático, a recarga, a quebra e a entrega única.
- Um cliente automatizado em sobrevivência conectado a um servidor dedicado local tirou expresso comum antes de ir ao Nether. O cenário extraiu quartzo de minério do Nether, fabricou o comparador e o regulador e instalou a melhoria. O cliente serviu a primeira dose premium numa caneca estampada, tirou a segunda numa xícara e bebeu seu único gole, recuperando a xícara vazia.
- O servidor informou 0 ms de ping nessa conexão local. O cliente acionou as duas paradas premium com o ponteiro no tick 56 e o servidor encerrou ambas no tick 57. As capturas mostraram ponteiro, vapor e jato, e o cliente recebeu o sino. A parada antecipada mostrou «A pressão ainda estava subindo» em português e «Pressure was still building» em inglês. Ao ler a mensagem em português, o jogador identificou que deveria esperar a pressão subir mais na próxima tentativa.
