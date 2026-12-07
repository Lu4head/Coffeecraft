package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.registry.ModGrinders;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// Moedor manual: cada clique é uma volta da manivela e rende 1 pó.
public class ManualGrinderBlockEntity extends GrinderBlockEntity {
    // 20 = 1 segundo. A animação da manivela foi feita para 1 segundo.
    private static final int TURN_TICKS = 20;

    public ManualGrinderBlockEntity(BlockPos pos, BlockState state) {
        super(ModGrinders.MANUAL_TYPE.get(), pos, state, 8); // cabem 8 grãos
    }

    public void turn(BlockState state) {
        if (level == null || state.getValue(GrinderBlock.ACTIVE)) {
            return; // ainda girando
        }
        progress = 0;
        setChanged();
        level.setBlock(worldPosition, state.setValue(GrinderBlock.ACTIVE, true), Block.UPDATE_CLIENTS);
        level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5F, 1.3F);
    }

    @Override
    public void serverTick(BlockState state) {
        if (level == null || !state.getValue(GrinderBlock.ACTIVE)) {
            return;
        }
        setChanged();
        if (++progress < TURN_TICKS) {
            return;
        }
        progress = 0;
        grindOne(state);
        // grindOne pode ter mudado o estado (acabaram os grãos), então lê de novo
        level.setBlock(worldPosition,
                level.getBlockState(worldPosition).setValue(GrinderBlock.ACTIVE, false), Block.UPDATE_CLIENTS);
    }
}
