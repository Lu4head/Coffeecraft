package com.mod.coffeecraft.coffee.drink;

import com.mod.coffeecraft.registry.ModCoffee;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class VesselItem extends Item {
    private final int capacity;

    public VesselItem(Properties properties, int capacity) {
        super(properties);
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int sips = this instanceof CoffeeCupItem ? stack.getOrDefault(ModCoffee.DRINK, DrinkPortion.BREWED).sips() : 0;
        tooltip.add(Component.translatable("tooltip.coffeecraft.sips", sips, capacity));
    }
}
