package com.mod.coffeecraft.coffee.espresso;

import com.mod.coffeecraft.registry.ModEspresso;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.coffee.drink.VesselItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class EspressoMachineBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 15, 15);

    public EspressoMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public EspressoMachineBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EspressoMachineBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModEspresso.TYPE.get()) {
            return null;
        }
        return (world, pos, current, entity) -> ((EspressoMachineBlockEntity) entity).tick();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!stack.is(ModEspresso.REGULATOR.get()) && !stack.is(ModEspresso.PORTAFILTER.get())
                && !stack.is(ModKettle.EMPTY_ITEM.get()) && !stack.is(ModKettle.WATER_ITEM.get())
                && !(stack.getItem() instanceof VesselItem)) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EspressoMachineBlockEntity machine) {
            tell(player, machine, machine.useItem(stack, player, hand));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EspressoMachineBlockEntity machine) {
            tell(player, machine, machine.useEmptyHand(player));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void tell(Player player, EspressoMachineBlockEntity machine, String message) {
        if (message.equals("started")) {
            player.displayClientMessage(Component.empty(), true);
        } else if (!message.equals(machine.resultMessage())) {
            player.displayClientMessage(Component.translatable("message.coffeecraft.espresso." + message), true);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !replacement.is(this)
                && level.getBlockEntity(pos) instanceof EspressoMachineBlockEntity machine) {
            machine.dropContents(level);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
