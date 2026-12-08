package com.mod.coffeecraft.coffee.drink;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

public final class CoffeeCupItem extends VesselItem {
    private final Supplier<VesselItem> empty;

    public CoffeeCupItem(Properties properties, int capacity, Supplier<VesselItem> empty) {
        super(properties, capacity);
        this.empty = empty;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        var portion = stack.getOrDefault(ModCoffee.DRINK, DrinkPortion.BREWED);
        if (portion.beverage().equals("espresso")) {
            tooltip.add(Component.translatable(portion.quality().equals("premium")
                    ? "tooltip.coffeecraft.espresso.premium" : "tooltip.coffeecraft.espresso.common"));
            return;
        }
        var profile = stack.get(ModRoaster.ROAST_PROFILE);
        tooltip.add(Component.translatable(profile == null ? "tooltip.coffeecraft.conventional_roast"
                : "roaster.coffeecraft." + profile.getSerializedName()));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity drinker) {
        if (level.isClientSide) {
            return stack;
        }
        // Apply vanilla food effects and statistics to a single serving.
        super.finishUsingItem(stack.copyWithCount(1), level, drinker);
        if (drinker instanceof Player player && player.hasInfiniteMaterials()) {
            return stack;
        }
        var portion = stack.getOrDefault(ModCoffee.DRINK, DrinkPortion.BREWED);
        if (portion.sips() > 1) {
            stack.set(ModCoffee.DRINK, new DrinkPortion(portion.beverage(), portion.quality(), portion.sips() - 1));
            return stack;
        }
        ItemStack result = stack.transmuteCopy(empty.get(), 1);
        result.remove(ModCoffee.DRINK);
        result.remove(ModRoaster.ROAST_PROFILE);
        stack.shrink(1);
        if (!stack.isEmpty() && drinker instanceof Player player) {
            player.getInventory().placeItemBackInInventory(result);
            return stack;
        }
        return result;
    }
}
