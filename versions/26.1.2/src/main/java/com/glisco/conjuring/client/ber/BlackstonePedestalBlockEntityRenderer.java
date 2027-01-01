package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.BlackstonePedestalBlockEntity;
import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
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

public class BlackstonePedestalBlockEntityRenderer implements BlockEntityRenderer<BlackstonePedestalBlockEntity, BlackstonePedestalBlockEntityRenderer.State> {

    private final ItemModelResolver itemModelResolver;

    public BlackstonePedestalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlackstonePedestalBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.active = blockEntity.isActive();

        ItemStack item = blockEntity.getItem();
        if (!item.isEmpty()) {
            this.itemModelResolver.updateForTopItem(state.item, item, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        } else {
            state.item.clear();
        }

        state.lightAbove = blockEntity.getLevel() != null
                ? LevelRenderer.getLightCoords(blockEntity.getLevel(), blockEntity.getBlockPos().above())
                : 15728880;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.item.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 1.25, 0.5);
            poseStack.scale(0.75f, 0.75f, 0.75f);
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (System.currentTimeMillis() / 20d % 360d)));
            state.item.submit(poseStack, submitNodeCollector, state.lightAbove, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }

        if (!state.item.isEmpty() || state.active) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null && level.getRandom().nextDouble() > (state.active ? 0.85 : 0.95)) {
                ParticleOptions particle = state.active ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE;
                ClientParticles.spawnWithOffsetFromBlock(particle, level, state.blockPos, new Vec3(0.5, 1.35, 0.5), 0.25);
            }
        }
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public int lightAbove = 15728880;
        public boolean active;
    }
}
