# Desenvolvimento do Coffeecraft

O projeto usa Java 21, Minecraft 1.21.1 e NeoForge, com versões declaradas em [gradle.properties](../../gradle.properties) e [build.gradle](../../build.gradle). Execute o wrapper a partir da raiz do projeto. No PowerShell, use `.\gradlew.bat`. No Linux e macOS, use `./gradlew`. A primeira execução pode precisar baixar a distribuição Gradle e as dependências.

| Tarefa do wrapper | Quando usar |
| --- | --- |
| `compileJava` | Conferir mudanças Java de forma focada. |
| `build` | Validar compilação, verificações ligadas ao build e empacotamento. |
| `runGameTestServer` | Executar os GameTests do namespace `coffeecraft`. |
| `runClient` | Exercitar o fluxo no jogo e conferir apresentação, áudio ou entrada. |
| `runServer` | Verificar carregamento e comportamento em servidor dedicado. Conecte um cliente de teste para fluxos que dependam de jogador. |
| `runData` | Regenerar recursos quando houver um provedor responsável. Revise os arquivos gerados. |

Crie mundos descartáveis para verificações que alterem blocos, saves ou dimensões. Consulte [Testes](testing.md) para escolher a validação e [Logs e desempenho](logging.md) para investigar falhas e lentidão.

## Manutenção da documentação

| Mudança | Onde revisar |
| --- | --- |
| Fluxo, regra ou disponibilidade de uma mecânica | Guia da [mecânica](../gameplay/README.md), roteiro e especificação aplicável |
| Registro, caminho, estado salvo ou divisão cliente/servidor | [Referências técnicas](../README.md#entradas-por-tarefa) e guia da mecânica |
| Comando, ambiente, testes ou diagnósticos | Este guia, [Testes](testing.md) ou [Logs e desempenho](logging.md) |
| Criação ou movimentação de páginas | Índices, links relativos e âncoras afetados |

Descreva o comportamento onde ele é mantido e use links nas demais páginas. Diferencie proposta, código identificado e comportamento validado. Em mudanças documentais, confira caminhos, âncoras, nomes de tarefas e afirmações contra as fontes.
