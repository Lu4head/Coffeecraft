package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.brewing.KettleBlock;
import com.mod.coffeecraft.coffee.brewing.KettleItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// Chaleira em três versões: vazia, com água fria e com água quente (que não esfria).
public class ModKettle {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);

    public static final DeferredBlock<KettleBlock> EMPTY = BLOCKS.register("kettle", () -> new KettleBlock(properties()));
    public static final DeferredBlock<KettleBlock> WATER = BLOCKS.register("kettle_water", () -> new KettleBlock(properties()));
    public static final DeferredBlock<KettleBlock> HOT = BLOCKS.register("kettle_hot", () -> new KettleBlock(properties()));

    public static final DeferredItem<KettleItem> EMPTY_ITEM = ITEMS.register("kettle", () -> new KettleItem(EMPTY.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> WATER_ITEM = ITEMS.register("kettle_water", () -> new BlockItem(WATER.get(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> HOT_ITEM = ITEMS.register("kettle_hot", () -> new BlockItem(HOT.get(), new Item.Properties().stacksTo(1)));

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ModKettle::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCoffee.TAB.getKey()) {
            event.accept(EMPTY_ITEM.get());
            event.accept(WATER_ITEM.get());
            event.accept(HOT_ITEM.get());
        }
    }
}
