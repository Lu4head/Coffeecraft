package com.mod.coffeecraft.coffee.roasting;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum RoastProfile implements StringRepresentable {
    LIGHT("light"), MEDIUM("medium"), DARK("dark");

    public static final Codec<RoastProfile> CODEC = StringRepresentable.fromEnum(RoastProfile::values);
    private final String name;

    RoastProfile(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
