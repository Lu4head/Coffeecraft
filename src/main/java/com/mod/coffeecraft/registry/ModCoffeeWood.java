package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.cultivation.CoffeeLeavesBlock;
import com.mod.coffeecraft.coffee.cultivation.CoffeeLogBlock;
import com.mod.coffeecraft.coffee.cultivation.CoffeePlanksBlock;
import com.mod.coffeecraft.coffee.cultivation.WoodPieces;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;

// Cafeeiro: árvore, broto e todos os blocos da madeira.
public class ModCoffeeWood {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);

    // O formato da árvore fica em data/coffeecraft/worldgen/configured_feature/coffee_tree.json
    public static final ResourceKey<ConfiguredFeature<?, ?>> COFFEE_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "coffee_tree"));
    // ---------- árvore
    public static final DeferredBlock<CoffeeLeavesBlock> LEAVES = BLOCKS.register("coffee_leaves", () -> new CoffeeLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    public static final DeferredBlock<SaplingBlock> SAPLING = BLOCKS.register("coffee_sapling", () -> new SaplingBlock(ModCoffeeWood.GROWER, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    // ---------- troncos (o machado descasca)
    public static final DeferredBlock<CoffeeLogBlock> STRIPPED_LOG = BLOCKS.register("stripped_coffee_log", () -> new CoffeeLogBlock(copy(Blocks.STRIPPED_OAK_LOG), null));
    public static final DeferredBlock<CoffeeLogBlock> STRIPPED_WOOD = BLOCKS.register("stripped_coffee_wood", () -> new CoffeeLogBlock(copy(Blocks.STRIPPED_OAK_WOOD), null));
    public static final DeferredBlock<CoffeeLogBlock> LOG = BLOCKS.register("coffee_log", () -> new CoffeeLogBlock(copy(Blocks.OAK_LOG), STRIPPED_LOG));
    public static final DeferredBlock<CoffeeLogBlock> WOOD = BLOCKS.register("coffee_wood", () -> new CoffeeLogBlock(copy(Blocks.OAK_WOOD), STRIPPED_WOOD));
    // ---------- tábuas e peças (sons e comportamento do carvalho)
    public static final DeferredBlock<CoffeePlanksBlock> PLANKS = BLOCKS.register("coffee_planks", () -> new CoffeePlanksBlock(copy(Blocks.OAK_PLANKS)));
    public static final DeferredBlock<WoodPieces.Stairs> STAIRS = BLOCKS.register("coffee_stairs", () -> new WoodPieces.Stairs(PLANKS.get().defaultBlockState(), copy(Blocks.OAK_STAIRS)));
    public static final DeferredBlock<WoodPieces.Slab> SLAB = BLOCKS.register("coffee_slab", () -> new WoodPieces.Slab(copy(Blocks.OAK_SLAB)));
    public static final DeferredBlock<WoodPieces.Fence> FENCE = BLOCKS.register("coffee_fence", () -> new WoodPieces.Fence(copy(Blocks.OAK_FENCE)));
    public static final DeferredBlock<WoodPieces.Gate> FENCE_GATE = BLOCKS.register("coffee_fence_gate", () -> new WoodPieces.Gate(WoodType.OAK, copy(Blocks.OAK_FENCE_GATE)));
    public static final DeferredBlock<DoorBlock> DOOR = BLOCKS.register("coffee_door", () -> new DoorBlock(BlockSetType.OAK, copy(Blocks.OAK_DOOR)));
    public static final DeferredBlock<TrapDoorBlock> TRAPDOOR = BLOCKS.register("coffee_trapdoor", () -> new TrapDoorBlock(BlockSetType.OAK, copy(Blocks.OAK_TRAPDOOR)));
    public static final DeferredBlock<ButtonBlock> BUTTON = BLOCKS.register("coffee_button", () -> new ButtonBlock(BlockSetType.OAK, 30, copy(Blocks.OAK_BUTTON)));
    public static final DeferredBlock<PressurePlateBlock> PRESSURE_PLATE = BLOCKS.register("coffee_pressure_plate", () -> new PressurePlateBlock(BlockSetType.OAK, copy(Blocks.OAK_PRESSURE_PLATE)));
    private static final TreeGrower GROWER = new TreeGrower("coffeecraft_coffee", Optional.empty(), Optional.of(COFFEE_TREE), Optional.empty());
    // ---------- itens, na ordem em que aparecem na aba
    private static final List<DeferredItem<? extends Item>> TAB_ITEMS = List.of(ITEMS.registerSimpleBlockItem(LOG), ITEMS.registerSimpleBlockItem(STRIPPED_LOG), ITEMS.registerSimpleBlockItem(WOOD), ITEMS.registerSimpleBlockItem(STRIPPED_WOOD), ITEMS.registerSimpleBlockItem(PLANKS), ITEMS.registerSimpleBlockItem(STAIRS), ITEMS.registerSimpleBlockItem(SLAB), ITEMS.registerSimpleBlockItem(FENCE), ITEMS.registerSimpleBlockItem(FENCE_GATE), ITEMS.register("coffee_door", () -> new DoubleHighBlockItem(DOOR.get(), new Item.Properties())), ITEMS.registerSimpleBlockItem(TRAPDOOR), ITEMS.registerSimpleBlockItem(BUTTON), ITEMS.registerSimpleBlockItem(PRESSURE_PLATE), ITEMS.registerSimpleBlockItem(LEAVES), ITEMS.registerSimpleBlockItem(SAPLING));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModCoffeeWood::addToTab);
    }

    private static BlockBehaviour.Properties copy(Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCoffee.TAB.getKey()) {
            TAB_ITEMS.forEach(item -> event.accept(item.get()));
        }
    }
}
