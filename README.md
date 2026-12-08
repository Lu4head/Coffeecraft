# Coffeecraft

Coffeecraft é um mod de Minecraft Java sobre fazer café, da colheita do fruto ao primeiro gole. O projeto nasceu do protótipo Cafezin e é desenvolvido para **Minecraft 1.21.1**, **NeoForge 21.1.268** e **Java 21**.

O projeto prevê uma dimensão própria chamada **Coffeeland**. Beber o descafeinado superfaturado de uma cafeteria à meia-noite arrasta o jogador para a versão em ruínas do prédio. Para voltar, ele precisa explorar o Bosque das Cerejas e preparar uma boa xícara com os grãos locais. [Ritual e travessia](docs/design-coffeecraft.md#o-descafeinado-da-casa)

## O que já está no mod

- **Cafeeiros e madeira de café.** Colha frutos maduros das folhas, plante mudas e use a madeira para construir. Procure cafeeiros em selvas, selvas esparsas, selvas de bambu, florestas comuns e savanas. Grãos frescos também podem aparecer em baús de vilas e minas abandonadas.
- **Preparo dos grãos.** Beneficie os frutos, torre os grãos no forno e moa à mão ou com um moedor elétrico acionado por redstone.
- **Café coado.** Aqueça água na chaleira e despeje no coador. O gotejamento tem som e partículas, e a xícara volta vazia depois do consumo.

### Seu primeiro café

1. Colha frutos maduros do cafeeiro. Use a bancada para obter grãos frescos e prepare os grãos verdes para a torra. Guarde alguns grãos frescos se quiser fazer mudas.
2. Torre os grãos verdes no forno ou use o [torrador](docs/gameplay/processing.md#como-operar-o-torrador) para escolher uma torra clara, média ou escura. Coloque os grãos torrados no moedor. No modelo manual, interaja com a mão vazia para girar a manivela.
3. Encha a chaleira em uma fonte de água, coloque-a sobre uma fogueira acesa e recolha-a quando a água estiver quente.
4. Coloque uma xícara vazia, um filtro e café moído no coador, nessa ordem. Despeje a água quente e interaja com o coador quando o gotejamento terminar.

## O que vem depois

O [guia de preparo](docs/gameplay/brewing.md) explica como extrair expresso comum e premium e servir em recipientes de um a quatro goles. O [roteiro de desenvolvimento](docs/design-coffeecraft.md) detalha a prensa francesa, a cafeteira italiana, a impressora de canecas, o ritual de acesso a Coffeeland, o Baristinha e a compatibilidade com Farmer’s Delight e Cooking for Blockheads.

## Instalação e desenvolvimento

Para jogar, compile o projeto e copie o `.jar` gerado em `build/libs/` para a pasta `mods/` de um perfil de Minecraft Java 1.21.1 com NeoForge 21.1.268.

Para desenvolver, use o **JDK 21** e execute o wrapper Gradle na raiz do repositório.

| Ação | Windows | Linux e macOS |
| --- | --- | --- |
| Compilar e gerar o `.jar` | `.\gradlew.bat build` | `./gradlew build` |
| Abrir o cliente de desenvolvimento | `.\gradlew.bat runClient` | `./gradlew runClient` |
| Rodar os testes no jogo | `.\gradlew.bat runGameTestServer` | `./gradlew runGameTestServer` |

Os GameTests cobrem a colheita, a moagem manual, o preparo e consumo do café e a devolução dos insumos ao quebrar o coador carregado.

## Documentação do projeto

- [Índice da documentação](docs/README.md)
- [Como documentar o Coffeecraft](docs/development/documentation.md)
- [Testes automatizados](docs/development/testing.md)
- [Logs e desempenho](docs/development/logging.md)
- [Guia para agentes](AGENTS.md)

O mod está configurado como **All Rights Reserved**. Os arquivos fornecidos pelo template NeoForge MDK têm licença MIT. [Metadados do mod](gradle.properties) · [Licença do template](TEMPLATE_LICENSE.txt)
