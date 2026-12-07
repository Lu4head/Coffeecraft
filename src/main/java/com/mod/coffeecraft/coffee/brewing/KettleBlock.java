package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.registry.ModSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// A chaleira no chão. Com água e sobre uma fonte de calor, ela esquenta.
public class KettleBlock extends Block {
    public static final MapCodec<KettleBlock> CODEC = simpleCodec(KettleBlock::new);

    private static final int HEAT_INTERVAL = 20;
    private static final int HEAT_STEPS = 8;
    private static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, HEAT_STEPS - 1);

    // mesmos blocos que aquecem a cafeteira italiana
    private static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "heat_sources"));

    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 9, 12);

    public KettleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HEAT, 0));
    }

    private static boolean isHeated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (!below.is(HEAT_SOURCES)) {
            return false;
        }
        return !below.hasProperty(BlockStateProperties.LIT) || below.getValue(BlockStateProperties.LIT);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEAT);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    // Ao ser colocada com água, começa a contar
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide && state.is(ModKettle.WATER.get()) && !old.is(this)) {
            level.scheduleTick(pos, this, HEAT_INTERVAL);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.is(ModKettle.WATER.get())) {
            return;
        }
        int heat = isHeated(level, pos) ? state.getValue(HEAT) + 1 : 0;
        if (heat >= HEAT_STEPS) {
            level.setBlockAndUpdate(pos, ModKettle.HOT.get().defaultBlockState());
            level.playSound(null, pos, ModSounds.READY.get(), SoundSource.BLOCKS, 1.0F, 1.4F);
        } else {
            if (state.getValue(HEAT) != heat) {
                level.setBlock(pos, state.setValue(HEAT, heat), UPDATE_CLIENTS);
            }
            level.scheduleTick(pos, this, HEAT_INTERVAL);
        }
    }

    // Clique direito: pega de volta
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide) {
            ItemStack stack = new ItemStack(this);
            level.removeBlock(pos, false);
            player.getInventory().placeItemBackInInventory(stack);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // Borbulhas enquanto esquenta; vapor quando quente
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.is(ModKettle.WATER.get()) && isHeated(level, pos)) {
            level.addParticle(ParticleTypes.WHITE_SMOKE,
                    pos.getX() + 0.18, pos.getY() + 0.38, pos.getZ() + 0.5,
                    -0.02, 0.04 + random.nextDouble() * 0.03, (random.nextDouble() - 0.5) * 0.02);
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, ModSounds.BUBBLE.get(),
                    SoundSource.BLOCKS, 0.5F, 0.9F + random.nextFloat() * 0.2F, false);
        }
        if (state.is(ModKettle.HOT.get())) {
            level.addParticle(ParticleTypes.WHITE_SMOKE,
                    pos.getX() + 0.18, pos.getY() + 0.38, pos.getZ() + 0.5, -0.005, 0.02, 0);
        }
    }
}
