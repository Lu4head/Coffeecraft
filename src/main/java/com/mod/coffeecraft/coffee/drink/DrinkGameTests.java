package com.mod.coffeecraft.coffee.drink;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.registry.ModCoffee;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class DrinkGameTests {
    @GameTest(template = "brewing_test")
    public static void craftVesselsAndInspectTheirCapacity(GameTestHelper helper) {
        var glass = new ItemStack(Items.GLASS);
        var brick = new ItemStack(Items.BRICK);
        var air = ItemStack.EMPTY;
        assertCraft(helper, List.of(glass, air, glass, glass, glass, glass), ModCoffee.EMPTY_GLASS.get());
        assertCraft(helper, List.of(brick, air, brick, brick, brick, brick), ModCoffee.EMPTY_MUG.get());
        assertCraft(helper, List.of(glass, air, glass, glass, air, glass, glass, glass, glass), ModCoffee.EMPTY_TUMBLER.get());
        int capacity = 0;
        for (var item : emptyVessels()) {
            var tooltip = new ArrayList<Component>();
            item.appendHoverText(new ItemStack(item), Item.TooltipContext.EMPTY, tooltip, TooltipFlag.NORMAL);
            helper.assertTrue(tooltip.contains(Component.translatable("tooltip.coffeecraft.sips", 0, ++capacity)),
                    "Empty vessel should show its capacity");
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void servingTransfersOnlyCompatibleDoses(GameTestHelper helper) {
        var reserve = new DrinkPortion("espresso", "common", 4);
        var empties = new ItemStack(ModCoffee.EMPTY_TUMBLER.get(), 2);
        var stamp = ResourceLocation.withDefaultNamespace("flower");
        empties.set(ModCoffee.STAMP, stamp);
        var served = reserve.serveOne(empties).orElseThrow();
        helper.assertTrue(empties.getCount() == 1 && served.dosesLeft() == 3 && served.vessel().getCount() == 1
                && served.vessel().is(ModCoffee.COFFEE_TUMBLER.get()) && stamp.equals(served.vessel().get(ModCoffee.STAMP))
                && served.vessel().get(ModCoffee.DRINK).sips() == 1, "First dose should reserve one stamped tumbler");
        var mug = reserve.serveOne(new ItemStack(ModCoffee.EMPTY_MUG.get())).orElseThrow().vessel();
        mug = reserve.serveOne(mug).orElseThrow().vessel();
        for (var incompatible : List.of(DrinkPortion.BREWED, new DrinkPortion("espresso", "premium", 1))) {
            var before = mug.copy();
            helper.assertTrue(incompatible.serveOne(mug).isEmpty() && ItemStack.matches(before, mug),
                    "Refusing a mix should preserve both inputs");
        }
        mug = reserve.serveOne(mug).orElseThrow().vessel();
        helper.assertTrue(mug.get(ModCoffee.DRINK).sips() == 3 && reserve.serveOne(mug).isEmpty()
                && mug.getCount() == 1, "Full mug should reject another dose");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void fullHungerDrinkerFinishesOneSipAtATime(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var level = helper.getLevel();
        for (int slot = 1; slot < player.getInventory().items.size(); slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.STONE, 64));
        }
        for (var item : emptyVessels()) {
            var stack = new ItemStack(item);
            for (int i = 0; i < item.capacity(); i++) {
                stack = DrinkPortion.BREWED.serveOne(stack).orElseThrow().vessel();
            }
            for (int left = item.capacity(); left > 0; left--) {
                player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                helper.assertTrue(player.getFoodData().getFoodLevel() == 20, "Drinker should be full");
                stack.use(level, player, InteractionHand.MAIN_HAND);
                helper.assertTrue(player.isUsingItem(), "A full drinker should be able to start drinking");
                player.releaseUsingItem();
                helper.assertTrue(stack.get(ModCoffee.DRINK).sips() == left, "Interrupting should preserve every sip");
                stack = stack.finishUsingItem(level, player);
                if (left > 1) {
                    helper.assertTrue(stack.getCount() == 1 && stack.get(ModCoffee.DRINK).sips() == left - 1,
                            "Completing use should consume exactly one sip");
                }
            }
            helper.assertTrue(stack.is(item) && stack.getCount() == 1 && !stack.has(ModCoffee.DRINK),
                    "Last sip should return the same empty vessel into the occupied hand");
        }
        var legacy = new ItemStack(ModCoffee.COFFEE_CUP.get());
        var creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        helper.assertTrue(ItemStack.matches(legacy.copy(), legacy.finishUsingItem(level, creative)),
                "Creative drinkers should retain the legacy cup");
        helper.assertTrue(legacy.finishUsingItem(level, player).is(ModCoffee.EMPTY_CUP.get()),
                "Legacy brewed cup should return the original empty cup");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void savedStampedMugKeepsBothSips(GameTestHelper helper) {
        var empty = new ItemStack(ModCoffee.EMPTY_MUG.get());
        var stamp = ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "cherry");
        empty.set(ModCoffee.STAMP, stamp);
        var espresso = new DrinkPortion("espresso", "common", 2);
        var mug = espresso.serveOne(empty).orElseThrow().vessel();
        mug = espresso.serveOne(mug).orElseThrow().vessel();
        var registries = helper.getLevel().registryAccess();
        var restored = ItemStack.parse(registries, mug.save(registries)).orElseThrow();
        helper.assertTrue(ItemStack.matches(mug, restored), "Reload should preserve stamped 2/3 espresso");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, restored);
        restored.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.releaseUsingItem();
        helper.assertTrue(ItemStack.matches(mug, restored), "Interrupted drinking should preserve stamp and contents");
        restored = restored.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(restored.get(ModCoffee.DRINK).equals(new DrinkPortion("espresso", "common", 1)),
                "First sip should leave a compatible partial serving");
        restored = restored.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(restored.is(ModCoffee.EMPTY_MUG.get()) && stamp.equals(restored.get(ModCoffee.STAMP))
                && !restored.has(ModCoffee.DRINK), "Last sip should return the stamped empty mug");
        helper.succeed();
    }

    private static List<VesselItem> emptyVessels() {
        return List.of(ModCoffee.EMPTY_CUP.get(), ModCoffee.EMPTY_GLASS.get(), ModCoffee.EMPTY_MUG.get(), ModCoffee.EMPTY_TUMBLER.get());
    }

    private static void assertCraft(GameTestHelper helper, List<ItemStack> slots, Item expected) {
        var level = helper.getLevel();
        var input = CraftingInput.of(3, slots.size() / 3, slots);
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
        var result = recipe.value().assemble(input, level.registryAccess());
        helper.assertTrue(result.is(expected) && result.getCount() == 1, "Recipe should yield one " + expected);
    }
}
