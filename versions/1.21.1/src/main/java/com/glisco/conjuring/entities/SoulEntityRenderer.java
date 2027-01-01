package com.glisco.conjuring.entities;

import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class SoulEntityRenderer extends EntityRenderer<SoulEntity> {

    private static final DustParticleOptions DUST = new DustParticleOptions(Vec3.fromRGB24(0x80FFFF).toVector3f(), 0.75F);

    public SoulEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(SoulEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel world = minecraft.level;
        if (world == null) return;

        boolean allParticles = minecraft.options.particles().get() == ParticleStatus.ALL;

        double lastX = entity.xOld + world.getRandom().nextDouble() * 0.3 - 0.15;
        double lastY = entity.yOld + world.getRandom().nextDouble() * 0.3 - 0.15;
        double lastZ = entity.zOld + world.getRandom().nextDouble() * 0.3 - 0.15;

        Vec3 last = new Vec3(lastX, lastY, lastZ);
        Vec3 current = new Vec3(entity.getX(), entity.getY(), entity.getZ());

        Vec3 direction = current.subtract(last);
        int stepCount = (int) Math.round(direction.length() * 4);
        if (stepCount <= 0) return;

        Vec3 increment = direction.scale(1.0 / stepCount);
        Vec3 currentRenderPosition = last.add(increment);
        for (int j = 0; j < stepCount; j++) {
            ClientParticles.spawnWithMaxAge(ParticleTypes.SOUL_FIRE_FLAME, currentRenderPosition, world.getRandom().nextInt(10 + entity.tickCount));
            if (allParticles) {
                ClientParticles.spawn(DUST, world, currentRenderPosition, 0.35);
            }
            currentRenderPosition = currentRenderPosition.add(increment);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SoulEntity entity) {
        return ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
    }
}
