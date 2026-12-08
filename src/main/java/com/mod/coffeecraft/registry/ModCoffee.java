package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.brewing.PourOverBlock;
import com.mod.coffeecraft.coffee.brewing.PourOverBlockEntity;
import com.mod.coffeecraft.coffee.drink.CoffeeCupItem;
import com.mod.coffeecraft.coffee.drink.DrinkPortion;
import com.mod.coffeecraft.coffee.drink.VesselItem;
import com.mod.coffeecraft.coffee.grinding.GroundCoffeeItem;
import com.mod.coffeecraft.coffee.roasting.RoastedBeanItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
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
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CoffeeCraft.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PourOverBlockEntity>> POUR_OVER_TYPE =
            TYPES.register("pour_over", () -> BlockEntityType.Builder.of(PourOverBlockEntity::new, POUR_OVER.get()).build(null));
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);
    public static final DeferredItem<BlockItem> POUR_OVER_ITEM = ITEMS.registerSimpleBlockItem(POUR_OVER);
    public static final DeferredItem<Item> CHERRY = ITEMS.registerSimpleItem("coffee_cherry");
    public static final DeferredItem<Item> FRESH_BEAN = ITEMS.registerSimpleItem("fresh_coffee_bean");
    public static final DeferredItem<Item> GREEN_BEAN = ITEMS.registerSimpleItem("green_coffee_bean");
    public static final DeferredItem<Item> ROASTED_BEAN = ITEMS.register("roasted_coffee_bean",
            () -> new RoastedBeanItem(new Item.Properties()));
    public static final DeferredItem<Item> GROUND_COFFEE = ITEMS.register("ground_coffee", () -> new GroundCoffeeItem(new Item.Properties()));
    public static final DeferredItem<Item> COFFEE_FILTER = ITEMS.registerSimpleItem("coffee_filter");
    public static final DeferredItem<VesselItem> EMPTY_CUP = emptyVessel("empty_cup", 1);
    public static final DeferredItem<CoffeeCupItem> COFFEE_CUP = filledVessel("coffee_cup", EMPTY_CUP, 1);
    public static final DeferredItem<VesselItem> EMPTY_GLASS = emptyVessel("empty_glass", 2);
    public static final DeferredItem<CoffeeCupItem> COFFEE_GLASS = filledVessel("coffee_glass", EMPTY_GLASS, 2);
    public static final DeferredItem<VesselItem> EMPTY_MUG = emptyVessel("empty_mug", 3);
    public static final DeferredItem<CoffeeCupItem> COFFEE_MUG = filledVessel("coffee_mug", EMPTY_MUG, 3);
    public static final DeferredItem<VesselItem> EMPTY_TUMBLER = emptyVessel("empty_tumbler", 4);
    public static final DeferredItem<CoffeeCupItem> COFFEE_TUMBLER = filledVessel("coffee_tumbler", EMPTY_TUMBLER, 4);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CoffeeCraft.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DrinkPortion>> DRINK =
            COMPONENTS.register("drink", () -> DataComponentType.<DrinkPortion>builder().persistent(DrinkPortion.CODEC).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> STAMP =
            COMPONENTS.register("stamp", () -> DataComponentType.<ResourceLocation>builder().persistent(ResourceLocation.CODEC).build());
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CoffeeCraft.MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.coffeecraft")).icon(() -> COFFEE_CUP.get().getDefaultInstance()).displayItems((parameters, output) -> {
        output.accept(CHERRY.get());
        output.accept(FRESH_BEAN.get());
        output.accept(GREEN_BEAN.get());
        output.accept(ROASTED_BEAN.get());
        output.accept(ModRoaster.BURNT_BEAN.get());
        output.accept(ModRoaster.ROASTER_ITEM.get());
        output.accept(GROUND_COFFEE.get());
        output.accept(COFFEE_FILTER.get());
        output.accept(POUR_OVER_ITEM.get());
        output.accept(EMPTY_CUP.get());
        output.accept(COFFEE_CUP.get());
        output.accept(EMPTY_GLASS.get());
        output.accept(COFFEE_GLASS.get());
        output.accept(EMPTY_MUG.get());
        output.accept(COFFEE_MUG.get());
        output.accept(EMPTY_TUMBLER.get());
        output.accept(COFFEE_TUMBLER.get());
    }).build());

    private static DeferredItem<VesselItem> emptyVessel(String id, int capacity) {
        return ITEMS.register(id, () -> new VesselItem(new Item.Properties().stacksTo(16), capacity));
    }

    private static DeferredItem<CoffeeCupItem> filledVessel(String id, DeferredItem<VesselItem> empty, int capacity) {
        return ITEMS.register(id, () -> new CoffeeCupItem(new Item.Properties().stacksTo(1).food(
                new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build()), capacity, empty));
    }

    private ModCoffee() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        TYPES.register(modBus);
        COMPONENTS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
