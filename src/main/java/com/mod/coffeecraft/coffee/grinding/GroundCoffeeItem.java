package com.mod.coffeecraft.coffee.grinding;

import com.mod.coffeecraft.registry.ModGrinders;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class GroundCoffeeItem extends Item {
    public GroundCoffeeItem(Properties properties) {
        super(properties);
    }

    public static GrindSetting settingOf(ItemStack stack) {
        return stack.getOrDefault(ModGrinders.GRIND_SETTING, GrindSetting.MEDIUM);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coffeecraft.grind", settingOf(stack).displayName()));
        var roast = stack.get(ModRoaster.ROAST_PROFILE);
        tooltip.add(Component.translatable(roast == null ? "tooltip.coffeecraft.conventional_roast"
                : "roaster.coffeecraft." + roast.getSerializedName()));
    }
}
