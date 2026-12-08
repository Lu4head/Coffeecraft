package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.cultivation.CoffeeLeavesBlock;
import com.mod.coffeecraft.coffee.drink.DrinkPortion;
import com.mod.coffeecraft.coffee.grinding.GrindSetting;
import com.mod.coffeecraft.coffee.grinding.GrinderBlock;
import com.mod.coffeecraft.coffee.grinding.GrinderBlockEntity;
import com.mod.coffeecraft.coffee.roasting.RoastProfile;
import com.mod.coffeecraft.coffee.roasting.RoasterBlockEntity;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModCoffeeWood;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class BrewingGameTests {
    private static final BlockPos BREWER = new BlockPos(3, 1, 1);

    @GameTest(template = "brewing_test")
    public static void firstCoffeeUnlocksEquipment(GameTestHelper helper) {
        var kettle = ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "kettle");
        var grinder = ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "coffee_grinder");
        for (Item discovery : List.of(ModCoffee.CHERRY.get(), ModCoffee.FRESH_BEAN.get())) {
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            try {
                helper.assertTrue(!player.getRecipeBook().contains(kettle) && !player.getRecipeBook().contains(grinder),
                        "New player should begin without the equipment recipes");
                player.getInventory().add(new ItemStack(discovery));
                player.inventoryMenu.broadcastChanges();
                helper.assertTrue(player.getRecipeBook().contains(kettle) && player.getRecipeBook().contains(grinder),
                        "Finding " + discovery + " should unlock the kettle and manual grinder");
            } finally {
                helper.getLevel().getServer().getPlayerList().remove(player);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void craftStarterEquipmentWithFourIngots(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack empty = ItemStack.EMPTY;
        assertCrafts(helper, CraftingInput.of(2, 2, List.of(iron, iron, iron, empty)), ModKettle.EMPTY_ITEM.get());
        assertCrafts(helper, CraftingInput.of(3, 2, List.of(iron, empty, iron, empty, iron, empty)), Items.BUCKET);
        assertCrafts(helper, CraftingInput.of(1, 3, List.of(new ItemStack(Items.STICK), iron, new ItemStack(Items.OAK_PLANKS))),
                ModGrinders.MANUAL_ITEM.get());
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, CraftingInput input, Item expected) {
        var level = helper.getLevel();
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        helper.assertTrue(match.isPresent(), "Expected a crafting recipe for " + expected);
        ItemStack result = match.orElseThrow().value().assemble(input, level.registryAccess());
        helper.assertTrue(result.is(expected) && result.getCount() == 1, "Expected one " + expected + ", got " + result);
    }

    @GameTest(template = "brewing_test", timeoutTicks = 330)
    public static void brewAndDrinkCoffee(GameTestHelper helper) {
        BlockPos fire = new BlockPos(1, 1, 1);
        helper.setBlock(fire, Blocks.CAMPFIRE);
        helper.setBlock(fire.above(), ModKettle.WATER.get());
        Player player = loadBrewer(helper);

        helper.runAfterDelay(165, () -> {
            helper.assertBlockPresent(ModKettle.HOT.get(), fire.above());
            helper.useBlock(fire.above(), player);
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModKettle.HOT_ITEM.get()));
            helper.assertTrue(slot >= 0, "Hot kettle was not retrieved");
            player.setItemInHand(InteractionHand.MAIN_HAND, player.getInventory().removeItem(slot, 1));
            helper.useBlock(BREWER, player);
            helper.assertTrue(player.getMainHandItem().is(ModKettle.EMPTY_ITEM.get()), "Pouring should empty the kettle");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        helper.runAfterDelay(290, () -> {
            helper.useBlock(BREWER, player);
            ItemStack expected = new ItemStack(ModCoffee.COFFEE_CUP.get());
            expected.set(ModCoffee.DRINK, DrinkPortion.BREWED);
            expected.set(ModRoaster.ROAST_PROFILE, RoastProfile.DARK);
            int slot = player.getInventory().findSlotMatchingItem(expected);
            helper.assertTrue(slot >= 0, "The brewer did not return a filled cup");
            ItemStack cup = player.getInventory().removeItem(slot, 1);
            ItemStack empty = cup.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(empty.is(ModCoffee.EMPTY_CUP.get()), "Drinking should return the empty cup");
            helper.useBlock(BREWER, player);
            helper.assertTrue(player.getInventory().countItem(ModCoffee.COFFEE_CUP.get()) == 0, "The brewer served the batch twice");
            helper.succeed();
        });
    }

    @GameTest(template = "brewing_test")
    public static void breakingLoadedBrewerReturnsInputs(GameTestHelper helper) {
        loadBrewer(helper);
        helper.setBlock(BREWER, Blocks.AIR);
        helper.assertItemEntityCountIs(ModCoffee.EMPTY_CUP.get(), BREWER, 1, 1);
        helper.assertItemEntityCountIs(ModCoffee.COFFEE_FILTER.get(), BREWER, 1, 1);
        helper.assertItemEntityCountIs(ModCoffee.GROUND_COFFEE.get(), BREWER, 1, 1);
        var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(BREWER)).inflate(1));
        helper.assertTrue(drops.stream().anyMatch(drop -> ItemStack.matches(drop.getItem(), darkGrounds())),
                "Breaking the brewer should return the original roast and grind");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void harvestingFruitLeavesTheTreeIntact(GameTestHelper helper) {
        BlockPos leaves = new BlockPos(2, 1, 2);
        helper.setBlock(leaves, ModCoffeeWood.LEAVES.get().defaultBlockState().setValue(CoffeeLeavesBlock.AGE, 3));
        helper.useBlock(leaves, helper.makeMockPlayer(GameType.SURVIVAL));
        helper.assertBlockProperty(leaves, CoffeeLeavesBlock.AGE, 0);
        helper.assertItemEntityPresent(ModCoffee.CHERRY.get(), leaves, 1);
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void manualGrinderProducesOneGroundCoffee(GameTestHelper helper) {
        BlockPos grinder = new BlockPos(2, 1, 2);
        helper.setBlock(grinder, ModGrinders.MANUAL.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModCoffee.ROASTED_BEAN.get()));
        helper.useBlock(grinder, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The grinder did not accept the roasted bean");
        helper.useBlock(grinder, player);
        helper.assertBlockProperty(grinder, GrinderBlock.ACTIVE, true);
        GrinderBlockEntity entity = helper.getBlockEntity(grinder);
        long start = helper.getLevel().getGameTime();
        helper.assertTrue(entity.getAnimationTicks(start + 5, 0.5F) == 5.5F, "The crank should animate from the start of the cycle");
        helper.succeedWhen(() -> {
            helper.assertBlockProperty(grinder, GrinderBlock.ACTIVE, false);
            helper.assertItemEntityCountIs(ModCoffee.GROUND_COFFEE.get(), grinder, 2, 1);
        });
    }

    @GameTest(template = "brewing_test", timeoutTicks = 450)
    public static void furnaceBeanToPourOverInSurvival(GameTestHelper helper) {
        roastGrindAndBrew(helper, false);
    }

    @GameTest(template = "brewing_test", timeoutTicks = 450)
    public static void roasterBeanToPourOverInSurvival(GameTestHelper helper) {
        roastGrindAndBrew(helper, true);
    }

    private static void roastGrindAndBrew(GameTestHelper helper, boolean profiled) {
        Player player = filteredBrewer(helper);
        BlockPos heat = new BlockPos(1, 1, 2);
        BlockPos grinder = new BlockPos(2, 1, 2);
        BlockPos fire = new BlockPos(1, 1, 1);
        helper.setBlock(fire, Blocks.CAMPFIRE);
        helper.setBlock(fire.above(), ModKettle.WATER.get());
        helper.setBlock(grinder.below(), Blocks.BARREL);
        helper.setBlock(grinder, ModGrinders.MANUAL.get());
        ItemStack green = new ItemStack(ModCoffee.GREEN_BEAN.get());
        ItemStack fuel = new ItemStack(Items.COAL);
        if (profiled) {
            helper.setBlock(heat, ModRoaster.ROASTER.get());
            RoasterBlockEntity roaster = helper.getBlockEntity(heat);
            var menu = roaster.createMenu(1, player.getInventory(), player);
            player.getInventory().setItem(0, green);
            menu.quickMoveStack(player, 29);
            player.getInventory().setItem(0, fuel);
            menu.quickMoveStack(player, 29);
        } else {
            helper.setBlock(heat, Blocks.FURNACE);
            Container furnace = helper.getBlockEntity(heat);
            furnace.setItem(0, green);
            furnace.setItem(1, fuel);
        }
        helper.runAfterDelay(210, () -> {
            ItemStack beans;
            if (profiled) {
                RoasterBlockEntity roaster = helper.getBlockEntity(heat);
                roaster.createMenu(1, player.getInventory(), player).quickMoveStack(player, 0);
                ItemStack expected = new ItemStack(ModCoffee.ROASTED_BEAN.get());
                expected.set(ModRoaster.ROAST_PROFILE, RoastProfile.LIGHT);
                int slot = player.getInventory().findSlotMatchingItem(expected);
                helper.assertTrue(slot >= 0, "Roaster should return light roast");
                beans = player.getInventory().removeItem(slot, 1);
            } else {
                Container furnace = helper.getBlockEntity(heat);
                beans = furnace.removeItem(2, 1);
                helper.assertTrue(beans.is(ModCoffee.ROASTED_BEAN.get()), "Furnace should finish roasting");
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, beans);
            helper.useBlock(grinder, player);
            helper.useBlock(grinder, player);
        });
        helper.runAfterDelay(240, () -> {
            Container barrel = helper.getBlockEntity(grinder.below());
            ItemStack grounds = barrel.removeItem(0, 1);
            helper.assertTrue(grounds.get(ModGrinders.GRIND_SETTING) == GrindSetting.MEDIUM
                    && grounds.get(ModRoaster.ROAST_PROFILE) == (profiled ? RoastProfile.LIGHT : null),
                    "Barrel should receive medium grounds of the original roast");
            player.setItemInHand(InteractionHand.MAIN_HAND, grounds);
            helper.useBlock(BREWER, player);
            helper.useBlock(fire.above(), player);
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModKettle.HOT_ITEM.get()));
            helper.assertTrue(slot >= 0, "Heated kettle should be available");
            player.setItemInHand(InteractionHand.MAIN_HAND, player.getInventory().removeItem(slot, 1));
            helper.useBlock(BREWER, player);
            helper.assertTrue(player.getMainHandItem().is(ModKettle.EMPTY_ITEM.get()), "Pouring should empty the kettle");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        helper.runAfterDelay(270, () -> {
            var level = helper.getLevel();
            var pos = helper.absolutePos(BREWER);
            var state = level.getBlockState(pos);
            var tag = helper.getBlockEntity(BREWER).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, state, tag, level.registryAccess()));
        });
        helper.runAfterDelay(375, () -> {
            helper.useBlock(BREWER, player);
            ItemStack expectedCup = new ItemStack(ModCoffee.COFFEE_CUP.get());
            expectedCup.set(ModCoffee.DRINK, DrinkPortion.BREWED);
            if (profiled) expectedCup.set(ModRoaster.ROAST_PROFILE, RoastProfile.LIGHT);
            helper.assertTrue(player.getInventory().countItem(ModCoffee.COFFEE_CUP.get()) == 1
                    && player.getInventory().findSlotMatchingItem(expectedCup) >= 0,
                    "The brewed cup should keep the roast after reload");
            helper.succeed();
        });
    }

    private static Player filteredBrewer(GameTestHelper helper) {
        helper.setBlock(BREWER, ModCoffee.POUR_OVER.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item item : List.of(ModCoffee.EMPTY_CUP.get(), ModCoffee.COFFEE_FILTER.get())) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            helper.useBlock(BREWER, player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Brewer should consume " + item);
        }
        return player;
    }

    private static ItemStack darkGrounds() {
        ItemStack stack = new ItemStack(ModCoffee.GROUND_COFFEE.get());
        stack.set(ModRoaster.ROAST_PROFILE, RoastProfile.DARK);
        stack.set(ModGrinders.GRIND_SETTING, GrindSetting.MEDIUM);
        return stack;
    }

    private static Player loadBrewer(GameTestHelper helper) {
        Player player = filteredBrewer(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, darkGrounds());
        helper.useBlock(BREWER, player);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Brewer should accept dark medium grounds");
        return player;
    }

    @GameTest(template = "brewing_test")
    public static void filteredBrewerRejectsWrongGrindAndAcceptsLegacyGrounds(GameTestHelper helper) {
        Player player = filteredBrewer(helper);
        player.setShiftKeyDown(true);
        for (var setting : List.of(GrindSetting.FINE, GrindSetting.MEDIUM_FINE, GrindSetting.COARSE)) {
            ItemStack grounds = darkGrounds();
            grounds.set(ModGrinders.GRIND_SETTING, setting);
            player.setItemInHand(InteractionHand.MAIN_HAND, grounds);
            helper.useBlock(BREWER, player);
            helper.assertBlockProperty(BREWER, PourOverBlock.STAGE, PourOverBlock.Stage.FILTERED);
            helper.assertTrue(grounds.getCount() == 1, "Rejected grounds should stay in hand");
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModCoffee.GROUND_COFFEE.get()));
        helper.useBlock(BREWER, player);
        helper.assertBlockProperty(BREWER, PourOverBlock.STAGE, PourOverBlock.Stage.GROUNDS);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "Legacy grounds should be accepted");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void cancelAfterReloadReturnsReservedOrLegacyGrounds(GameTestHelper helper) {
        for (boolean legacy : List.of(false, true)) {
            Player player = loadBrewer(helper);
            var level = helper.getLevel();
            var pos = helper.absolutePos(BREWER);
            var state = level.getBlockState(pos);
            var tag = helper.getBlockEntity(BREWER).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            if (!legacy) {
                level.setBlockEntity(BlockEntity.loadStatic(pos, state, tag, level.registryAccess()));
            }
            player.setShiftKeyDown(true);
            helper.useBlock(BREWER, player);
            ItemStack expected = legacy ? new ItemStack(ModCoffee.GROUND_COFFEE.get()) : darkGrounds();
            helper.assertTrue(player.getInventory().findSlotMatchingItem(expected) >= 0
                    && player.getInventory().countItem(ModCoffee.GROUND_COFFEE.get()) == 1,
                    "Cancel should return the reserved grounds or one conventional legacy portion");
        }
        helper.succeed();
    }
}
