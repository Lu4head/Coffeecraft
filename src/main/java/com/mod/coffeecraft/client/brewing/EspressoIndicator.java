package com.mod.coffeecraft.client.brewing;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.espresso.EspressoMachineBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = CoffeeCraft.MODID, value = Dist.CLIENT)
public final class EspressoIndicator {
    private static final String MESSAGE = "message.coffeecraft.espresso.";
    private static final int WIDTH = 132;

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Post event) {
        var client = Minecraft.getInstance();
        if (client.options.hideGui || client.level == null || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK
                || !(client.level.getBlockEntity(hit.getBlockPos()) instanceof EspressoMachineBlockEntity machine)) {
            return;
        }
        var gui = event.getGuiGraphics();
        int center = gui.guiWidth() / 2;
        int y = gui.guiHeight() / 2 + 13;
        switch (machine.phase()) {
            case IDLE -> { }
            case EXTRACTING -> {
                if (machine.regulated()) {
                    drawPressure(gui, machine.activeTicks(), center, y);
                } else {
                    drawLabel(client, gui, Component.translatable(MESSAGE + "brewing"), center, y);
                }
            }
            case READY -> drawResult(client, gui, machine, "remove_vessel", center, y);
            case AWAITING_VESSEL -> drawResult(client, gui, machine, "replace_vessel", center, y);
        }
    }

    private static void drawResult(Minecraft client, GuiGraphics gui, EspressoMachineBlockEntity machine,
            String instruction, int center, int y) {
        drawLabel(client, gui, Component.translatable(MESSAGE + machine.resultMessage()), center, y);
        drawLabel(client, gui, Component.translatable(MESSAGE + instruction), center, y + 14);
    }

    private static void drawLabel(Minecraft client, GuiGraphics gui, Component text, int center, int y) {
        int width = client.font.width(text);
        gui.fill(center - width / 2 - 4, y - 2, center + (width + 1) / 2 + 4, y + 10, 0xD0201712);
        gui.drawCenteredString(client.font, text, center, y, 0xFFF3E5);
    }

    private static void drawPressure(GuiGraphics gui, int ticks, int center, int y) {
        int left = center - WIDTH / 2;
        int first = pressurePosition(EspressoMachineBlockEntity.WINDOW_START);
        int after = pressurePosition(EspressoMachineBlockEntity.WINDOW_END);
        int needle = left + pressurePosition(ticks);
        gui.fill(left - 3, y - 4, left + WIDTH + 3, y + 11, 0xE6201712);
        gui.fill(left, y, left + WIDTH, y + 7, 0xFF8B5550);
        gui.fill(left + first, y, left + after, y + 7, 0xFF5F9961);
        gui.fill(needle, y - 2, needle + 1, y + 9, 0xFFFFFFFF);
    }

    private static int pressurePosition(int ticks) {
        return ticks * (WIDTH - 1) / EspressoMachineBlockEntity.REGULATED_END;
    }
}
