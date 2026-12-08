package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.roasting.RoastProfile;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModRoaster;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class GrindingGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    @GameTest(template = "brewing_test")
    public static void bothGrindersReportSelectedAndLockedGrind(GameTestHelper helper) {
        var messages = new ArrayList<Component>();
        var player = new Player(helper.getLevel(), BlockPos.ZERO, 0, new GameProfile(UUID.randomUUID(), "grinder-test")) {
            @Override public boolean isCreative() { return false; }
            @Override public boolean isSpectator() { return false; }
            @Override public void displayClientMessage(Component message, boolean overlay) {
                if (overlay) messages.add(message);
            }
        };
        for (var block : List.of(ModGrinders.MANUAL.get(), ModGrinders.ELECTRIC.get())) {
            messages.clear();
            helper.setBlock(POS, block);
            helper.useBlock(POS, player);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModCoffee.ROASTED_BEAN.get()));
            helper.useBlock(POS, player);
            helper.useBlock(POS, player);
            var size = GrindSetting.COARSE.displayName();
            var status = block == ModGrinders.MANUAL.get() ? "beans" : "no_power";
            helper.assertTrue(messages.equals(List.of(Component.translatable("message.coffeecraft.grinder.selected", size),
                    Component.translatable("message.coffeecraft.grinder." + status, 1, size))), "Expected selected and locked grind");
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void manualEjectsProfiledGroundsWhenBarrelIsFull(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.BARREL);
        Container barrel = helper.getBlockEntity(POS.below());
        for (int i = 0; i < barrel.getContainerSize(); i++) {
            barrel.setItem(i, new ItemStack(Items.STONE, 64));
        }
        helper.setBlock(POS, ModGrinders.MANUAL.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        ItemStack beans = new ItemStack(ModCoffee.ROASTED_BEAN.get(), 2);
        beans.set(ModRoaster.ROAST_PROFILE, RoastProfile.DARK);
        player.setItemInHand(InteractionHand.MAIN_HAND, beans);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        helper.succeedWhen(() -> {
            helper.assertItemEntityCountIs(ModCoffee.GROUND_COFFEE.get(), POS, 2, 1);
            ItemStack output = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                    new AABB(helper.absolutePos(POS)).inflate(2), e -> e.getItem().is(ModCoffee.GROUND_COFFEE.get()))
                    .getFirst().getItem();
            assertGrounds(helper, output, GrindSetting.COARSE, RoastProfile.DARK);
            GrinderBlockEntity grinder = helper.getBlockEntity(POS);
            helper.assertTrue(grinder.beans() == 1, "One turn should consume one bean");
        });
    }

    @GameTest(template = "brewing_test")
    public static void electricResumesAfterRedstoneLossAndDeliversToBarrel(GameTestHelper helper) {
        helper.setBlock(POS.below(), Blocks.BARREL);
        helper.setBlock(POS, ModGrinders.ELECTRIC.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(POS, player);
        helper.useBlock(POS, player);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModCoffee.ROASTED_BEAN.get()));
        helper.useBlock(POS, player);
        helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
        GrinderBlockEntity grinder = helper.getBlockEntity(POS);
        helper.runAfterDelay(8, () -> {
            int paused = grinder.progress;
            helper.assertTrue(paused > 0 && paused < 20, "Redstone should start the cycle");
            helper.setBlock(POS.east(), Blocks.AIR);
            helper.runAfterDelay(22, () -> {
                helper.assertTrue(grinder.beans() == 1 && grinder.progress == paused, "Power loss should pause the same bean");
                helper.setBlock(POS.east(), Blocks.REDSTONE_BLOCK);
            });
        });
        helper.runAfterDelay(55, () -> {
            Container barrel = helper.getBlockEntity(POS.below());
            assertGrounds(helper, barrel.getItem(0), GrindSetting.FINE, null);
            helper.assertTrue(grinder.beans() == 0 && grinder.progress == 0, "The resumed cycle should finish once");
            helper.assertItemEntityCountIs(ModCoffee.GROUND_COFFEE.get(), POS, 2, 0);
            helper.succeed();
        });
    }

    private static void assertGrounds(GameTestHelper helper, ItemStack stack, GrindSetting setting, RoastProfile roast) {
        helper.assertTrue(stack.is(ModCoffee.GROUND_COFFEE.get()) && stack.getCount() == 1
                && stack.get(ModGrinders.GRIND_SETTING) == setting && stack.get(ModRoaster.ROAST_PROFILE) == roast,
                "Expected one ground coffee with " + setting + " grind and roast " + roast);
    }

    @GameTest(template = "brewing_test")
    public static void burntBeansStayInHandAndHopper(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRoaster.BURNT_BEAN.get(), 2));
        for (var block : List.of(ModGrinders.MANUAL.get(), ModGrinders.ELECTRIC.get())) {
            helper.setBlock(POS, block);
            GrinderBlockEntity grinder = helper.getBlockEntity(POS);
            helper.useBlock(POS, player);
            helper.assertTrue(player.getMainHandItem().getCount() == 2 && grinder.beans() == 0
                    && grinder.setting() == GrindSetting.MEDIUM && grinder.progress == 0, "Burnt beans should stay in hand");
        }
        helper.setBlock(POS.above(), Blocks.HOPPER);
        Container hopper = helper.getBlockEntity(POS.above());
        hopper.setItem(0, new ItemStack(ModRoaster.BURNT_BEAN.get(), 2));
        hopper.setItem(1, new ItemStack(ModCoffee.ROASTED_BEAN.get()));
        helper.runAfterDelay(20, () -> {
            GrinderBlockEntity grinder = helper.getBlockEntity(POS);
            helper.assertTrue(hopper.getItem(0).getCount() == 2 && hopper.getItem(1).isEmpty()
                    && grinder.beans() == 1 && grinder.progress == 0, "Hopper should transfer only the roasted bean");
            helper.succeed();
        });
    }

    @GameTest(template = "brewing_test")
    public static void emptyGrindersCycleAndLoadedGrindersKeepTheirSetting(GameTestHelper helper) {
        for (var block : List.of(ModGrinders.MANUAL.get(), ModGrinders.ELECTRIC.get())) {
            helper.setBlock(POS, block);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            GrinderBlockEntity grinder = helper.getBlockEntity(POS);
            helper.assertTrue(grinder.setting() == GrindSetting.MEDIUM, "New grinders should start at medium");
            for (var expected : List.of(GrindSetting.COARSE, GrindSetting.FINE, GrindSetting.MEDIUM_FINE, GrindSetting.MEDIUM)) {
                helper.useBlock(POS, player);
                helper.assertTrue(grinder.setting() == expected, "Expected empty grinder to switch to " + expected);
            }
            helper.useBlock(POS, player);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModCoffee.ROASTED_BEAN.get(), 2));
            helper.useBlock(POS, player);
            var level = helper.getLevel();
            var tag = grinder.saveWithFullMetadata(level.registryAccess());
            var pos = grinder.getBlockPos();
            var state = grinder.getBlockState();
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, state, tag, level.registryAccess()));
            grinder = helper.getBlockEntity(POS);
            helper.useBlock(POS, player);
            helper.assertTrue(grinder.setting() == GrindSetting.COARSE && grinder.beans() == 2,
                    "A loaded grinder should keep the saved setting when operated");

            tag.remove("grind_setting");
            tag.putInt("progress", 13);
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, state, tag, level.registryAccess()));
            grinder = helper.getBlockEntity(POS);
            helper.assertTrue(grinder.setting() == GrindSetting.MEDIUM && grinder.beans() == 2 && grinder.progress == 13,
                    "Legacy grinders should retain beans and progress and default to medium");
        }
        helper.succeed();
    }
}
