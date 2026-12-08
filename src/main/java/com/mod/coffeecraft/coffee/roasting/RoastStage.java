package com.mod.coffeecraft.coffee.roasting;

import net.minecraft.util.StringRepresentable;

public enum RoastStage implements StringRepresentable {
    EMPTY("empty", null), GREEN("green", null), LIGHT("light", RoastProfile.LIGHT),
    MEDIUM("medium", RoastProfile.MEDIUM), DARK("dark", RoastProfile.DARK), BURNT("burnt", null);

    static final int WINDOW = 120;
    static final int TERMINAL_TICK = 4 * WINDOW;
    final RoastProfile profile;
    private final String name;

    RoastStage(String name, RoastProfile profile) {
        this.name = name;
        this.profile = profile;
    }

    static RoastStage of(int ticks) {
        if (ticks < WINDOW) return GREEN;
        if (ticks < 2 * WINDOW) return LIGHT;
        if (ticks < 3 * WINDOW) return MEDIUM;
        if (ticks < TERMINAL_TICK) return DARK;
        return BURNT;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
