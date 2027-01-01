package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.blocks.BlackstonePedestalBlockEntity;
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
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class BlackstonePedestalBlockEntityRenderer implements BlockEntityRenderer<BlackstonePedestalBlockEntity> {

    private final ItemRenderer itemRenderer;

    public BlackstonePedestalBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BlackstonePedestalBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ItemStack item = blockEntity.getItem();
        boolean active = blockEntity.isActive();

        if (!item.isEmpty()) {
            int lightAbove = blockEntity.getLevel() != null
                    ? LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().above())
                    : 15728880;
            poseStack.pushPose();
            poseStack.translate(0.5, 1.25, 0.5);
            poseStack.scale(0.75f, 0.75f, 0.75f);
            poseStack.mulPose(Axis.YP.rotationDegrees((float) (System.currentTimeMillis() / 20d % 360d)));
            this.itemRenderer.renderStatic(item, ItemDisplayContext.GROUND, lightAbove, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, blockEntity.getLevel(), 0);
            poseStack.popPose();
        }

        if (!item.isEmpty() || active) {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null && level.getRandom().nextDouble() > (active ? 0.85 : 0.95)) {
                ParticleOptions particle = active ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE;
                ClientParticles.spawnWithOffsetFromBlock(particle, level, blockEntity.getBlockPos(), new Vec3(0.5, 1.35, 0.5), 0.25);
            }
        }
    }
}
