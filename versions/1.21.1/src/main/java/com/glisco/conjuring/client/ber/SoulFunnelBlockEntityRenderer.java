package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.SoulFunnelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SoulFunnelBlockEntityRenderer implements BlockEntityRenderer<SoulFunnelBlockEntity> {

    private final ItemRenderer itemRenderer;

    public SoulFunnelBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SoulFunnelBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack item = blockEntity.getItem();
        if (item.isEmpty()) return;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.45 + (float) 1.5 * Math.sin(Math.PI * ((float) (System.currentTimeMillis() / 20d % 200d)) / 100f) / 50f, 0.405);
        poseStack.scale(0.75f, 0.75f, 0.75f);
        poseStack.mulPose(Axis.XP.rotationDegrees(90f));
        this.itemRenderer.renderStatic(item, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, blockEntity.getLevel(), 0);
        poseStack.popPose();

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || level.getRandom().nextDouble() <= 0.95) return;

        ParticleOptions particle = blockEntity.onCooldown() ? ParticleTypes.SMOKE : ParticleTypes.WITCH;
        BlockPos pos = blockEntity.getBlockPos();
        level.addParticle(particle,
                pos.getX() + 0.5, pos.getY() + blockEntity.getItemHeight(), pos.getZ() + 0.5,
                0, 0, 0);
    }
}
