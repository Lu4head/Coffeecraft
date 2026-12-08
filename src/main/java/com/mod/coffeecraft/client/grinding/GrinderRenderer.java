package com.mod.coffeecraft.client.grinding;

import com.mod.coffeecraft.CoffeeCraft;
import com.mod.coffeecraft.coffee.grinding.ElectricGrinderBlockEntity;
import com.mod.coffeecraft.coffee.grinding.GrinderBlock;
import com.mod.coffeecraft.coffee.grinding.GrinderBlockEntity;
import com.mod.coffeecraft.registry.ModGrinders;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = CoffeeCraft.MODID, value = Dist.CLIENT)
public final class GrinderRenderer implements BlockEntityRenderer<GrinderBlockEntity> {
    private static final ModelResourceLocation CRANK = model("coffee_grinder_crank");
    private static final ModelResourceLocation ROTOR = model("electric_grinder_rotor");
    private static final ModelResourceLocation MANUAL_BEANS = model("coffee_grinder_beans");
    private static final ModelResourceLocation ELECTRIC_BEANS = model("electric_grinder_beans");
    private final ModelBlockRenderer modelRenderer;

    public GrinderRenderer(BlockEntityRendererProvider.Context context) {
        modelRenderer = context.getBlockRenderDispatcher().getModelRenderer();
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(CRANK);
        event.register(ROTOR);
        event.register(MANUAL_BEANS);
        event.register(ELECTRIC_BEANS);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModGrinders.MANUAL_TYPE.get(), GrinderRenderer::new);
        event.registerBlockEntityRenderer(ModGrinders.ELECTRIC_TYPE.get(), GrinderRenderer::new);
    }

    @Override
    public void render(GrinderBlockEntity grinder, float partialTick, PoseStack poses, MultiBufferSource buffers,
            int light, int overlay) {
        Level level = grinder.getLevel();
        if (level == null) {
            return;
        }
        BlockState state = grinder.getBlockState();
        boolean electric = grinder instanceof ElectricGrinderBlockEntity;
        poses.pushPose();
        poses.translate(0.5, 0, 0.5);
        // The baked blockstate models are authored facing north.
        poses.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(GrinderBlock.FACING).toYRot()));
        poses.translate(-0.5, 0, -0.5);
        if (state.getValue(GrinderBlock.LOADED)) {
            draw(electric ? ELECTRIC_BEANS : MANUAL_BEANS, poses, buffers, light, overlay);
        }
        if (state.getValue(GrinderBlock.ACTIVE)) {
            int period = electric ? 5 : 20;
            float ticks = grinder.getAnimationTicks(level.getGameTime(), partialTick);
            poses.translate(0.5, 0, 0.5);
            poses.mulPose(Axis.YP.rotationDegrees(-360 * (ticks % period) / period));
            poses.translate(-0.5, 0, -0.5);
        }
        draw(electric ? ROTOR : CRANK, poses, buffers, light, overlay);
        poses.popPose();
    }

    private void draw(ModelResourceLocation id, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(id);
        modelRenderer.renderModel(poses.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null, model,
                1, 1, 1, light, overlay);
    }

    private static ModelResourceLocation model(String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(CoffeeCraft.MODID, "block/grinding/" + path));
    }
}
