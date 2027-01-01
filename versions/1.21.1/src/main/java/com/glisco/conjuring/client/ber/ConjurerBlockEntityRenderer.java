package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.conjurer.ConjurerBlockEntity;
import com.glisco.conjuring.blocks.conjurer.ConjurerLogic;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ConjurerBlockEntityRenderer implements BlockEntityRenderer<ConjurerBlockEntity, ConjurerBlockEntityRenderer.State> {

    private final EntityRenderDispatcher entityRenderDispatcher;

    public ConjurerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.entityRenderer();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ConjurerBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.entity = null;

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

        EntityRenderState renderState = this.entityRenderDispatcher.extractEntity(entity, tickDelta);
        renderState.lightCoords = state.lightCoords;
        state.entity = renderState;
        state.spin = (float) Mth.lerp(tickDelta, logic.method_8279(), logic.method_8278()) * 10.0F;
        state.scale = scale;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.entity == null) return;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.translate(0.0D, 0.4000000059604645D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.spin));
        poseStack.translate(0.0D, -0.20000000298023224D, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-30.0F));
        poseStack.scale(state.scale, state.scale, state.scale);
        this.entityRenderDispatcher.submit(state.entity, camera, 0.0D, 0.0D, 0.0D, poseStack, submitNodeCollector);
        poseStack.popPose();
    }

    public static class State extends BlockEntityRenderState {
        public @Nullable EntityRenderState entity;
        public float spin;
        public float scale = 0.53125F;
    }
}
