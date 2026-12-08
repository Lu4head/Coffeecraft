package com.mod.coffeecraft;

import com.mod.coffeecraft.registry.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(CoffeeCraft.MODID)
public class CoffeeCraft {
    public static final String MODID = "coffeecraft";

    public CoffeeCraft(IEventBus modBus) {
        ModCoffee.register(modBus);
        ModCoffeeWood.register(modBus);
        ModGrinders.register(modBus);
        ModRoaster.register(modBus);
        ModEspresso.register(modBus);
        ModKettle.register(modBus);
        ModSounds.SOUNDS.register(modBus);
    }
}
