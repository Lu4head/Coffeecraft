package com.mod.coffeecraft.coffee.roasting;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RoasterMenu extends AbstractContainerMenu {
    private final Container inventory;
    private final ContainerData data;

    public RoasterMenu(int id, Inventory player) {
        this(id, player, new SimpleContainer(2), new SimpleContainerData(2));
    }

    RoasterMenu(int id, Inventory player, Container inventory, ContainerData data) {
        super(ModRoaster.MENU.get(), id);
        this.inventory = inventory;
        this.data = data;
        addSlot(new Slot(inventory, 0, 24, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return data.get(0) == 0 && stack.is(ModCoffee.GREEN_BEAN.get());
            }

            @Override
            public int getMaxStackSize() {
                return RoasterBlockEntity.CAPACITY;
            }
        });
        addSlot(new Slot(inventory, 1, 24, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return RoasterBlockEntity.fuelTicks(stack) > 0;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(player, 9 + row * 9 + col, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(player, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    public RoastStage stage() {
        return getSlot(0).hasItem() ? RoastStage.of(data.get(0)) : RoastStage.EMPTY;
    }

    public int heat() {
        return data.get(1);
    }

    public float stageProgress() {
        return stage() == RoastStage.BURNT ? 1 : (data.get(0) % RoastStage.WINDOW) / (float) RoastStage.WINDOW;
    }

    @Override
    public boolean stillValid(Player player) {
        return inventory.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot source = getSlot(index);
        ItemStack stack = source.getItem();
        ItemStack original = stack.copy();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int dest = stack.is(ModCoffee.GREEN_BEAN.get()) ? 0 : 1;
            if (!getSlot(dest).mayPlace(stack) || !moveItemStackTo(stack, dest, dest + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        source.onTake(player, stack);
        return original;
    }
}
