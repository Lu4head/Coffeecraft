package com.mod.coffeecraft.coffee.espresso;

import com.mod.coffeecraft.coffee.drink.DrinkPortion;
import com.mod.coffeecraft.registry.ModEspresso;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.registry.ModRoaster;
import com.mod.coffeecraft.registry.ModSounds;
import com.mod.coffeecraft.coffee.roasting.RoastProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EspressoMachineBlockEntity extends BlockEntity {
    public static final int WINDOW_START = 40;
    public static final int WINDOW_END = WINDOW_START + 60;
    public static final int REGULATED_END = 130;
    static final int BASIC_END = 100;

    static final DrinkPortion COMMON = new DrinkPortion("espresso", "common", 1);
    static final DrinkPortion PREMIUM = new DrinkPortion("espresso", "premium", 1);
    private static final Logger LOGGER = LoggerFactory.getLogger(EspressoMachineBlockEntity.class);
    private static final boolean DEBUG = Boolean.getBoolean("coffeecraft.debug");
    private static final DustParticleOptions ESPRESSO_JET = new DustParticleOptions(new Vector3f(0.31F, 0.13F, 0.05F), 0.65F);

    public enum Phase implements StringRepresentable {
        IDLE, EXTRACTING, AWAITING_VESSEL, READY;

        private static final StringRepresentable.EnumCodec<Phase> CODEC = StringRepresentable.fromEnum(Phase::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private enum Result implements StringRepresentable {
        BASIC("basic", COMMON), EARLY("early", COMMON), LATE("late", COMMON),
        ROAST("roast", COMMON), PREMIUM_DOSE("premium", PREMIUM);

        private static final StringRepresentable.EnumCodec<Result> CODEC = StringRepresentable.fromEnum(Result::values);
        final String id;
        final DrinkPortion dose;

        Result(String id, DrinkPortion dose) {
            this.id = id;
            this.dose = dose;
        }

        @Override
        public String getSerializedName() {
            return id;
        }
    }

    private Phase phase = Phase.IDLE;
    private Result result;
    private boolean regulated;
    private boolean water;
    private int activeTicks;
    private ItemStack portafilter = ItemStack.EMPTY;
    private ItemStack committedGrounds = ItemStack.EMPTY;
    private ItemStack vessel = ItemStack.EMPTY;

    public EspressoMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModEspresso.TYPE.get(), pos, state);
    }

    public Phase phase() {
        return phase;
    }

    public boolean regulated() {
        return regulated;
    }

    public int activeTicks() {
        return activeTicks;
    }

    public String resultMessage() {
        return result == null ? "" : result.id;
    }

    String useItem(ItemStack stack, Player player, InteractionHand hand) {
        if (phase == Phase.EXTRACTING) {
            return "locked";
        }
        if (stack.is(ModEspresso.REGULATOR.get())) {
            if (regulated) {
                return "already_regulated";
            }
            if (phase != Phase.IDLE) {
                return "remove_vessel";
            }
            regulated = true;
            stack.consume(1, player);
            changed();
            return "regulated";
        }
        if (phase == Phase.READY) {
            return "remove_vessel";
        }
        if (phase == Phase.AWAITING_VESSEL) {
            return offerReplacement(stack, player);
        }
        if (stack.is(ModEspresso.PORTAFILTER.get())) {
            if (!portafilter.isEmpty()) {
                return "filter_occupied";
            }
            portafilter = stack.copyWithCount(1);
            stack.consume(1, player);
            changed();
            return "filter_inserted";
        }
        if (stack.is(ModKettle.EMPTY_ITEM.get()) || stack.is(ModKettle.WATER_ITEM.get())) {
            boolean filling = stack.is(ModKettle.WATER_ITEM.get());
            if (water == filling) {
                return water ? "water_full" : "water_missing";
            }
            var replacement = filling ? ModKettle.EMPTY_ITEM : ModKettle.WATER_ITEM;
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(replacement.get()), false));
            water = filling;
            changed();
            return filling ? "water_added" : "water_removed";
        }
        if (!vessel.isEmpty()) {
            return "vessel_occupied";
        }
        vessel = stack.copyWithCount(1);
        stack.consume(1, player);
        changed();
        return "vessel_inserted";
    }

    String useEmptyHand(Player player) {
        if (phase == Phase.EXTRACTING) {
            if (player.isShiftKeyDown() || !regulated || activeTicks == 0) {
                return "locked";
            }
            return finish(manualResult());
        }
        if (player.isShiftKeyDown()) {
            return recover(player);
        }
        return switch (phase) {
            case IDLE -> start();
            case READY -> result.id;
            case AWAITING_VESSEL -> "replace_vessel";
            case EXTRACTING -> throw new IllegalStateException("Extraction handled above");
        };
    }

    private String recover(Player player) {
        if (!vessel.isEmpty()) {
            ItemStack recovered = vessel;
            vessel = ItemStack.EMPTY;
            if (phase == Phase.READY) {
                phase = Phase.IDLE;
                result = null;
            }
            changed();
            player.getInventory().placeItemBackInInventory(recovered);
            return "vessel_removed";
        }
        if (phase == Phase.AWAITING_VESSEL) {
            return "replace_vessel";
        }
        if (!portafilter.isEmpty()) {
            ItemStack recovered = portafilter;
            portafilter = ItemStack.EMPTY;
            changed();
            player.getInventory().placeItemBackInInventory(recovered);
            return "filter_removed";
        }
        return water ? "drain_water" : "nothing_to_remove";
    }

    private String start() {
        if (!water) return "water_missing";
        if (portafilter.isEmpty()) return "filter_missing";
        ItemStack grounds = PortafilterItem.grounds(portafilter);
        if (!PortafilterItem.isFineGrounds(grounds)) return "fine_missing";
        if (vessel.isEmpty()) return "vessel_missing";

        boolean premiumPossible = regulated && grounds.get(ModRoaster.ROAST_PROFILE) == RoastProfile.MEDIUM;
        if (!COMMON.canServe(vessel) && !(premiumPossible && PREMIUM.canServe(vessel))) {
            return "incompatible_vessel";
        }
        water = false;
        committedGrounds = grounds;
        portafilter.remove(ModEspresso.FILTER_GROUNDS);
        activeTicks = 0;
        phase = Phase.EXTRACTING;
        level.playSound(null, worldPosition, ModSounds.POUR_WATER.get(), SoundSource.BLOCKS, 0.7F, 1.2F);
        trace("started");
        changed();
        return "started";
    }

    void tick() {
        if (phase != Phase.EXTRACTING) {
            return;
        }
        activeTicks++;
        if (activeTicks >= (regulated ? REGULATED_END : BASIC_END)) {
            finish(regulated ? Result.LATE : Result.BASIC);
            return;
        }
        if (regulated && activeTicks == WINDOW_START) {
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.9F, 1.3F);
        }
        if (activeTicks % 4 == 0 && level instanceof ServerLevel server) {
            emitFlow(server);
        }
        setChanged();
        if (regulated && (activeTicks % 4 == 0 || activeTicks == WINDOW_END)) {
            sync();
        }
    }

    private Result manualResult() {
        if (activeTicks < WINDOW_START) return Result.EARLY;
        if (activeTicks >= WINDOW_END) return Result.LATE;
        return committedGrounds.get(ModRoaster.ROAST_PROFILE) == RoastProfile.MEDIUM ? Result.PREMIUM_DOSE : Result.ROAST;
    }

    private String finish(Result outcome) {
        result = outcome;
        committedGrounds = ItemStack.EMPTY;
        var serving = result.dose.serveOne(vessel).orElse(null);
        if (serving != null) {
            vessel = serving.vessel();
            phase = Phase.READY;
        } else {
            phase = Phase.AWAITING_VESSEL;
        }
        trace(outcome.id);
        level.playSound(null, worldPosition, ModSounds.READY.get(), SoundSource.BLOCKS, 0.75F, 1.1F);
        changed();
        return outcome.id;
    }

    private String offerReplacement(ItemStack offered, Player player) {
        if (!result.dose.canServe(offered)) {
            return "incompatible_vessel";
        }
        ItemStack previous = vessel;
        var serving = result.dose.serveOne(offered.copyWithCount(1)).orElseThrow();
        offered.consume(1, player);
        vessel = serving.vessel();
        phase = Phase.READY;
        changed();
        if (!previous.isEmpty()) {
            player.getInventory().placeItemBackInInventory(previous);
        }
        return result.id;
    }

    private void emitFlow(ServerLevel server) {
        var facing = getBlockState().getValue(EspressoMachineBlock.FACING);
        double x = worldPosition.getX() + 0.5 + facing.getStepX() * 0.19;
        double z = worldPosition.getZ() + 0.5 + facing.getStepZ() * 0.19;
        double y = worldPosition.getY();
        server.sendParticles(ESPRESSO_JET, x, y + 0.35, z, 5, 0.012, 0.085, 0.012, 0);
        if (activeTicks % 8 == 0) {
            server.sendParticles(ParticleTypes.WHITE_SMOKE, x, y + 0.92, z, 1, 0.04, 0.03, 0.04, 0.015);
        }
    }

    void dropContents(Level level) {
        Block.popResource(level, worldPosition, portafilter);
        Block.popResource(level, worldPosition, vessel);
        portafilter = ItemStack.EMPTY;
        vessel = ItemStack.EMPTY;
        if (regulated) {
            regulated = false;
            Block.popResource(level, worldPosition, new ItemStack(ModEspresso.REGULATOR.get()));
        }
    }

    private void trace(String outcome) {
        if (DEBUG && LOGGER.isDebugEnabled()) {
            LOGGER.debug("Espresso at {} in {}: {} after {} active ticks, phase {}",
                    worldPosition, level.dimension().location(), outcome, activeTicks, phase);
        }
    }

    private void changed() {
        setChanged();
        sync();
    }

    private void sync() {
        if (level != null) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("phase", phase.getSerializedName());
        tag.putBoolean("regulated", regulated);
        tag.putInt("active_ticks", activeTicks);
        if (result != null) {
            tag.putString("result", result.id);
        }
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.merge(getUpdateTag(registries));
        tag.putBoolean("water", water);
        if (!portafilter.isEmpty()) tag.put("portafilter", portafilter.save(registries));
        if (!vessel.isEmpty()) tag.put("vessel", vessel.save(registries));
        if (!committedGrounds.isEmpty()) tag.put("committed_grounds", committedGrounds.save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        phase = Phase.CODEC.byName(tag.getString("phase"), Phase.IDLE);
        activeTicks = tag.getInt("active_ticks");
        result = Result.CODEC.byName(tag.getString("result"));
        regulated = tag.getBoolean("regulated");
        water = tag.getBoolean("water");
        portafilter = ItemStack.parseOptional(registries, tag.getCompound("portafilter"));
        vessel = ItemStack.parseOptional(registries, tag.getCompound("vessel"));
        committedGrounds = ItemStack.parseOptional(registries, tag.getCompound("committed_grounds"));
    }
}
