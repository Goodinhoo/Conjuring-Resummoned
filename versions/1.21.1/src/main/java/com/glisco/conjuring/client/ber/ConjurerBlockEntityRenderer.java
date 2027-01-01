package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.conjurer.ConjurerBlockEntity;
import com.glisco.conjuring.blocks.conjurer.ConjurerLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ConjurerBlockEntityRenderer implements BlockEntityRenderer<ConjurerBlockEntity> {

    private final EntityRenderDispatcher entityRenderer;

    public ConjurerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.getEntityRenderer();
    }

    @Override
    public void render(ConjurerBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!blockEntity.isActive()) return;

        ConjurerLogic logic = blockEntity.getLogic();
        Level level = blockEntity.getLevel();
        if (level == null) return;

        Entity entity = logic.getRenderedEntity(level);
        if (entity == null) return;

        float tickDelta = partialTicks;
        if (!logic.isPlayerInRange(level, blockEntity.getBlockPos())) {
            tickDelta = 0;
        }

        float scale = 0.53125F;
        float maxLength = Math.max(entity.getBbWidth(), entity.getBbHeight());
        if ((double) maxLength > 1.0D) {
            scale /= maxLength;
        }

        float spin = (float) Mth.lerp(tickDelta, logic.method_8279(), logic.method_8278()) * 10.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.translate(0.0D, 0.4000000059604645D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(spin));
        poseStack.translate(0.0D, -0.20000000298023224D, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-30.0F));
        poseStack.scale(scale, scale, scale);
        this.entityRenderer.render(entity, 0.0D, 0.0D, 0.0D, 0.0F, tickDelta, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
