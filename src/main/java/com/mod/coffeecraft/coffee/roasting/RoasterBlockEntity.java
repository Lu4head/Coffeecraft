package com.mod.coffeecraft.coffee.roasting;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoasterBlockEntity extends BlockEntity implements MenuProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger(RoasterBlockEntity.class);
    private static final boolean DEBUG = Boolean.getBoolean("coffeecraft.debug");
    static final int CAPACITY = 16;

    private final SimpleContainer inventory = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            if (getItem(0).isEmpty()) activeTicks = 0;
            updateIndicator();
            RoasterBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(RoasterBlockEntity.this, player);
        }
    };
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? activeTicks : heat;
        }

        @Override
        public void set(int index, int value) {
            // The server owns the timers. The client menu receives its own copy.
        }

        @Override
        public int getCount() {
            return 2;
        }
    };
    private int activeTicks;
    private int heat;

    public RoasterBlockEntity(BlockPos pos, BlockState state) {
        super(ModRoaster.TYPE.get(), pos, state);
    }

    static int fuelTicks(ItemStack stack) {
        if (stack.is(Items.STICK)) return 100;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        return 0;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public RoasterMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new RoasterMenu(id, playerInventory, inventory, data);
    }

    static void tick(Level level, BlockPos pos, BlockState state, RoasterBlockEntity roaster) {
        if (roaster.inventory.getItem(0).isEmpty() || roaster.activeTicks >= RoastStage.TERMINAL_TICK) return;
        if (roaster.heat == 0) {
            int duration = fuelTicks(roaster.inventory.getItem(1));
            if (duration == 0) return;
            roaster.heat = duration;
            roaster.inventory.removeItem(1, 1);
        }
        roaster.heat--;
        RoastStage previous = roaster.stage();
        roaster.activeTicks++;
        if (previous != roaster.stage()) roaster.updateBeans();
        roaster.setChanged();
    }

    private RoastStage stage() {
        return inventory.getItem(0).isEmpty() ? RoastStage.EMPTY : RoastStage.of(activeTicks);
    }

    private void updateIndicator() {
        RoastStage stage = stage();
        BlockState state = getBlockState();
        if (level != null && state.getValue(RoasterBlock.STAGE) != stage) {
            if (DEBUG && LOGGER.isDebugEnabled()) {
                LOGGER.debug("Roaster at {} entered {} with {} beans after {} active ticks",
                        worldPosition, stage, inventory.getItem(0).getCount(), activeTicks);
            }
            level.setBlock(worldPosition, state.setValue(RoasterBlock.STAGE, stage), Block.UPDATE_CLIENTS);
        }
    }

    private void updateBeans() {
        int count = inventory.getItem(0).getCount();
        RoastStage stage = stage();
        if (stage == RoastStage.BURNT) {
            inventory.setItem(0, new ItemStack(ModRoaster.BURNT_BEAN.get(), count));
        } else if (stage.profile != null) {
            ItemStack roasted = new ItemStack(ModCoffee.ROASTED_BEAN.get(), count);
            roasted.set(ModRoaster.ROAST_PROFILE, stage.profile);
            inventory.setItem(0, roasted);
        }
    }

    void dropContents(Level level) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            Block.popResource(level, worldPosition, inventory.removeItemNoUpdate(slot));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("beans", inventory.getItem(0).saveOptional(registries));
        tag.put("fuel", inventory.getItem(1).saveOptional(registries));
        tag.putInt("active_ticks", activeTicks);
        tag.putInt("heat", heat);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.setItem(0, ItemStack.parseOptional(registries, tag.getCompound("beans")));
        inventory.setItem(1, ItemStack.parseOptional(registries, tag.getCompound("fuel")));
        activeTicks = inventory.getItem(0).isEmpty() ? 0 : Mth.clamp(tag.getInt("active_ticks"), 0, RoastStage.TERMINAL_TICK);
        heat = Math.max(0, tag.getInt("heat"));
        updateBeans();
    }
}
