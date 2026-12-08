package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.roasting.RoastProfile;
import com.mod.coffeecraft.coffee.roasting.RoasterBlock;
import com.mod.coffeecraft.coffee.roasting.RoasterBlockEntity;
import com.mod.coffeecraft.coffee.roasting.RoasterMenu;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRoaster {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CoffeeCraft.MODID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CoffeeCraft.MODID);

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CoffeeCraft.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<RoasterMenu>> MENU = MENUS.register("roaster",
            () -> new MenuType<>(RoasterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredBlock<RoasterBlock> ROASTER = BLOCKS.register("roaster",
            () -> new RoasterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F)));
    public static final DeferredItem<BlockItem> ROASTER_ITEM = ITEMS.registerSimpleBlockItem(ROASTER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RoasterBlockEntity>> TYPE = TYPES.register("roaster",
            () -> BlockEntityType.Builder.of(RoasterBlockEntity::new, ROASTER.get()).build(null));
    public static final DeferredItem<Item> BURNT_BEAN = ITEMS.registerSimpleItem("burnt_coffee_bean");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RoastProfile>> ROAST_PROFILE =
            COMPONENTS.register("roast_profile", () -> DataComponentType.<RoastProfile>builder()
                    .persistent(RoastProfile.CODEC).build());

    private ModRoaster() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        MENUS.register(bus);
        COMPONENTS.register(bus);
    }
}
