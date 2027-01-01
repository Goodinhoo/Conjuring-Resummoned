package com.glisco.conjuring.shim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Small particle helper replacing owo's ClientParticles. On the server it uses
 * vanilla particle packets so all nearby clients receive the effect.
 */
public final class ClientParticles {
    private static int particleCount = 1;
    private static Vec3 velocity = null;
    private static boolean persist = false;

    private ClientParticles() {}

    public static void setParticleCount(int count) { particleCount = count; }
    public static void setVelocity(Vec3 vel) { velocity = vel; }
    public static void persist() { persist = true; }
    public static void reset() { particleCount = 1; velocity = null; persist = false; }

    private record Config(int count, Vec3 velocity) {}

    private static Config current() {
        return new Config(Math.max(1, particleCount), velocity == null ? Vec3.ZERO : velocity);
    }

    private static void finish(boolean wasPersist) {
        if (!wasPersist) reset();
    }

    private static void sendParticle(Level world, ParticleOptions particle, double x, double y, double z, Vec3 vel) {
        if (world instanceof ServerLevel server) {
            ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(
                    particle, true, false, x, y, z,
                    (float) vel.x, (float) vel.y, (float) vel.z, 1.0f, 0);
            for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(x, y, z) < 1024.0)) {
                player.connection.send(packet);
            }
        } else if (world != null && world.isClientSide()) {
            ClientParticleHelper.send(particle, x, y, z, vel);
        }
    }

    private static double randomDouble(Level world) {
        return world.getRandom().nextDouble();
    }

    public static void spawn(ParticleOptions particle, Level world, Vec3 pos, double maxAge) {
        spawnPrecise(particle, world, pos, maxAge, maxAge, maxAge);
    }

    public static void spawnPrecise(ParticleOptions particle, Level world, Vec3 pos, double dx, double dy, double dz) {
        boolean wasPersist = persist;
        Config config = current();
        for (int i = 0; i < config.count(); i++) {
            double ox = (randomDouble(world) * 2 - 1) * dx;
            double oy = (randomDouble(world) * 2 - 1) * dy;
            double oz = (randomDouble(world) * 2 - 1) * dz;
            sendParticle(world, particle, pos.x + ox, pos.y + oy, pos.z + oz, config.velocity());
        }
        finish(wasPersist);
    }

    public static void spawnLine(ParticleOptions particle, Level world, Vec3 start, Vec3 end, double spread) {
        boolean wasPersist = persist;
        Config config = current();
        Vec3 diff = end.subtract(start);
        for (int i = 0; i < config.count(); i++) {
            double t = config.count() == 1 ? 0.5 : (double) i / (config.count() - 1);
            double x = start.x + diff.x * t;
            double y = start.y + diff.y * t;
            double z = start.z + diff.z * t;
            if (spread > 0) {
                x += (randomDouble(world) * 2 - 1) * spread;
                y += (randomDouble(world) * 2 - 1) * spread;
                z += (randomDouble(world) * 2 - 1) * spread;
            }
            sendParticle(world, particle, x, y, z, config.velocity());
        }
        finish(wasPersist);
    }

    public static void spawnCubeOutline(ParticleOptions particle, Level world, Vec3 min, float size, float speed) {
        boolean wasPersist = persist;
        Config config = current();
        int points = Math.max(1, config.count());
        double step = size / points;
        Vec3 vel = config.velocity();
        if (speed != 0f) vel = new Vec3(speed, speed, speed);
        for (int a = 0; a <= points; a++) {
            for (int b = 0; b <= points; b++) {
                double o = a * step;
                double p = b * step;
                sendParticle(world, particle, min.x + o, min.y + p, min.z, vel);
                sendParticle(world, particle, min.x + o, min.y + p, min.z + size, vel);
                sendParticle(world, particle, min.x + o, min.y, min.z + p, vel);
                sendParticle(world, particle, min.x + o, min.y + size, min.z + p, vel);
                sendParticle(world, particle, min.x, min.y + o, min.z + p, vel);
                sendParticle(world, particle, min.x + size, min.y + o, min.z + p, vel);
            }
        }
        finish(wasPersist);
    }

    public static void spawnWithinBlock(ParticleOptions particle, Level world, BlockPos pos) {
        spawnPrecise(particle, world, new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), 0.5, 0.5, 0.5);
    }

    public static void spawnCenteredOnBlock(ParticleOptions particle, Level world, BlockPos pos, float spread) {
        spawnPrecise(particle, world, new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5), spread, spread, spread);
    }

    public static void spawnWithOffsetFromBlock(ParticleOptions particle, Level world, BlockPos pos, Vec3 offset, double spread) {
        spawnPrecise(particle, world, new Vec3(pos.getX() + offset.x, pos.getY() + offset.y, pos.getZ() + offset.z), spread, spread, spread);
    }

    /** Client-side only helper mirroring owo's spawnWithMaxAge. */
    public static void spawnWithMaxAge(ParticleOptions particle, Vec3 pos, int maxAge) {
        boolean wasPersist = persist;
        Config config = current();
        for (int i = 0; i < config.count(); i++) {
            ClientParticleHelper.spawnWithMaxAge(particle, pos, config.velocity(), maxAge);
        }
        finish(wasPersist);
    }

    public static void spawnEnchantParticles(Level world, Vec3 start, Vec3 end, int count) {
        boolean wasPersist = persist;
        Config old = current();
        particleCount = count <= 0 ? 1 : count;
        velocity = null;
        spawnLine(ParticleTypes.ENCHANTED_HIT, world, start, end, 0.05);
        particleCount = old.count();
        velocity = old.velocity();
        persist = wasPersist;
    }
}
