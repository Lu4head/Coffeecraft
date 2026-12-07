package com.mod.coffeecraft.coffee.drink;

import com.mod.coffeecraft.registry.ModCoffee;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public final class CoffeeCupItem extends Item {
    public CoffeeCupItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity drinker) {
        ItemStack remaining = super.finishUsingItem(stack, level, drinker);
        if (drinker instanceof Player player && player.hasInfiniteMaterials()) {
            return remaining;
        }
        ItemStack emptyCup = new ItemStack(ModCoffee.EMPTY_CUP.get());
        if (remaining.isEmpty()) {
            return emptyCup;
        }
        if (!level.isClientSide && drinker instanceof Player player) {
            player.getInventory().placeItemBackInInventory(emptyCup);
        }
        return remaining;
    }
}
