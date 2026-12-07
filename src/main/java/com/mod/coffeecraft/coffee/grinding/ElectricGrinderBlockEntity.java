package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.registry.ModGrinders;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

// Moedor elétrico: com sinal de redstone e grãos, mói sozinho.
public class ElectricGrinderBlockEntity extends GrinderBlockEntity {
    // BALANCEAMENTO: ticks por grão (20 = 1 segundo)
    private static final int GRIND_TICKS = 20;

    public ElectricGrinderBlockEntity(BlockPos pos, BlockState state) {
        super(ModGrinders.ELECTRIC_TYPE.get(), pos, state, 64); // cabem 64 grãos
    }

    @Override
    public void serverTick(BlockState state) {
        if (level == null) {
            return;
        }
        boolean run = beans() > 0 && level.hasNeighborSignal(worldPosition);
        if (state.getValue(GrinderBlock.ACTIVE) != run) {
            level.setBlock(worldPosition, state.setValue(GrinderBlock.ACTIVE, run), Block.UPDATE_CLIENTS);
        }
        if (!run) {
            if (beans() == 0 && progress != 0) {
                progress = 0;
                setChanged();
            }
            return;
        }
        if (progress == 0) {
            level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3F, 1.8F);
        }
        if (++progress >= GRIND_TICKS) {
            progress = 0;
            grindOne(level.getBlockState(worldPosition));
        }
        setChanged();
    }
}
