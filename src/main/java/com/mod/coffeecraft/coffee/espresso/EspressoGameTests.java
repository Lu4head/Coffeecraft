package com.mod.coffeecraft.coffee.espresso;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.drink.DrinkPortion;
import com.mod.coffeecraft.coffee.grinding.GrindSetting;
import com.mod.coffeecraft.coffee.roasting.RoastProfile;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModEspresso;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModKettle;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CoffeeCraft.MODID)
@PrefixGameTestTemplate(false)
public class EspressoGameTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);
    private static final ResourceLocation STAMP = ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "espresso_test");

    @GameTest(template = "brewing_test")
    public static void craftEspressoEquipmentInSurvival(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setGameMode(GameType.SURVIVAL);
            helper.setBlock(POS, Blocks.CRAFTING_TABLE);
            Item i = Items.IRON_INGOT;
            Item c = Items.COPPER_INGOT;
            Item e = Items.AIR;
            craft(helper, player, ModEspresso.MACHINE_ITEM.get(), i, c, i, c, e, c, i, i, i);
            craft(helper, player, ModEspresso.PORTAFILTER.get(), e, i, i, e, c, i);
            craft(helper, player, ModEspresso.REGULATOR.get(), c, Items.REDSTONE, c, e, Items.COMPARATOR);
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void installRegulatorOnceAcrossReloadAndRecoverItOnBreak(GameTestHelper helper) {
        helper.setBlock(POS, ModEspresso.MACHINE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, player, new ItemStack(ModEspresso.REGULATOR.get(), 2));
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Installation should cost one regulator");
        use(helper, player, player.getMainHandItem());
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "A second regulator must stay in hand");
        reload(helper);
        use(helper, player, player.getMainHandItem());
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Reload must preserve the installation");
        helper.setBlock(POS, Blocks.AIR);
        helper.assertItemEntityCountIs(ModEspresso.REGULATOR.get(), POS, 2, 1);
        helper.succeed();
    }

    @GameTest(template = "brewing_test", timeoutTicks = 390)
    public static void furnaceAndFineGrinderProduceBasicEspresso(GameTestHelper helper) {
        var player = place(helper);
        BlockPos furnacePos = POS.west();
        BlockPos grinderPos = POS.east();
        helper.setBlock(furnacePos, Blocks.FURNACE);
        Container furnace = helper.getBlockEntity(furnacePos);
        furnace.setItem(0, new ItemStack(ModCoffee.GREEN_BEAN.get()));
        furnace.setItem(1, new ItemStack(Items.COAL));
        helper.setBlock(grinderPos.below(), Blocks.BARREL);
        helper.setBlock(grinderPos, ModGrinders.MANUAL.get());
        helper.useBlock(grinderPos, player);
        helper.useBlock(grinderPos, player);
        helper.runAfterDelay(210, () -> {
            ItemStack bean = furnace.removeItem(2, 1);
            helper.assertTrue(bean.is(ModCoffee.ROASTED_BEAN.get()) && !bean.has(ModRoaster.ROAST_PROFILE),
                    "Furnace must yield conventional roast");
            player.setItemInHand(InteractionHand.MAIN_HAND, bean);
            helper.useBlock(grinderPos, player);
            helper.useBlock(grinderPos, player);
        });
        helper.runAfterDelay(245, () -> {
            Container barrel = helper.getBlockEntity(grinderPos.below());
            ItemStack ground = barrel.removeItem(0, 1);
            helper.assertTrue(PortafilterItem.isFineGrounds(ground), "Grinder must yield fine coffee");
            assemble(helper, player, loadFilter(helper, player, ground), new ItemStack(ModCoffee.EMPTY_CUP.get()));
            use(helper, player, ItemStack.EMPTY);
            helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.EXTRACTING,
                    "A valid assembly should start");
        });
        helper.runAfterDelay(355, () -> {
            retrieve(helper, player);
            assertPortion(helper, inventoryItem(player, ModCoffee.COFFEE_CUP.get()), "common", 1);
            helper.succeed();
        });
    }

    @GameTest(template = "brewing_test")
    public static void incompleteAssemblyAndFullVesselPreserveInputs(GameTestHelper helper) {
        var player = place(helper);
        use(helper, player, ItemStack.EMPTY);
        assertIdle(helper, "Without water");
        use(helper, player, new ItemStack(ModKettle.WATER_ITEM.get()));
        use(helper, player, ItemStack.EMPTY);
        assertIdle(helper, "Without a filter");
        use(helper, player, new ItemStack(ModEspresso.PORTAFILTER.get()));
        use(helper, player, ItemStack.EMPTY);
        assertIdle(helper, "Without fine grounds");
        retrieve(helper, player);
        ItemStack filter = loadFilter(helper, player, grounds(RoastProfile.MEDIUM));
        use(helper, player, filter);
        use(helper, player, ItemStack.EMPTY);
        assertIdle(helper, "Without a vessel");
        ItemStack full = mug(EspressoMachineBlockEntity.COMMON, 3);
        use(helper, player, full);
        use(helper, player, ItemStack.EMPTY);
        assertIdle(helper, "With a full vessel");
        retrieve(helper, player);
        ItemStack recoveredMug = inventoryItem(player, ModCoffee.COFFEE_MUG.get());
        assertPortion(helper, recoveredMug, "common", 3);
        helper.assertTrue(STAMP.equals(recoveredMug.get(ModCoffee.STAMP)), "Recovery must preserve the stamp");
        retrieve(helper, player);
        var loaded = player.getInventory().items.stream().filter(s -> s.has(ModEspresso.FILTER_GROUNDS))
                .findFirst().orElseThrow();
        helper.assertTrue(ItemStack.matches(unloadFilter(player, loaded), grounds(RoastProfile.MEDIUM)),
                "Unloading should recover the original fine coffee exactly");
        use(helper, player, new ItemStack(ModKettle.EMPTY_ITEM.get()));
        helper.assertTrue(player.getMainHandItem().is(ModKettle.WATER_ITEM.get()), "The tank should still hold one load");
        use(helper, player, new ItemStack(ModKettle.EMPTY_ITEM.get()));
        helper.assertTrue(player.getMainHandItem().is(ModKettle.EMPTY_ITEM.get()), "A second drain cannot create water");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void doubleStartAndReloadFinishExactlyOneBasicDose(GameTestHelper helper) {
        var first = place(helper);
        var second = helper.makeMockPlayer(GameType.SURVIVAL);
        assemble(helper, first, loadFilter(helper, first, grounds(RoastProfile.MEDIUM)),
                new ItemStack(ModCoffee.EMPTY_CUP.get()));
        use(helper, first, ItemStack.EMPTY);
        use(helper, second, ItemStack.EMPTY);
        retrieve(helper, second);
        use(helper, second, new ItemStack(ModKettle.WATER_ITEM.get()));
        helper.assertTrue(second.getMainHandItem().is(ModKettle.WATER_ITEM.get()), "The tank must be locked");
        advance(helper, 35);
        reload(helper);
        var restored = machine(helper);
        var saved = restored.saveWithoutMetadata(helper.getLevel().registryAccess());
        helper.assertTrue(restored.phase() == EspressoMachineBlockEntity.Phase.EXTRACTING && restored.activeTicks() == 35
                && !saved.getBoolean("water") && saved.contains("committed_grounds") && saved.contains("vessel"),
                "Reload must resume the reserved inputs at the saved tick");
        var update = restored.getUpdateTag(helper.getLevel().registryAccess());
        helper.assertTrue(update.getString("phase").equals("extracting") && update.getInt("active_ticks") == 35,
                "A newly tracking client should see the active phase and pressure");
        advance(helper, EspressoMachineBlockEntity.BASIC_END - 35);
        retrieve(helper, first);
        retrieve(helper, second);
        assertPortion(helper, inventoryItem(first, ModCoffee.COFFEE_CUP.get()), "common", 1);
        helper.assertTrue(second.getInventory().countItem(ModCoffee.COFFEE_CUP.get()) == 0, "Only one cup is available");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void breakingDuringCycleReturnsOnlyUnchangedVesselAndSpentFilter(GameTestHelper helper) {
        var player = place(helper);
        assemble(helper, player, loadFilter(helper, player, grounds(null)), mug(EspressoMachineBlockEntity.COMMON, 1));
        use(helper, player, ItemStack.EMPTY);
        advance(helper, 25);
        helper.setBlock(POS, Blocks.AIR);
        assertPortion(helper, drop(helper, ModCoffee.COFFEE_MUG.get()), "common", 1);
        helper.assertTrue(!drop(helper, ModEspresso.PORTAFILTER.get()).has(ModEspresso.FILTER_GROUNDS),
                "Committed grounds must not return on break");
        helper.assertItemEntityCountIs(ModCoffee.GROUND_COFFEE.get(), POS, 2, 0);
        helper.assertItemEntityCountIs(ModKettle.WATER_ITEM.get(), POS, 2, 0);
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void breakingReadyMachineDropsExactlyOneCompletedVessel(GameTestHelper helper) {
        var player = place(helper);
        assemble(helper, player, loadFilter(helper, player, grounds(null)), mug(EspressoMachineBlockEntity.COMMON, 1));
        use(helper, player, ItemStack.EMPTY);
        advance(helper, EspressoMachineBlockEntity.BASIC_END);
        reload(helper);
        helper.setBlock(POS, Blocks.AIR);
        assertPortion(helper, drop(helper, ModCoffee.COFFEE_MUG.get()), "common", 2);
        drop(helper, ModEspresso.PORTAFILTER.get());
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void regulatedWindowBoundariesAndOtherRoastsYieldOneDose(GameTestHelper helper) {
        int start = EspressoMachineBlockEntity.WINDOW_START;
        int end = EspressoMachineBlockEntity.WINDOW_END;
        assertStop(helper, start - 1, RoastProfile.MEDIUM, "early", "common");
        assertStop(helper, start, RoastProfile.MEDIUM, "premium", "premium");
        assertStop(helper, end - 1, RoastProfile.MEDIUM, "premium", "premium");
        assertStop(helper, end, RoastProfile.MEDIUM, "late", "common");
        assertStop(helper, start, RoastProfile.LIGHT, "roast", "common");
        assertStop(helper, start, RoastProfile.DARK, "roast", "common");
        assertStop(helper, start, null, "roast", "common");
        assertStop(helper, EspressoMachineBlockEntity.REGULATED_END, RoastProfile.MEDIUM, "late", "common");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void pendingDoseKeepsAStampedMugIntactAcrossReloadAndSwap(GameTestHelper helper) {
        var player = place(helper);
        use(helper, player, new ItemStack(ModEspresso.REGULATOR.get()));
        assemble(helper, player, loadFilter(helper, player, grounds(RoastProfile.MEDIUM)),
                mug(EspressoMachineBlockEntity.PREMIUM, 1));
        use(helper, player, ItemStack.EMPTY);
        advance(helper, EspressoMachineBlockEntity.WINDOW_START - 1);
        use(helper, player, ItemStack.EMPTY);
        helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.AWAITING_VESSEL,
                "A common dose cannot mix into a premium mug");
        reload(helper);
        use(helper, player, mug(EspressoMachineBlockEntity.PREMIUM, 2));
        assertPortion(helper, player.getMainHandItem(), "premium", 2);
        use(helper, player, new ItemStack(ModKettle.WATER_ITEM.get()));
        helper.assertTrue(player.getMainHandItem().is(ModKettle.WATER_ITEM.get()), "A pending dose blocks another load");
        use(helper, player, new ItemStack(ModCoffee.EMPTY_CUP.get()));
        var previous = inventoryItem(player, ModCoffee.COFFEE_MUG.get());
        assertPortion(helper, previous, "premium", 1);
        helper.assertTrue(STAMP.equals(previous.get(ModCoffee.STAMP)), "The exchanged mug should keep its stamp");
        retrieve(helper, player);
        var second = helper.makeMockPlayer(GameType.SURVIVAL);
        retrieve(helper, second);
        assertPortion(helper, inventoryItem(player, ModCoffee.COFFEE_CUP.get()), "common", 1);
        helper.assertTrue(second.getInventory().countItem(ModCoffee.COFFEE_CUP.get()) == 0,
                "Only one pending dose should be served");
        assertIdle(helper, "After collecting the served dose");
        helper.succeed();
    }

    @GameTest(template = "brewing_test")
    public static void breakingPendingPremiumPreservesCommonMugAndDropsOneRegulator(GameTestHelper helper) {
        var player = place(helper);
        use(helper, player, new ItemStack(ModEspresso.REGULATOR.get()));
        assemble(helper, player, loadFilter(helper, player, grounds(RoastProfile.MEDIUM)),
                mug(EspressoMachineBlockEntity.COMMON, 2));
        use(helper, player, ItemStack.EMPTY);
        advance(helper, EspressoMachineBlockEntity.WINDOW_START);
        use(helper, player, ItemStack.EMPTY);
        helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.AWAITING_VESSEL,
                "A premium dose cannot mix into a common mug");
        reload(helper);
        helper.setBlock(POS, Blocks.AIR);
        var previous = drop(helper, ModCoffee.COFFEE_MUG.get());
        assertPortion(helper, previous, "common", 2);
        helper.assertTrue(STAMP.equals(previous.get(ModCoffee.STAMP)), "Breaking should preserve the mug stamp");
        helper.assertTrue(!drop(helper, ModEspresso.PORTAFILTER.get()).has(ModEspresso.FILTER_GROUNDS),
                "The unused dose should not restore the grounds");
        drop(helper, ModEspresso.REGULATOR.get());
        helper.assertItemEntityCountIs(ModCoffee.COFFEE_CUP.get(), POS, 2, 0);
        helper.succeed();
    }

    private static void assertStop(GameTestHelper helper, int tick, RoastProfile roast, String reason, String quality) {
        helper.setBlock(POS, Blocks.AIR);
        Player first = place(helper);
        Player second = helper.makeMockPlayer(GameType.SURVIVAL);
        use(helper, first, new ItemStack(ModEspresso.REGULATOR.get()));
        assemble(helper, first, loadFilter(helper, first, grounds(roast)), new ItemStack(ModCoffee.EMPTY_CUP.get()));
        use(helper, first, ItemStack.EMPTY);
        use(helper, second, ItemStack.EMPTY);
        helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.EXTRACTING,
                "A second start before the first active tick must not stop the extraction");
        advance(helper, tick);
        if (tick < EspressoMachineBlockEntity.REGULATED_END) {
            use(helper, first, ItemStack.EMPTY);
            use(helper, second, ItemStack.EMPTY);
        }
        helper.assertTrue(machine(helper).resultMessage().equals(reason), "Expected " + reason + " at tick " + tick);
        helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.READY,
                "Two stop commands must leave one dose ready");
        retrieve(helper, first);
        retrieve(helper, second);
        assertPortion(helper, inventoryItem(first, ModCoffee.COFFEE_CUP.get()), quality, 1);
        helper.assertTrue(second.getInventory().countItem(ModCoffee.COFFEE_CUP.get()) == 0, "No duplicate dose");
        retrieve(helper, first);
    }

    private static Player place(GameTestHelper helper) {
        helper.setBlock(POS, ModEspresso.MACHINE.get());
        return helper.makeMockPlayer(GameType.SURVIVAL);
    }

    private static ItemStack grounds(RoastProfile roast) {
        ItemStack coffee = new ItemStack(ModCoffee.GROUND_COFFEE.get());
        coffee.set(ModGrinders.GRIND_SETTING, GrindSetting.FINE);
        if (roast != null) coffee.set(ModRoaster.ROAST_PROFILE, roast);
        return coffee;
    }

    private static ItemStack loadFilter(GameTestHelper helper, Player player, ItemStack grounds) {
        var menu = player.inventoryMenu;
        menu.getSlot(9).set(new ItemStack(ModEspresso.PORTAFILTER.get()));
        menu.setCarried(grounds.copy());
        menu.clicked(9, 1, ClickType.PICKUP, player);
        ItemStack filter = menu.getSlot(9).remove(1);
        helper.assertTrue(menu.getCarried().isEmpty() && ItemStack.matches(PortafilterItem.grounds(filter), grounds),
                "Right-clicking an inventory filter with fine grounds should load one");
        return filter;
    }

    private static ItemStack unloadFilter(Player player, ItemStack loaded) {
        var menu = player.inventoryMenu;
        int slot = player.getInventory().findSlotMatchingItem(loaded);
        menu.getSlot(9).set(player.getInventory().removeItem(slot, 1));
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(9, 1, ClickType.PICKUP, player);
        return menu.getCarried();
    }

    private static void assemble(GameTestHelper helper, Player player, ItemStack filter, ItemStack vessel) {
        use(helper, player, new ItemStack(ModKettle.WATER_ITEM.get()));
        helper.assertTrue(player.getMainHandItem().is(ModKettle.EMPTY_ITEM.get()), "A cold kettle must empty into the tank");
        use(helper, player, filter);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The machine should reserve the filter");
        use(helper, player, vessel);
        helper.assertTrue(player.getMainHandItem().isEmpty(), "The machine should reserve the vessel");
    }

    private static ItemStack mug(DrinkPortion dose, int sips) {
        ItemStack mug = new ItemStack(ModCoffee.COFFEE_MUG.get());
        mug.set(ModCoffee.DRINK, new DrinkPortion(dose.beverage(), dose.quality(), sips));
        mug.set(ModCoffee.STAMP, STAMP);
        return mug;
    }

    private static void retrieve(GameTestHelper helper, Player player) {
        player.setShiftKeyDown(true);
        use(helper, player, ItemStack.EMPTY);
        player.setShiftKeyDown(false);
    }

    private static ItemStack inventoryItem(Player player, Item item) {
        return player.getInventory().items.stream().filter(s -> s.is(item)).findFirst().orElse(ItemStack.EMPTY);
    }

    private static void assertPortion(GameTestHelper helper, ItemStack stack, String quality, int sips) {
        helper.assertTrue(new DrinkPortion("espresso", quality, sips).equals(stack.get(ModCoffee.DRINK)),
                "Expected " + sips + " sip(s) of " + quality + " espresso, got " + stack);
    }

    private static ItemStack drop(GameTestHelper helper, Item item) {
        helper.assertItemEntityCountIs(item, POS, 2, 1);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(2),
                drop -> drop.getItem().is(item)).getFirst().getItem();
    }

    private static void assertIdle(GameTestHelper helper, String context) {
        helper.assertTrue(machine(helper).phase() == EspressoMachineBlockEntity.Phase.IDLE, context + ": should be idle");
    }

    private static EspressoMachineBlockEntity machine(GameTestHelper helper) {
        return helper.getBlockEntity(POS);
    }

    private static void advance(GameTestHelper helper, int ticks) {
        var entity = machine(helper);
        var ticker = ModEspresso.MACHINE.get().getTicker(helper.getLevel(), entity.getBlockState(), ModEspresso.TYPE.get());
        for (int i = 0; i < ticks; i++) {
            ticker.tick(helper.getLevel(), entity.getBlockPos(), entity.getBlockState(), entity);
        }
    }

    private static void craft(GameTestHelper helper, Player player, Item result, Item... ingredients) {
        var table = new CraftingMenu(1, player.getInventory(),
                ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(POS)));
        for (int slot = 0; slot < ingredients.length; slot++) {
            if (ingredients[slot] != Items.AIR) {
                table.getSlot(slot + 1).set(new ItemStack(ingredients[slot]));
            }
        }
        ItemStack crafted = table.quickMoveStack(player, 0);
        helper.assertTrue(crafted.is(result) && crafted.getCount() == 1 && table.getSlot(0).getItem().isEmpty(),
                "The recipe should yield one " + result + " and use its ingredients");
    }

    private static void use(GameTestHelper helper, Player player, ItemStack held) {
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        helper.useBlock(POS, player);
    }

    private static void reload(GameTestHelper helper) {
        var machine = helper.<EspressoMachineBlockEntity>getBlockEntity(POS);
        var level = helper.getLevel();
        var pos = machine.getBlockPos();
        var state = machine.getBlockState();
        var saved = machine.saveWithFullMetadata(level.registryAccess());
        level.removeBlockEntity(pos);
        level.setBlockEntity(BlockEntity.loadStatic(pos, state, saved, level.registryAccess()));
    }
}
