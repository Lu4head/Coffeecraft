package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

// O que os dois moedores têm em comum: guardar grãos, soltar o pó e animar.
public abstract class GrinderBlockEntity extends BlockEntity {
    private final ItemStackHandler inventory;
    protected int progress;
    private GrindSetting setting = GrindSetting.MEDIUM;
    private long clientAnimationStart = Long.MIN_VALUE;

    @Override
    public void setBlockState(BlockState state) {
        boolean active = state.getValue(GrinderBlock.ACTIVE);
        if (active != getBlockState().getValue(GrinderBlock.ACTIVE)) {
            clientAnimationStart = active && level != null ? level.getGameTime() : Long.MIN_VALUE;
        }
        super.setBlockState(state);
    }

    public float getAnimationTicks(long gameTime, float partialTick) {
        if (clientAnimationStart == Long.MIN_VALUE) {
            clientAnimationStart = gameTime;
        }
        return gameTime - clientAnimationStart + partialTick;
    }

    protected GrinderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                 int capacity) {
        super(type, pos, state);
        this.inventory = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(ModCoffee.ROASTED_BEAN.get());
            }

            @Override
            public int getSlotLimit(int slot) {
                return capacity;
            }

            @Override
            protected void onContentsChanged(int slot) {
                beansChanged();
            }
        };
    }

    public abstract void serverTick(BlockState state);

    public GrindSetting setting() {
        return setting;
    }

    public void cycleSetting() {
        if (beans() == 0) {
            setting = setting.next();
            setChanged();
        }
    }

    public int beans() {
        return inventory.getStackInSlot(0).getCount();
    }

    private void beansChanged() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = level.getBlockState(worldPosition);
            boolean loaded = beans() > 0;
            if (state.hasProperty(GrinderBlock.LOADED) && state.getValue(GrinderBlock.LOADED) != loaded) {
                level.setBlock(worldPosition, state.setValue(GrinderBlock.LOADED, loaded), Block.UPDATE_CLIENTS);
            }
        }
    }

    public void addBeans(ItemStack held, Player player) {
        ItemStack rest = inventory.insertItem(0, held.copy(), false);
        if (!player.hasInfiniteMaterials()) {
            held.shrink(held.getCount() - rest.getCount());
        }
    }

    public void returnBeans(Player player) {
        ItemStack stack = inventory.extractItem(0, 64, false);
        if (!stack.isEmpty()) {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    public void dropBeans() {
        if (level != null && beans() > 0) {
            Block.popResource(level, worldPosition, inventory.getStackInSlot(0).copy());
        }
    }

    // Gasta 1 grão e solta 1 pó: no baú/funil de baixo, se houver; senão, na frente.
    protected void grindOne(BlockState state) {
        if (level == null) {
            return;
        }
        ItemStack bean = inventory.extractItem(0, 1, false);
        if (bean.isEmpty()) {
            return;
        }
        ItemStack ground = new ItemStack(ModCoffee.GROUND_COFFEE.get());
        ground.copyFrom(bean, ModRoaster.ROAST_PROFILE.get());
        ground.set(ModGrinders.GRIND_SETTING, setting);
        IItemHandler below = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP);
        if (below != null) {
            ground = ItemHandlerHelper.insertItem(below, ground, false);
        }
        if (!ground.isEmpty()) {
            Block.popResourceFromFace(level, worldPosition, state.getValue(GrinderBlock.FACING), ground);
        }
    }

    // Por fora só dá para colocar grãos, nunca tirar
    public IItemHandler insertOnly() {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return 1;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return inventory.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return inventory.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return inventory.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return inventory.isItemValid(slot, stack);
            }
        };
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("beans", inventory.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putString("grind_setting", setting.getSerializedName());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("beans"));
        progress = tag.getInt("progress");
        setting = GrindSetting.CODEC.byName(tag.getString("grind_setting"), GrindSetting.MEDIUM);
    }
}
