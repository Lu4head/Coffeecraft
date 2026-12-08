package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.registry.ModCoffee;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PourOverBlockEntity extends BlockEntity {
    private ItemStack cup = ItemStack.EMPTY;
    private ItemStack grounds = ItemStack.EMPTY;

    public PourOverBlockEntity(BlockPos pos, BlockState state) {
        super(ModCoffee.POUR_OVER_TYPE.get(), pos, state);
    }

    void reserveCup(ItemStack stack) {
        cup = stack.copyWithCount(1);
        setChanged();
    }

    ItemStack takeCup() {
        ItemStack saved = cup;
        cup = ItemStack.EMPTY;
        setChanged();
        return saved.isEmpty() ? new ItemStack(ModCoffee.EMPTY_CUP.get()) : saved;
    }

    void reserve(ItemStack stack) {
        grounds = stack.copyWithCount(1);
        setChanged();
    }

    ItemStack takeGrounds() {
        ItemStack saved = grounds;
        grounds = ItemStack.EMPTY;
        setChanged();
        return saved;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!cup.isEmpty()) {
            tag.put("cup", cup.save(registries));
        }
        if (!grounds.isEmpty()) {
            tag.put("grounds", grounds.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cup = ItemStack.parseOptional(registries, tag.getCompound("cup"));
        grounds = ItemStack.parseOptional(registries, tag.getCompound("grounds"));
    }
}
