package com.mod.coffeecraft.coffee.roasting;

import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class RoastedBeanItem extends Item {
    public RoastedBeanItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        RoastProfile profile = stack.get(ModRoaster.ROAST_PROFILE);
        return profile == null ? super.getName(stack) : Component.translatable(
                "item.coffeecraft.roasted_coffee_bean." + profile.getSerializedName());
    }
}
