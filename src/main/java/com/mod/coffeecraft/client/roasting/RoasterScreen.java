package com.mod.coffeecraft.client.roasting;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.roasting.RoastStage;
import com.mod.coffeecraft.coffee.roasting.RoasterMenu;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = CoffeeCraft.MODID, value = Dist.CLIENT)
public class RoasterScreen extends AbstractContainerScreen<RoasterMenu> {
    private static final ResourceLocation PANEL = ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final ResourceLocation FIRE = ResourceLocation.withDefaultNamespace("container/furnace/lit_progress");

    public RoasterScreen(RoasterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        event.register(ModRoaster.MENU.get(), RoasterScreen::new);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        gui.blit(PANEL, x, y, 0, 0, imageWidth, imageHeight);
        gui.fill(x + 5, y + 15, x + imageWidth - 5, y + 71, 0xFFC6C6C6);
        gui.blit(PANEL, x + 23, y + 16, 55, 16, 18, 54);
        if (menu.heat() > 0) gui.blitSprite(FIRE, x + 25, y + 36, 14, 14);
        int barX = x + 51;
        gui.fill(barX, y + 36, barX + 112, y + 42, 0xFF65574C);
        int progress = Math.round(110 * menu.stageProgress());
        gui.fill(barX + 1, y + 37, barX + 1 + progress, y + 41, 0xFFF5BC79);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        super.renderLabels(gui, mouseX, mouseY);
        RoastStage stage = menu.stage();
        gui.drawString(font, Component.translatable("roaster.coffeecraft." + stage.getSerializedName()), 51, 22, 0x30251F, false);
        if (menu.heat() > 0) {
            gui.drawString(font, Component.translatable("roaster.coffeecraft.heat", (menu.heat() + 19) / 20),
                    51, 51, 0x49372D, false);
        } else if (stage != RoastStage.EMPTY && stage != RoastStage.BURNT) {
            gui.drawString(font, Component.translatable("roaster.coffeecraft.needs_fuel"), 51, 51, 0x49372D, false);
        }
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }
}
