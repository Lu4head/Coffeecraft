# Tarefas da cafeteria

## 1. Estrutura e descoberta

- [ ] 1.1 Criar o template NBT do salão, o registro de geração, a seleção de biomas e os marcadores do balcão, do Barista e do recibo. Verificar a fundação e o acesso à entrada em múltiplas seeds e cobrir a transformação dos marcadores em todas as orientações.
- [ ] 1.2 Implementar o recibo legível no chão e a apresentação do cardápio com traduções em `pt_br` e `en_us`. Verificar em jogo que a pista é acessível contornando o balcão e basta para identificar bebida, lugar e horário.
- [ ] 1.3 Adicionar o guia de gameplay da cafeteria e referenciá-lo no índice. Conferir que descreve a geração em terreno novo e que os links para recursos e testes abrem nos arquivos corretos.

## 2. Barista e trocas

- [ ] 2.1 Criar o Barista exclusivo, invulnerável e vinculado ao balcão, com reposição no mesmo local. Cobrir ataques, carga e recarga da estrutura, persistência e inicialização sem duplicata. Confirmar em jogo a presença ao meio-dia e à meia-noite.
- [ ] 2.2 Montar as ofertas fixas por nível e as porções vendidas. Cobrir em GameTests a progressão, o premium restrito a Mestre, as encomendas com os componentes exatos e a devolução da caneca após seu último gole.
- [ ] 2.3 Integrar pagamento, descontos e reposição às trocas de villager. Exercitar saldo insuficiente, dois jogadores com reputações diferentes, estoque esgotado e retomada após reposição e reabertura do mundo. Conferir em jogo o preço de tabela e o valor efetivo na interface.
- [ ] 2.4 Documentar o comércio no guia da cafeteria e verificar o cardápio por nível, as encomendas, a reposição e o preço de tabela contra as ofertas efetivamente geradas.

## 3. Descafeinado e ritual

- [ ] 3.1 Integrar o último gole à validação de bebida, balcão da estrutura gerada e fase do dia no servidor. Cobrir início e fim da janela, término após sair da área, bebida errada, gole intermediário, interrupção, consumo simultâneo e devolução do recipiente.
- [ ] 3.2 Implementar lentidão, escurecimento e batimentos por jogador com limpeza ao terminar ou interromper a sequência. Verificar em cliente conectado que o efeito não vaza para o outro jogador e que o Barista continua atendendo. Verificar os diagnósticos com debug ativado e desativado.
- [ ] 3.3 Atualizar o guia da cafeteria, o guia de consumo e a etapa 3 do roteiro com as regras verificadas. Alinhar a referência ao ritual na proposta do expresso se ela ainda estiver ativa. Conferir as âncoras e a descrição do término local.

## 4. Aceite de ponta a ponta

- [ ] 4.1 Executar `.\gradlew.bat build runGameTestServer` com Java 21. Registrar resultados e reproduzir em servidor dedicado, com dois jogadores, a descoberta da cafeteria, as trocas até Mestre, uma tentativa fora da janela e um ritual válido deduzido a partir do recibo. Conferir a volta da visão, a xícara devolvida e a continuidade do atendimento.
