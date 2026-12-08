package com.mod.coffeecraft.coffee.grinding;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum GrindSetting implements StringRepresentable {
    FINE("fine"), MEDIUM_FINE("medium_fine"), MEDIUM("medium"), COARSE("coarse");

    public static final StringRepresentable.EnumCodec<GrindSetting> CODEC = StringRepresentable.fromEnum(GrindSetting::values);
    private final String name;

    GrindSetting(String name) {
        this.name = name;
    }

    public GrindSetting next() {
        return switch (this) {
            case FINE -> MEDIUM_FINE;
            case MEDIUM_FINE -> MEDIUM;
            case MEDIUM -> COARSE;
            case COARSE -> FINE;
        };
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Component displayName() {
        return Component.translatable("grind.coffeecraft." + name);
    }
}
