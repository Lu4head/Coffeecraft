# Organização de diretórios

Os caminhos Java são organizados por mecânica. Os recursos seguem a estrutura que o Minecraft 1.21.1 carrega. Este guia indica onde colocar arquivos novos conforme entram no jogo.

## Raiz do repositório

| Caminho | Conteúdo |
| --- | --- |
| `AGENTS.md` | Instruções básicas e índice dos guias para agentes. |
| [docs/](../README.md) | Design, mecânicas atuais, referências técnicas e guias de desenvolvimento. |
| `openspec/` | Especificações e artefatos de mudanças gerenciadas via OpenSpec. |
| `src/main/java/` | Código do mod, inicialização comum e GameTests registrados. |
| `src/main/resources/` | Recursos escritos à mão que entram no mod. |
| `src/main/templates/META-INF/neoforge.mods.toml` | Template de metadados processado pelo Gradle. |
| `src/generated/resources/` | Saída do datagen incluída no conjunto de recursos do mod. |
| `build.gradle` e `gradle.properties` | Configuração de build, versões-alvo e configurações de execução. |

## Pacotes Java

A árvore mostra o código atual em [`src/main/java/com/mod/coffeecraft/`](../../src/main/java/com/mod/coffeecraft/). Adote novos pacotes conforme suas funcionalidades entrarem no mod.

```text
com.mod.coffeecraft
├── CoffeeCraft.java
├── client/
│   ├── brewing/
│   ├── grinding/
│   └── roasting/
├── registry/
└── coffee/
    ├── cultivation/
    ├── grinding/
    ├── roasting/
    ├── brewing/
    │   └── BrewingGameTests.java
    ├── espresso/
    └── drink/
```

- Coloque classes que mudam juntas na mesma funcionalidade. Por exemplo, `RoasterBlock` e `RoasterBlockEntity` ficam em `coffee.roasting`.
- Use `registry` para declarações de conteúdo. Divida as declarações por tipo de registro quando derem origem a classes próprias.
- Coloque telas, renderizadores e registros exclusivos do cliente em `client`. Se houver várias classes visuais para uma mecânica, agrupe-as em um subpacote, como `client.roasting`. Um menu compartilhado entre cliente e servidor fica com a estação que ele opera.
- Coloque provedores de geração em `datagen`. Mantenha o código que usa o recurso na funcionalidade correspondente. Crie subpacotes quando o número de classes justificar uma divisão.
- Use nomes de pacotes em minúsculas e nomes de classes em `PascalCase`. Use termos de domínio em inglês, como `RoasterBlock` e `CoffeeLeavesBlock`, e nomes de registro em `snake_case`, como `coffeecraft:roaster`.

## Recursos de cliente e dados de jogo

