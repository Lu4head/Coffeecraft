package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.registry.ModKettle;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

// Chaleira vazia: clique na água para encher (como o frasco de vidro).
public class KettleItem extends BlockItem {

    public KettleItem(Block block, Properties properties) {
        super(block, properties);
    }

    // Posição da água para onde o jogador está olhando (ou null)
    private static BlockPos water(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            return hit.getBlockPos();
        }
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // olhando para água: não coloca no chão, deixa o "use" encher
        if (context.getPlayer() != null && water(context.getLevel(), context.getPlayer()) != null) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockPos pos = water(level, player);
        if (pos == null || !level.mayInteract(player, pos)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 0.8F);
        ItemStack full = ItemUtils.createFilledResult(stack, player, new ItemStack(ModKettle.WATER_ITEM.get()));
        return InteractionResultHolder.consume(full);
    }
}
