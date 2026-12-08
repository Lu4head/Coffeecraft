package com.mod.coffeecraft.coffee.roasting;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class RoastingGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    @GameTest(template = "brewing_test")
    public static void withdrawAtBothEndsOfEachRoastWindow(GameTestHelper helper) {
        int[] ticks = {0, 119, 120, 239, 240, 359, 360, 479, 480, 800};
        RoastStage[] expected = {RoastStage.GREEN, RoastStage.GREEN, RoastStage.LIGHT, RoastStage.LIGHT,
                RoastStage.MEDIUM, RoastStage.MEDIUM, RoastStage.DARK, RoastStage.DARK, RoastStage.BURNT, RoastStage.BURNT};
        for (int i = 0; i < ticks.length; i++) {
            Player player = load(helper, 4, new ItemStack(Items.COAL));
            advance(helper, ticks[i]);
            helper.assertBlockProperty(POS, RoasterBlock.STAGE, expected[i]);
            menu(helper, player).quickMoveStack(player, 0);
            assertBatch(helper, player, expected[i], 4);
            helper.assertBlockProperty(POS, RoasterBlock.STAGE, RoastStage.EMPTY);
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test", timeoutTicks = 180)
    public static void exhaustedFuelPausesAndNewFuelResumes(GameTestHelper helper) {
        Player player = load(helper, 3, new ItemStack(Items.STICK));
        helper.runAfterDelay(115, () -> {
            CompoundTag data = saved(helper);
            helper.assertTrue(data.getInt("active_ticks") == 100 && data.getInt("heat") == 0,
                    "A stick should supply exactly 100 active ticks");
            use(helper, player, new ItemStack(ModCoffee.GREEN_BEAN.get()));
            helper.assertTrue(player.getMainHandItem().getCount() == 1, "Heating should lock the batch size");
            use(helper, player, new ItemStack(Items.STICK));
        });
        helper.runAfterDelay(145, () -> {
            helper.assertBlockProperty(POS, RoasterBlock.STAGE, RoastStage.LIGHT);
            menu(helper, player).quickMoveStack(player, 0);
            assertBatch(helper, player, RoastStage.LIGHT, 3);
            helper.succeed();
        });
    }

    private static Player load(GameTestHelper helper, int beans, ItemStack fuel) {
        helper.setBlock(POS, Blocks.AIR);
        helper.setBlock(POS, ModRoaster.ROASTER.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(ModCoffee.GREEN_BEAN.get(), beans));
        use(helper, player, fuel);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Fuel should move into the roaster");
        return player;
    }

    private static void use(GameTestHelper helper, Player player, ItemStack held) {
        player.getInventory().setItem(0, held);
        menu(helper, player).quickMoveStack(player, 29);
    }

    private static RoasterMenu menu(GameTestHelper helper, Player player) {
        RoasterBlockEntity roaster = helper.getBlockEntity(POS);
        return roaster.createMenu(1, player.getInventory(), player);
    }

    @GameTest(template = "brewing_test")
    public static void splitRoastInPlace(GameTestHelper helper) {
        Player player = load(helper, 8, new ItemStack(Items.COAL));
        RoasterMenu menu = menu(helper, player);
        advance(helper, 120);
        menu.clicked(0, 1, ClickType.PICKUP, player);
        ItemStack light = menu.getCarried();
        helper.assertTrue(light.getCount() == 4 && light.get(ModRoaster.ROAST_PROFILE) == RoastProfile.LIGHT,
                "Right-click should take half at the displayed roast");
        menu.removed(player);
        advance(helper, 240);
        RoasterMenu reopened = menu(helper, player);
        ItemStack dark = reopened.quickMoveStack(player, 0);
        helper.assertTrue(dark.getCount() == 4 && dark.get(ModRoaster.ROAST_PROFILE) == RoastProfile.DARK,
                "The remaining half should continue roasting with the screen closed");
        helper.assertBlockProperty(POS, RoasterBlock.STAGE, RoastStage.EMPTY);
        helper.succeed();
    }

    private static void advance(GameTestHelper helper, int ticks) {
        RoasterBlockEntity entity = helper.getBlockEntity(POS);
        var ticker = ModRoaster.ROASTER.get().getTicker(helper.getLevel(), entity.getBlockState(), ModRoaster.TYPE.get());
        for (int i = 0; i < ticks; i++) {
            ticker.tick(helper.getLevel(), entity.getBlockPos(), entity.getBlockState(), entity);
        }
    }

    private static CompoundTag saved(GameTestHelper helper) {
        return helper.getBlockEntity(POS).saveWithoutMetadata(helper.getLevel().registryAccess());
    }

    @GameTest(template = "brewing_test")
    public static void restoredBatchCanBeWithdrawnOnlyOnce(GameTestHelper helper) {
        for (int ticks : new int[]{75, 175, 275, 375, 480}) {
            Player first = load(helper, 7, new ItemStack(Items.COAL, 3));
            advance(helper, ticks);
            RoasterBlockEntity original = helper.getBlockEntity(POS);
            var pos = original.getBlockPos();
            var state = original.getBlockState();
            var level = helper.getLevel();
            CompoundTag tag = original.saveWithFullMetadata(level.registryAccess());
            // Older worlds stored green beans even after reaching a roast window.
            tag.put("beans", new ItemStack(ModCoffee.GREEN_BEAN.get(), 7).save(level.registryAccess()));
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, state, tag, level.registryAccess()));
            var restored = saved(helper);
            helper.assertTrue(restored.getInt("active_ticks") == ticks && restored.getInt("heat") == 1600 - ticks,
                    "Reload should preserve active time and residual heat at tick " + ticks);
            ItemStack fuel = ItemStack.parseOptional(level.registryAccess(), restored.getCompound("fuel"));
            helper.assertTrue(fuel.is(Items.COAL) && fuel.getCount() == 2, "Reload should preserve the fuel reserve");
            advance(helper, 1);
            Player second = helper.makeMockPlayer(GameType.SURVIVAL);
            menu(helper, first).quickMoveStack(first, 0);
            menu(helper, second).quickMoveStack(second, 0);
            assertBatch(helper, first, RoastStage.of(ticks), 7);
            helper.assertTrue(second.getInventory().isEmpty(), "The second operator should receive nothing");
            helper.assertBlockProperty(POS, RoasterBlock.STAGE, RoastStage.EMPTY);
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void breakBeforeHeatingReturnsGreenBeansAndAllFuel(GameTestHelper helper) {
        load(helper, 5, new ItemStack(Items.CHARCOAL, 2));
        helper.setBlock(POS, Blocks.AIR);
        helper.assertItemEntityCountIs(ModCoffee.GREEN_BEAN.get(), POS, 2, 5);
        helper.assertItemEntityCountIs(Items.CHARCOAL, POS, 2, 2);
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void breakBurntBatchReturnsOnlyBeansAndUnusedFuel(GameTestHelper helper) {
        load(helper, 5, new ItemStack(Items.CHARCOAL, 2));
        advance(helper, 900);
        helper.setBlock(POS, Blocks.AIR);
        helper.assertItemEntityCountIs(ModRoaster.BURNT_BEAN.get(), POS, 2, 5);
        helper.assertItemEntityCountIs(ModCoffee.GREEN_BEAN.get(), POS, 2, 0);
        helper.assertItemEntityCountIs(Items.CHARCOAL, POS, 2, 1);
        helper.succeed();
    }

    private static void assertBatch(GameTestHelper helper, Player player, RoastStage stage, int count) {
        var item = switch (stage) {
            case GREEN -> ModCoffee.GREEN_BEAN.get();
            case BURNT -> ModRoaster.BURNT_BEAN.get();
            default -> ModCoffee.ROASTED_BEAN.get();
        };
        int actual = player.getInventory().items.stream()
                .filter(stack -> stack.is(item) && stack.get(ModRoaster.ROAST_PROFILE) == stage.profile)
                .mapToInt(ItemStack::getCount).sum();
        helper.assertTrue(actual == count, "Expected " + count + " beans at " + stage + ", got " + actual);
    }

    @GameTest(template = "brewing_test")
    public static void craftRoasterInSurvival(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setGameMode(GameType.SURVIVAL);
            var table = new CraftingMenu(1, player.getInventory(),
                    ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(POS)));
            table.getSlot(1).set(new ItemStack(Items.IRON_INGOT));
            table.getSlot(3).set(new ItemStack(Items.IRON_INGOT));
            table.getSlot(5).set(new ItemStack(Items.FURNACE));
            var crafted = table.quickMoveStack(player, 0);
            helper.assertTrue(crafted.is(ModRoaster.ROASTER_ITEM.get()) && crafted.getCount() == 1,
                    "Survival crafting should yield one roaster");
            helper.assertTrue(table.getSlot(0).getItem().isEmpty() && player.getInventory().contains(crafted),
                    "Crafting should consume the ingredients and transfer the roaster");
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void legacyBeanHasConventionalRoast(GameTestHelper helper) {
        CompoundTag old = new CompoundTag();
        old.putString("id", "coffeecraft:roasted_coffee_bean");
        old.putInt("count", 2);
        ItemStack beans = ItemStack.parseOptional(helper.getLevel().registryAccess(), old);
        helper.assertTrue(beans.is(ModCoffee.ROASTED_BEAN.get()) && beans.getCount() == 2
                && !beans.has(ModRoaster.ROAST_PROFILE), "A legacy bean should retain its conventional roast");
        ItemStack medium = beans.copy();
        medium.set(ModRoaster.ROAST_PROFILE, RoastProfile.MEDIUM);
        helper.assertTrue(!ItemStack.isSameItemSameComponents(beans, medium), "Medium and conventional must differ");
        var registries = helper.getLevel().registryAccess();
        ItemStack restored = ItemStack.parse(registries, medium.save(registries)).orElseThrow();
        helper.assertTrue(ItemStack.matches(medium, restored), "Saving a profiled stack should preserve count and roast");
        helper.succeed();
    }
}
