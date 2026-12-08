package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.espresso.EspressoMachineBlock;
import com.mod.coffeecraft.coffee.espresso.EspressoMachineBlockEntity;
import com.mod.coffeecraft.coffee.espresso.PortafilterItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEspresso {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoffeeCraft.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoffeeCraft.MODID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CoffeeCraft.MODID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CoffeeCraft.MODID);

    public static final DeferredBlock<EspressoMachineBlock> MACHINE = BLOCKS.register("espresso_machine",
            () -> new EspressoMachineBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                    .noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<BlockItem> MACHINE_ITEM =
            ITEMS.registerSimpleBlockItem(MACHINE);
    public static final DeferredItem<PortafilterItem> PORTAFILTER =
            ITEMS.register("portafilter", () -> new PortafilterItem(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FILTER_GROUNDS =
            COMPONENTS.register("filter_grounds", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC).build());
    public static final DeferredItem<Item> REGULATOR =
            ITEMS.registerSimpleItem("pressure_regulator");
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EspressoMachineBlockEntity>> TYPE =
            TYPES.register("espresso_machine", () -> BlockEntityType.Builder.of(EspressoMachineBlockEntity::new, MACHINE.get()).build(null));

    private ModEspresso() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        COMPONENTS.register(bus);
        bus.addListener(ModEspresso::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCoffee.TAB.getKey()) {
            event.accept(MACHINE_ITEM.get());
            event.accept(PORTAFILTER.get());
            event.accept(REGULATOR.get());
        }
    }
}
