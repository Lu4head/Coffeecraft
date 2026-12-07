package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.brewing.PourOverBlock;
import com.mod.coffeecraft.coffee.drink.CoffeeCupItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCoffee {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    public static final DeferredBlock<PourOverBlock> POUR_OVER = BLOCKS.register("pour_over", () -> new PourOverBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK)));
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);
    public static final DeferredItem<BlockItem> POUR_OVER_ITEM = ITEMS.registerSimpleBlockItem(POUR_OVER);
    public static final DeferredItem<Item> CHERRY = ITEMS.registerSimpleItem("coffee_cherry");
    public static final DeferredItem<Item> FRESH_BEAN = ITEMS.registerSimpleItem("fresh_coffee_bean");
    public static final DeferredItem<Item> GREEN_BEAN = ITEMS.registerSimpleItem("green_coffee_bean");
    public static final DeferredItem<Item> ROASTED_BEAN = ITEMS.registerSimpleItem("roasted_coffee_bean");
    public static final DeferredItem<Item> GROUND_COFFEE = ITEMS.registerSimpleItem("ground_coffee");
    public static final DeferredItem<Item> COFFEE_FILTER = ITEMS.registerSimpleItem("coffee_filter");
    public static final DeferredItem<Item> EMPTY_CUP = ITEMS.registerSimpleItem("empty_cup", new Item.Properties().stacksTo(16));
    public static final DeferredItem<CoffeeCupItem> COFFEE_CUP = ITEMS.register("coffee_cup", () -> new CoffeeCupItem(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build())));
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CoffeeCraft.MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.coffeecraft")).icon(() -> COFFEE_CUP.get().getDefaultInstance()).displayItems((parameters, output) -> {
        output.accept(CHERRY.get());
        output.accept(FRESH_BEAN.get());
        output.accept(GREEN_BEAN.get());
        output.accept(ROASTED_BEAN.get());
        output.accept(GROUND_COFFEE.get());
        output.accept(COFFEE_FILTER.get());
        output.accept(POUR_OVER_ITEM.get());
        output.accept(EMPTY_CUP.get());
        output.accept(COFFEE_CUP.get());
    }).build());

    private ModCoffee() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
