package com.mod.coffeecraft.client.roasting;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.roasting.RoastStage;
import com.mod.coffeecraft.coffee.roasting.RoasterBlock;
import com.mod.coffeecraft.registry.ModCoffee;
import com.mod.coffeecraft.registry.ModRoaster;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = CoffeeCraft.MODID, value = Dist.CLIENT)
public final class RoasterIndicator {
    @SubscribeEvent
    public static void drawStage(RenderGuiEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.options.hideGui || client.level == null || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState state = client.level.getBlockState(hit.getBlockPos());
        if (!state.hasProperty(RoasterBlock.STAGE)) return;
        RoastStage stage = state.getValue(RoasterBlock.STAGE);
        Component text = Component.translatable("roaster.coffeecraft." + stage.getSerializedName());
        int color = switch (stage) {
            case EMPTY -> 0xEEEEEE;
            case GREEN -> 0xACEC91;
            case LIGHT -> 0xFFE0A1;
            case MEDIUM -> 0xFFB472;
            case DARK -> 0xE79279;
            case BURNT -> 0xC3B8B6;
        };
        var gui = event.getGuiGraphics();
        int center = gui.guiWidth() / 2;
        int y = gui.guiHeight() / 2 + 12;
        int width = client.font.width(text);
        gui.fill(center - width / 2 - 4, y - 3, center + (width + 1) / 2 + 4, y + client.font.lineHeight + 2, 0xD0201712);
        gui.drawCenteredString(client.font, text, center, y, color);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> 0xFF484349, ModRoaster.BURNT_BEAN.get());
        event.register((stack, tint) -> {
            var profile = stack.get(ModRoaster.ROAST_PROFILE);
            if (profile == null) return -1;
            return switch (profile) {
                case LIGHT -> 0xFFFFE8BA;
                case MEDIUM -> 0xFFE6B388;
                case DARK -> 0xFF956D66;
            };
        }, ModCoffee.ROASTED_BEAN.get());
    }
}
