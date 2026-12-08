package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.coffee.drink.DrinkPortion;
import com.mod.coffeecraft.coffee.grinding.GrindSetting;
import com.mod.coffeecraft.coffee.grinding.GroundCoffeeItem;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.registry.ModSounds;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class PourOverBlock extends Block implements EntityBlock {
    static final EnumProperty<Stage> STAGE = EnumProperty.create("stage", Stage.class);
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 11, 13);
    private static final int BREW_TICKS = 120;

    public PourOverBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, Stage.EMPTY));
    }

    @Override
    public PourOverBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PourOverBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        Stage stage = state.getValue(STAGE);
        if (stage == Stage.EMPTY && stack.is(ModCoffee.EMPTY_CUP.get())) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof PourOverBlockEntity brewer) {
                brewer.reserveCup(stack);
            }
            return insert(stack, state, level, pos, player, Stage.CUP, ModSounds.CUP_PLACE.get());
        }
        if (stage == Stage.CUP && stack.is(ModCoffee.COFFEE_FILTER.get())) {
            return insert(stack, state, level, pos, player, Stage.FILTERED, ModSounds.ADD_GROUNDS.get());
        }
        if (stage == Stage.FILTERED && stack.is(ModCoffee.GROUND_COFFEE.get())) {
            if (GroundCoffeeItem.settingOf(stack) != GrindSetting.MEDIUM) {
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.coffeecraft.pour_over.medium_required"), true);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                if (!(level.getBlockEntity(pos) instanceof PourOverBlockEntity brewer)) {
                    return ItemInteractionResult.FAIL;
                }
                brewer.reserve(stack);
            }
            return insert(stack, state, level, pos, player, Stage.GROUNDS, ModSounds.ADD_GROUNDS.get());
        }
        if (stage == Stage.GROUNDS && stack.is(ModKettle.HOT_ITEM.get())) {
            if (!level.isClientSide) {
                if (!player.hasInfiniteMaterials()) {
                    player.setItemInHand(hand, new ItemStack(ModKettle.EMPTY_ITEM.get()));
                }
                advance(level, pos, state, Stage.BREWING, ModSounds.POUR_WATER.get());
                level.scheduleTick(pos, this, BREW_TICKS);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private ItemInteractionResult insert(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, Stage next, SoundEvent sound) {
        if (!level.isClientSide) {
            stack.consume(1, player);
            advance(level, pos, state, next, sound);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!level.isClientSide) {
            Stage stage = state.getValue(STAGE);
            if (stage == Stage.READY || (stage.hasUnbrewedCup() && player.isShiftKeyDown())) {
                advance(level, pos, state, Stage.EMPTY, ModSounds.CUP_PLACE.get());
                returnContents(level, pos, stage, player);
            } else {
                player.displayClientMessage(Component.translatable("message.coffeecraft.pour_over." + stage.getSerializedName()), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !replacement.is(this)) {
            returnContents(level, pos, state.getValue(STAGE), null);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    private static void returnContents(Level level, BlockPos pos, Stage stage, Player player) {
        if (stage == Stage.EMPTY) {
            return;
        }
        ItemStack cup = level.getBlockEntity(pos) instanceof PourOverBlockEntity brewer
                ? brewer.takeCup() : new ItemStack(ModCoffee.EMPTY_CUP.get());
        if (stage == Stage.READY) {
            cup = DrinkPortion.BREWED.serveOne(cup).orElseThrow().vessel();
        }
        if (stage == Stage.READY && level.getBlockEntity(pos) instanceof PourOverBlockEntity brewer) {
            cup.copyFrom(brewer.takeGrounds(), ModRoaster.ROAST_PROFILE.get());
        }
        giveOrDrop(level, pos, player, cup);
        if (stage == Stage.FILTERED || stage == Stage.GROUNDS) {
            giveOrDrop(level, pos, player, new ItemStack(ModCoffee.COFFEE_FILTER.get()));
        }
        if (stage == Stage.GROUNDS) {
            ItemStack saved = level.getBlockEntity(pos) instanceof PourOverBlockEntity brewer ? brewer.takeGrounds() : ItemStack.EMPTY;
            giveOrDrop(level, pos, player, saved.isEmpty() ? new ItemStack(ModCoffee.GROUND_COFFEE.get()) : saved);
        }
    }

    private static void giveOrDrop(Level level, BlockPos pos, Player player, ItemStack stack) {
        if (player == null) {
            popResource(level, pos, stack);
        } else {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }

    private static void advance(Level level, BlockPos pos, BlockState state, Stage stage, SoundEvent sound) {
        level.setBlockAndUpdate(pos, state.setValue(STAGE, stage));
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == Stage.BREWING) {
            advance(level, pos, state, Stage.READY, ModSounds.READY.get());
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Stage stage = state.getValue(STAGE);
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        if (stage == Stage.BREWING) {
            level.addParticle(ParticleTypes.FALLING_WATER, x, pos.getY() + 0.43, z, 0, 0, 0);
            if (random.nextInt(2) == 0) {
                level.playLocalSound(x, pos.getY() + 0.4, z, ModSounds.DRIP.get(), SoundSource.BLOCKS,
                        0.6F, 0.9F + random.nextFloat() * 0.2F, false);
            }
        } else if (stage == Stage.READY && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.WHITE_SMOKE, x, pos.getY() + 0.4, z, 0, 0.01, 0);
        }
    }

    enum Stage implements StringRepresentable {
        EMPTY("empty"), CUP("cup"), FILTERED("filtered"), GROUNDS("grounds"), BREWING("brewing"), READY("ready");

        private final String name;

        Stage(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        boolean hasUnbrewedCup() {
            return this == CUP || this == FILTERED || this == GROUNDS;
        }
    }
}
