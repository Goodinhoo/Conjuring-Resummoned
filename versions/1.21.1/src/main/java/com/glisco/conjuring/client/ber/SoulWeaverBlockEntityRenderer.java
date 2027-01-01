package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverBlockEntity;
import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class SoulWeaverBlockEntityRenderer implements BlockEntityRenderer<SoulWeaverBlockEntity> {

    private final ItemRenderer itemRenderer;

    public SoulWeaverBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SoulWeaverBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ClientLevel level = Minecraft.getInstance().level;
        ItemStack item = blockEntity.getItem();
        boolean lit = blockEntity.isLit();
        double scale = blockEntity.getShakeScaleFactor();

        if (!item.isEmpty()) {
            int lightAbove = blockEntity.getLevel() != null
                    ? LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().above())
                    : 15728880;

            poseStack.pushPose();

            double xOffset = level == null ? 0 : (level.getRandom().nextDouble() - 0.5d) * scale;
            double yOffset = level == null ? 0 : (level.getRandom().nextDouble() - 0.5d) * scale;
            double zOffset = level == null ? 0 : (level.getRandom().nextDouble() - 0.5d) * scale;

            poseStack.translate(0.5 + xOffset, 1.25 + yOffset + scale, 0.5 + zOffset);
            poseStack.scale(0.75f, 0.75f, 0.75f);
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (System.currentTimeMillis() / (60d) % 360d)));
            poseStack.mulPose(Axis.YP.rotationDegrees((float) Math.pow(scale * 100, 3)));

            this.itemRenderer.renderStatic(item, ItemDisplayContext.GROUND, lightAbove, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, blockEntity.getLevel(), 0);
            poseStack.popPose();
        }

        if (lit && level != null && level.getRandom().nextDouble() > 0.85f) {
            ClientParticles.setParticleCount(2);
            ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, level, blockEntity.getBlockPos(), new Vec3(0.5, 0.35, 0.5), 0.15);
            ClientParticles.reset();
        }
    }
}
