package com.mod.coffeecraft.coffee.brewing;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.cultivation.CoffeeLeavesBlock;
import com.mod.coffeecraft.coffee.grinding.GrinderBlock;
import com.mod.coffeecraft.coffee.grinding.GrinderBlockEntity;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModCoffeeWood;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModKettle;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class BrewingGameTests {
    private static final BlockPos BREWER = new BlockPos(3, 1, 1);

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
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModCoffee.COFFEE_CUP.get()));
            helper.assertTrue(slot >= 0, "The brewer did not return a filled cup");
            ItemStack cup = player.getInventory().removeItem(slot, 1);
            ItemStack empty = cup.finishUsingItem(helper.getLevel(), player);
            helper.assertTrue(empty.is(ModCoffee.EMPTY_CUP.get()), "Drinking should return the empty cup");
            helper.useBlock(BREWER, player);
            helper.assertTrue(!player.getInventory().contains(new ItemStack(ModCoffee.COFFEE_CUP.get())), "The brewer served the batch twice");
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

    private static Player loadBrewer(GameTestHelper helper) {
        helper.setBlock(BREWER, ModCoffee.POUR_OVER.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Item item : new Item[]{ModCoffee.EMPTY_CUP.get(), ModCoffee.COFFEE_FILTER.get(), ModCoffee.GROUND_COFFEE.get()}) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            helper.useBlock(BREWER, player);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "Brewer should consume " + item);
        }
        return player;
    }
}
