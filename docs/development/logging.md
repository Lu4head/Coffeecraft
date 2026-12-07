# Logs, depuração e desempenho

Os logs do Coffeecraft devem permitir identificar a operação que falhou, a transição que levou a um bug e a parte de um tick ou fluxo que ficou lenta. Use a infraestrutura SLF4J do jogo e uma categoria por classe ou funcionalidade sob `com.mod.coffeecraft`. Use mensagens parametrizadas com `{}` e mantenha o texto dos diagnósticos em inglês.

## Quando registrar

| Nível | Usar para | Exemplo |
| --- | --- | --- |
| `ERROR` | Falha inesperada que impede concluir uma operação, compromete uma regra ou impede carregar dados necessários. | Falha ao ler o estado salvo de uma estação. |
| `WARN` | Anomalia recuperável que merece investigação. | Aplicação de um valor de recuperação ao ler um estado inconsistente. |
| `INFO` | Evento operacional pouco frequente e relevante para quem administra a instância. | Integração opcional habilitada durante a inicialização. |
| `DEBUG` | Detalhe sob demanda para reproduzir um bug ou medir um gargalo. | Transição de fase do coador, interrupção por redstone ou resumo de tempo gasto em uma operação. |

Registre falhas na camada que conhece a operação e seu desfecho. Inclua a exceção, quando existir, para preservar a stack trace. Cada falha deve ter um registro no ponto responsável, com o contexto necessário para investigar o que aconteceu e como a operação terminou. Trate cliques inválidos, insumos ausentes e espera por uma fase como condições de jogo esperadas. Use feedback localizado quando o jogador precisar agir.

Inclua a operação, a fase e o resultado. Acrescente, quando ajudar, lado lógico, ID registrado, dimensão, posição do bloco e contagens de trabalho. Use um nome estável para filtrar a mesma operação em execuções diferentes. Evite credenciais, dados pessoais, conteúdo de chat e dumps de inventário ou NBT.

## Ativar e desativar o debug

**Estado atual.** O `build.gradle` configura `logLevel = org.slf4j.event.Level.DEBUG` para os ambientes lançados pelo ModDevGradle. Ajuste esse nível para `INFO` ou `DEBUG` ao investigar no ambiente de desenvolvimento. O mod ainda precisa implementar seu próprio controle de debug. [Build do Coffeecraft](../../build.gradle) · [ModDevGradle — configurações de execução](https://github.com/neoforged/ModDevGradle#runs)

**Contrato para a implementação.** O debug do Coffeecraft deve vir desligado por padrão e ser ativável por processo, em cliente e servidor dedicado, sem recompilar. Use a propriedade de JVM `-Dcoffeecraft.debug=true` ao implementá-lo. Omitir a propriedade ou defini-la como `false` deve desativar o debug na próxima inicialização. O logger da instância também precisa aceitar o nível `DEBUG` para emitir essas mensagens. Mantenha `WARN` e `ERROR` independentes da opção. Ao implementar o controle, registre o modo de acioná-lo no launcher, no servidor e nas execuções do wrapper.

Para investigar a execução atual, comece por `logs/latest.log` na pasta da instância e consulte `logs/debug.log` quando estiver disponível. Nas execuções padrão do wrapper, a pasta da instância é `run/`. Em multiplayer, consulte primeiro os logs do servidor para alterações de mundo ou inventário, e os do cliente para problemas de tela, som ou renderização.

## Medir sem aumentar a lentidão

- Instrumente operações suspeitas, como ticks de estações, buscas por blocos ou entidades, geração e travessia. Separe trabalho do servidor de atualização e renderização no cliente.
- Verifique a opção do mod e o nível do logger antes de coletar dados, montar contexto caro ou iniciar medições. Em caminhos frequentes, use amostragem, agregação ou limitação de frequência. Evite uma linha por tick, quadro, bloco ou entidade e limite a repetição de falhas idênticas.
- Meça duração real com relógio monotônico, como `System.nanoTime()`. Informe a unidade no registro. Em resumos, inclua quantidade de operações, janela observada e duração média ou máxima conforme o caso. Use limiares definidos para o fluxo e distingua tempo de processamento de espera por ticks.
- Reproduza em um mundo de teste, com a mesma versão, seed, área carregada e quantidade de estações ou entidades entre as medições. Compare debug desligado e ligado para identificar o custo da instrumentação. Em servidor, acompanhe tempo por tick. No cliente, acompanhe tempo por quadro quando a queixa for visual.
- Correlacione o horário e a operação nos logs com um perfil da JVM quando a origem do custo permanecer incerta. Com o JDK 21, identifique a JVM com `jcmd -l` e use `jcmd <PID> JFR.start name=coffeecraft settings=profile duration=30s filename=coffeecraft.jfr`, substituindo `<PID>` pelo identificador real. Capture no processo afetado, enquanto o problema é reproduzido. [JDK 21 — jcmd](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jcmd.html)

## Verificar na entrega

Reproduza o fluxo com debug desligado e confirme que o trabalho de diagnóstico fica inativo. Ative-o, repita a operação e confira que a mensagem permite identificar fase, contexto e resultado. Reproduza uma falha relevante e confirme que o erro fica disponível mesmo com debug desligado. Em caminhos frequentes, confirme que o volume de mensagens é limitado e compare o custo sob a mesma carga. Registre o cenário, o processo, a configuração e a janela medida quando relatar um gargalo.
