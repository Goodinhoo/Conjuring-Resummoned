package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.SoulFunnelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SoulFunnelBlockEntityRenderer implements BlockEntityRenderer<SoulFunnelBlockEntity, SoulFunnelBlockEntityRenderer.State> {

    private final ItemModelResolver itemModelResolver;

    public SoulFunnelBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SoulFunnelBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.itemHeight = blockEntity.getItemHeight();
        state.onCooldown = blockEntity.onCooldown();

        ItemStack item = blockEntity.getItem();
        if (!item.isEmpty()) {
            this.itemModelResolver.updateForTopItem(state.item, item, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        } else {
            state.item.clear();
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.45 + (float) 1.5 * Math.sin(Math.PI * ((float) (System.currentTimeMillis() / 20d % 200d)) / 100f) / 50f, 0.405);
        poseStack.scale(0.75f, 0.75f, 0.75f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.getRandom().nextDouble() <= 0.95) return;

        ParticleOptions particle = state.onCooldown ? ParticleTypes.SMOKE : ParticleTypes.WITCH;
        level.addParticle(particle,
                state.blockPos.getX() + 0.5, state.blockPos.getY() + state.itemHeight, state.blockPos.getZ() + 0.5,
                0, 0, 0);
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public float itemHeight;
        public boolean onCooldown;
    }
}
