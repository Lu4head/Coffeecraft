package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// Os dois moedores. "electric" diz qual é qual.
public class GrinderBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<GrinderBlock> CODEC = simpleCodec(p -> new GrinderBlock(p, false));
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active"); // moendo agora
    public static final BooleanProperty LOADED = BooleanProperty.create("loaded"); // tem grãos

    private static final VoxelShape SHAPE_MANUAL = Block.box(4, 0, 4, 12, 14, 12);
    private static final VoxelShape SHAPE_ELECTRIC = Block.box(3, 0, 3, 13, 16, 13);

    private final boolean electric;

    public GrinderBlock(Properties properties, boolean electric) {
        super(properties);
        this.electric = electric;
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false).setValue(LOADED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ACTIVE, LOADED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return electric ? new ElectricGrinderBlockEntity(pos, state) : new ManualGrinderBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (world, pos, current, entity) -> {
            if (entity instanceof GrinderBlockEntity grinder) {
                grinder.serverTick(current);
            }
        };
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return electric ? SHAPE_ELECTRIC : SHAPE_MANUAL;
    }

    // Botão direito com grãos torrados: coloca no moedor
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModCoffee.ROASTED_BEAN.get())
                || !(level.getBlockEntity(pos) instanceof GrinderBlockEntity grinder)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            grinder.addBeans(stack, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GrinderBlockEntity grinder) {
            if (player.isShiftKeyDown()) {
                grinder.returnBeans(player);
            } else if (grinder.beans() == 0) {
                grinder.cycleSetting();
                player.displayClientMessage(Component.translatable("message.coffeecraft.grinder.selected",
                        grinder.setting().displayName()), true);
            } else {
                if (grinder instanceof ManualGrinderBlockEntity manual) {
                    manual.turn(state);
                }
                String key = electric && !level.hasNeighborSignal(pos) ? "message.coffeecraft.grinder.no_power"
                        : "message.coffeecraft.grinder.beans";
                player.displayClientMessage(Component.translatable(key, grinder.beans(), grinder.setting().displayName()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // Quebrou o bloco: os grãos caem
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof GrinderBlockEntity grinder) {
            grinder.dropBeans();
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
