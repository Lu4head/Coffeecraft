package com.mod.coffeecraft.coffee.drink;

import com.mod.coffeecraft.registry.ModCoffee;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public record DrinkPortion(String beverage, String quality, int sips) {
    public static final DrinkPortion BREWED = new DrinkPortion("pour_over", "common", 1);
    public record Serving(ItemStack vessel, int dosesLeft) {}

    public boolean canServe(ItemStack source) {
        if (sips <= 0 || source.isEmpty() || !(source.getItem() instanceof VesselItem vessel)) {
            return false;
        }
        if (!(vessel instanceof CoffeeCupItem)) {
            return true;
        }
        DrinkPortion current = source.getOrDefault(ModCoffee.DRINK, BREWED);
        return current.sips < vessel.capacity() && beverage.equals(current.beverage) && quality.equals(current.quality);
    }

    /** On success, removes one vessel from the input stack and returns it filled. */
    public Optional<Serving> serveOne(ItemStack source) {
        if (!canServe(source)) {
            return Optional.empty();
        }
        VesselItem vessel = (VesselItem) source.getItem();
        int balance = vessel instanceof CoffeeCupItem ? source.getOrDefault(ModCoffee.DRINK, BREWED).sips : 0;
        var filled = switch (vessel.capacity()) {
            case 1 -> ModCoffee.COFFEE_CUP;
            case 2 -> ModCoffee.COFFEE_GLASS;
            case 3 -> ModCoffee.COFFEE_MUG;
            case 4 -> ModCoffee.COFFEE_TUMBLER;
            default -> throw new IllegalStateException("Unknown vessel capacity " + vessel.capacity());
        };
        ItemStack result = source.transmuteCopy(filled.get(), 1);
        result.set(ModCoffee.DRINK, new DrinkPortion(beverage, quality, balance + 1));
        source.shrink(1);
        return Optional.of(new Serving(result, sips - 1));
    }

    public static final Codec<DrinkPortion> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("beverage").forGetter(DrinkPortion::beverage),
            Codec.STRING.fieldOf("quality").forGetter(DrinkPortion::quality),
            Codec.intRange(1, 4).fieldOf("sips").forGetter(DrinkPortion::sips)
    ).apply(instance, DrinkPortion::new));
}
