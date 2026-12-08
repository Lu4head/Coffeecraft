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

Revise a documentação afetada em cada implementação e entregue as correções junto do código. O [guia de documentação](documentation.md) define onde registrar cada assunto, como escrever os guias e quando criar, dividir ou substituir uma página.
