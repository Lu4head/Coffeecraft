package com.mod.coffeecraft.registry;

import com.mod.coffeecraft.CoffeeCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// Sons próprios do mod (arquivos em assets/coffeecraft/sounds).
public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, CoffeeCraft.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CUP_PLACE = register("cup_place");
    public static final DeferredHolder<SoundEvent, SoundEvent> ADD_GROUNDS = register("add_grounds");
    public static final DeferredHolder<SoundEvent, SoundEvent> POUR_WATER = register("pour_water");
    public static final DeferredHolder<SoundEvent, SoundEvent> DRIP = register("drip");
    public static final DeferredHolder<SoundEvent, SoundEvent> READY = register("ready");


    public static final DeferredHolder<SoundEvent, SoundEvent> BUBBLE = register("bubble");


    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, name)));
    }
}
