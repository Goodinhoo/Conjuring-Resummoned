package com.glisco.conjuring.shim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.phys.Vec3;

/** Client-only bridge so {@link ClientParticles} does not load client classes on dedicated servers. */
final class ClientParticleHelper {
    private ClientParticleHelper() {}

    static void send(ParticleOptions particle, double x, double y, double z, Vec3 vel) {
        if (Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.addParticle(particle, x, y, z, vel.x, vel.y, vel.z);
        }
    }

    static void spawnWithMaxAge(ParticleOptions particle, Vec3 pos, Vec3 velocity, int maxAge) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Particle spawned = minecraft.particleEngine.createParticle(
                particle, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);
        if (spawned != null) {
            spawned.setLifetime(Math.max(0, maxAge));
        }
    }
}
