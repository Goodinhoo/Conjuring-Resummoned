package com.glisco.conjuring.entities;

import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public class SoulEntityRenderer extends EntityRenderer<SoulEntity, SoulEntityRenderer.SoulRenderState> {

    private static final DustParticleOptions DUST = new DustParticleOptions(ARGB.colorFromFloat(1.0F, 0.5F, 1.0F, 1.0F), 0.75F);

    public SoulEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public SoulRenderState createRenderState() {
        return new SoulRenderState();
    }

    @Override
    public void extractRenderState(SoulEntity entity, SoulRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.lastX = entity.xOld;
        state.lastY = entity.yOld;
        state.lastZ = entity.zOld;
        state.targetX = entity.getX();
        state.targetY = entity.getY();
        state.targetZ = entity.getZ();
        state.tickCount = entity.tickCount;
    }

    @Override
    public void submit(SoulRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel world = minecraft.level;
        if (world == null) return;

        boolean allParticles = minecraft.options.particles().get() == ParticleStatus.ALL;

        double lastX = state.lastX + world.getRandom().nextDouble() * 0.3 - 0.15;
        double lastY = state.lastY + world.getRandom().nextDouble() * 0.3 - 0.15;
        double lastZ = state.lastZ + world.getRandom().nextDouble() * 0.3 - 0.15;

        Vec3 last = new Vec3(lastX, lastY, lastZ);
        Vec3 current = new Vec3(state.targetX, state.targetY, state.targetZ);

        Vec3 direction = current.subtract(last);
        int stepCount = (int) Math.round(direction.length() * 4);
        if (stepCount <= 0) return;

        Vec3 increment = direction.scale(1.0 / stepCount);
        Vec3 currentRenderPosition = last.add(increment);
        for (int j = 0; j < stepCount; j++) {
            ClientParticles.spawnWithMaxAge(ParticleTypes.SOUL_FIRE_FLAME, currentRenderPosition, world.getRandom().nextInt(10 + state.tickCount));
            if (allParticles) {
                ClientParticles.spawn(DUST, world, currentRenderPosition, 0.35);
            }
            currentRenderPosition = currentRenderPosition.add(increment);
        }
    }

    public static class SoulRenderState extends EntityRenderState {
        public double lastX;
        public double lastY;
        public double lastZ;
        public double targetX;
        public double targetY;
        public double targetZ;
        public int tickCount;
    }
}
