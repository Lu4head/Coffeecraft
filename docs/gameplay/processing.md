# Beneficiamento e moagem

A bancada transforma o fruto em grão fresco e o grão fresco em grão verde. Fornalha, defumador e fogueira torram o grão verde. Os dois moedores recebem grãos torrados e entregam um pó por grão processado.

- **Manual.** Uma interação de mão vazia aciona a manivela. O ciclo processa um grão após 20 ticks.
- **Elétrico.** Com grãos e sinal de redstone, processa um grão a cada 20 ticks. A perda do sinal pausa o progresso enquanto houver grãos.

Os moedores guardam grãos e progresso em `BlockEntity`. O torrador com perfis e os ajustes de moagem fazem parte do [roteiro](../design-coffeecraft.md#do-cafeeiro-à-xícara).

O renderizador do cliente desenha a manivela e o rotor como peças separadas. O estado sincronizado do bloco aciona a rotação e controla a exibição dos grãos. Essas animações são incluídas no JAR do Coffeecraft. [GrinderRenderer](../../src/main/java/com/mod/coffeecraft/client/grinding/GrinderRenderer.java)

## Onde alterar

| Parte | Fonte |
| --- | --- |
| Beneficiamento e torra | [Receitas do mod](../../src/main/resources/data/coffeecraft/recipe/) |
| Registro dos moedores | [ModGrinders](../../src/main/java/com/mod/coffeecraft/registry/ModGrinders.java) |
| Interação, ciclos e dados salvos | [Pacote grinding](../../src/main/java/com/mod/coffeecraft/coffee/grinding/) |

## Validação

O GameTest `manualGrinderProducesOneGroundCoffee` cobre a inserção do grão e a produção de um pó. Para mudanças no elétrico ou no estado compartilhado, cubra a interrupção por redstone, a retomada, o consumo único e a quebra ou recarga da estação conforme a regra alterada. Em jogo, confirme a saída e o feedback com a estação vazia e com insumos.

O pó segue para o [preparo no coador](brewing.md).
