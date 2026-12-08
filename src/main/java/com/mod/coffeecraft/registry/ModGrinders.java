package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.grinding.ElectricGrinderBlockEntity;
import com.mod.coffeecraft.coffee.grinding.GrindSetting;
import com.mod.coffeecraft.coffee.grinding.GrinderBlock;
import com.mod.coffeecraft.coffee.grinding.ManualGrinderBlockEntity;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// Moedor manual e moedor elétrico.
public class ModGrinders {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);
    public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CoffeeCraft.MODID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CoffeeCraft.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GrindSetting>> GRIND_SETTING =
            COMPONENTS.register("grind_setting", () -> DataComponentType.<GrindSetting>builder()
                    .persistent(GrindSetting.CODEC).build());

    // o manual mantém o nome do moedor antigo, então a receita continua valendo
    public static final DeferredBlock<GrinderBlock> MANUAL = BLOCKS.register("coffee_grinder", () -> new GrinderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion(), false));
    public static final DeferredBlock<GrinderBlock> ELECTRIC = BLOCKS.register("electric_grinder", () -> new GrinderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion(), true));

    public static final DeferredItem<BlockItem> MANUAL_ITEM = ITEMS.registerSimpleBlockItem(MANUAL);
    public static final DeferredItem<BlockItem> ELECTRIC_ITEM = ITEMS.registerSimpleBlockItem(ELECTRIC);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ManualGrinderBlockEntity>> MANUAL_TYPE = TYPES.register("coffee_grinder", () -> BlockEntityType.Builder.of(ManualGrinderBlockEntity::new, MANUAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricGrinderBlockEntity>> ELECTRIC_TYPE = TYPES.register("electric_grinder", () -> BlockEntityType.Builder.of(ElectricGrinderBlockEntity::new, ELECTRIC.get()).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TYPES.register(modEventBus);
        COMPONENTS.register(modEventBus);
        modEventBus.addListener(ModGrinders::addToTab);
        modEventBus.addListener(ModGrinders::capabilities);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCoffee.TAB.getKey()) {
            event.accept(MANUAL_ITEM.get());
            event.accept(ELECTRIC_ITEM.get());
        }
    }

    // Deixa funis (e outros mods) colocarem grãos no moedor elétrico
    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ELECTRIC_TYPE.get(), (grinder, side) -> grinder.insertOnly());
    }
}
