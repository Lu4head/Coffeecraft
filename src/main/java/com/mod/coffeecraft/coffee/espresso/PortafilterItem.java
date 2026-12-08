package com.mod.coffeecraft.coffee.espresso;

import com.mod.coffeecraft.coffee.grinding.GrindSetting;
import com.mod.coffeecraft.coffee.grinding.GroundCoffeeItem;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModEspresso;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public final class PortafilterItem extends Item {
    public PortafilterItem(Properties properties) {
        super(properties);
    }

    static boolean isFineGrounds(ItemStack stack) {
        return stack.is(ModCoffee.GROUND_COFFEE.get()) && GroundCoffeeItem.settingOf(stack) == GrindSetting.FINE;
    }

    static ItemStack grounds(ItemStack filter) {
        return filter.getOrDefault(ModEspresso.FILTER_GROUNDS, ItemContainerContents.EMPTY).copyOne();
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack filter, ItemStack carried, Slot slot, ClickAction action,
            Player player, SlotAccess cursor) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        ItemStack grounds = grounds(filter);
        if (carried.is(ModCoffee.GROUND_COFFEE.get())) {
            if (grounds.isEmpty() && isFineGrounds(carried)) {
                filter.set(ModEspresso.FILTER_GROUNDS, ItemContainerContents.fromItems(List.of(carried.split(1))));
                slot.setChanged();
            }
            return true;
        }
        if (!grounds.isEmpty() && carried.isEmpty() && cursor.set(grounds)) {
            filter.remove(ModEspresso.FILTER_GROUNDS);
            slot.setChanged();
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ItemStack grounds = grounds(stack);
        tooltip.add(Component.translatable(grounds.isEmpty() ? "tooltip.coffeecraft.portafilter.empty"
                : "tooltip.coffeecraft.portafilter.loaded"));
        if (!grounds.isEmpty()) {
            grounds.getItem().appendHoverText(grounds, context, tooltip, flag);
        }
    }
}