Tanto `src/main/resources/` quanto `src/generated/resources/` usam as raízes `assets/coffeecraft/` e `data/coffeecraft/`. Mantenha cada caminho relativo em uma única origem. Para um arquivo gerado, altere o provedor e execute o datagen. [NeoForge 1.21.1 — Resources](https://docs.neoforged.net/docs/1.21.1/resources/)

| Caminho relativo à raiz de recursos | Conteúdo esperado |
| --- | --- |
| `assets/coffeecraft/lang/` | `en_us.json`, `pt_br.json` e demais traduções. |
| `assets/coffeecraft/blockstates/` | Um arquivo por bloco, no caminho do ID registrado. |
| `assets/coffeecraft/models/item/` | Modelos de inventário no caminho do ID registrado. |
| `assets/coffeecraft/models/block/` | Modelos de bloco e peças do renderizador, agrupados por família. |
| `assets/coffeecraft/textures/` | Texturas agrupadas por família dentro de `block/` e `item/`. |
| `assets/coffeecraft/sounds.json` e `assets/coffeecraft/sounds/` | Declarações de sons e respectivos arquivos de áudio. |
| `data/coffeecraft/recipe/` | Receitas do mod. |
| `data/coffeecraft/loot_table/` | Tabelas de loot, com subpastas como `blocks/`. |
| `data/coffeecraft/tags/item/` e `tags/block/` | Grupos de itens e de blocos. |
| `data/coffeecraft/advancement/` | Avanços, como a pista para o ritual. |
| `data/coffeecraft/dimension/` e `dimension_type/` | Definições da dimensão e do tipo de dimensão. |
| `data/coffeecraft/worldgen/` | Biomas, vegetação e configurações de geração do mundo. |
| `data/coffeecraft/neoforge/biome_modifier/` | Inclusão de features em biomas. |
| `data/coffeecraft/loot_modifiers/` e `data/neoforge/loot_modifiers/` | Modificadores de loot do mod e sua lista global. |
| `data/coffeecraft/structure/` | Estruturas NBT, incluindo o cenário dos [GameTests](../development/testing.md). |
| `data/minecraft/tags/` | Inclusão de conteúdo do mod em tags vanilla. |

### Convenção para recursos de cliente

- Use caminhos em inglês, em minúsculas e em `snake_case`. Preserve os caminhos calculados pelo jogo a partir do ID. Por exemplo, `coffeecraft:pour_over` tem seus pontos de entrada em `blockstates/pour_over.json` e `models/item/pour_over.json`. As traduções ficam nos arquivos do idioma em `lang/`, e os eventos de áudio são declarados em `sounds.json`.
- Agrupe modelos de bloco, texturas e arquivos de áudio pelo conteúdo a que pertencem. As famílias atuais são `brewing` (coador, chaleiras, máquina de expresso, xícaras e sons de preparo), `grinding` (moedores e pó), `cultivation` (folhas, muda e fruto), `coffee_wood` (madeira e peças de construção) e `processing` (grãos verde e torrado). Reutilize a família nos diferentes tipos de recurso e mantenha uma textura compartilhada no grupo que a define. Crie subpastas para conjuntos com várias variantes, como `coffee_wood/door/`, `coffee_wood/fence/` e `coffee_wood/trapdoor/`.
- Use o nome do conteúdo seguido do estado ou da peça, como `pour_over_3.json` e `electric_grinder_rotor.json`. Mantenha arquivos de metadados com o recurso correspondente, como `pour_over_drip.png` e `pour_over_drip.png.mcmeta`.
- Ao mover um arquivo, atualize as referências em blockstates, modelos (incluindo `parent` e texturas), `sounds.json` e registros no código cliente. Por exemplo, `coffeecraft:block/brewing/pour_over_0` resolve para `models/block/brewing/pour_over_0.json` quando usado como modelo. A mesma forma, quando usada como textura, resolve dentro de `textures/`, com extensão `.png`. Resource packs que sobrescrevem arquivos movidos precisam adotar os novos caminhos. [NeoForge 1.21.1 — Resource Locations](https://docs.neoforged.net/docs/1.21.1/misc/resourcelocation/)
- Na revisão, confira se todos os caminhos alterados resolvem dentro do pacote. No cliente, recarregue os recursos com `F3 + T`, confira o log e verifique os estados afetados no mundo, os ícones no inventário, as animações e os sons aplicáveis. [Testes](../development/testing.md)

### Exemplo de localização do torrador

Para `coffeecraft:roaster`, a lógica fica em `coffee.roasting`, com o ID declarado nos registros. Os caminhos dos recursos acompanham esse ID. A origem manual ou gerada depende de como cada arquivo é produzido.

```text
assets/coffeecraft/blockstates/roaster.json
assets/coffeecraft/models/block/processing/roaster.json
assets/coffeecraft/models/item/roaster.json
assets/coffeecraft/models/block/processing/roaster_medium.json
data/coffeecraft/recipe/roaster.json
data/coffeecraft/loot_table/blocks/roaster.json
```

O nome que aparece no jogo fica sob a chave `block.coffeecraft.roaster` nos arquivos de idioma. Uma futura receita de processamento de grãos tem seu próprio ID e arquivo, enquanto `recipe/roaster.json` identifica a fabricação do bloco.
