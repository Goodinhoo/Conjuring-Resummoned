package com.glisco.conjuring.util;

import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.VectorRandomUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ConjuringParticleEvents {

    @FunctionalInterface
    public interface ParticleSystem<T> {
        void spawn(Level world, Vec3 pos, T data);
    }

    public interface Controller {
        <T> void register(String name, ParticleSystem<T> system);
    }

    public static final ParticleSystem<Line> LINE = (world, pos, data) -> {
        ClientParticles.setParticleCount(15);
        ClientParticles.spawnLine(ParticleTypes.ENCHANTED_HIT, world, data.start(), data.end(), 0.1f);
    };

    public static final ParticleSystem<Void> BREAK_BLOCK = (world, pos, data) -> {
        ClientParticles.setParticleCount(3);
        ClientParticles.spawnCubeOutline(ParticleTypes.SOUL_FIRE_FLAME, world, pos.add(0.175, 0.175, 0.175), 0.65f, 0f);
    };

    public static final ParticleSystem<BlockPos> UNLINK_WEAVER = (world, pos, pedestal) -> {
        ClientParticles.setParticleCount(20);
        ClientParticles.spawnLine(ParticleTypes.SMOKE, world, pos.add(0.5, 0.4, 0.5), Vec3.atLowerCornerOf(pedestal).add(0.5, 0.5, 0.5), 0);
        ClientParticles.setParticleCount(30);
        ClientParticles.spawnWithinBlock(ParticleTypes.SMOKE, world, pedestal);
    };

    public static final ParticleSystem<Void> CONJURER_SUMMON = (world, pos, data) -> {
        Vec3 loc = pos.add(.5, .5, .5);
        ClientParticles.setParticleCount(20);
        ClientParticles.spawn(ParticleTypes.ENCHANTED_HIT, world, loc, 2);
        ClientParticles.setParticleCount(20);
        ClientParticles.spawn(ParticleTypes.SOUL_FIRE_FLAME, world, loc, 2);
    };

    public static final ParticleSystem<Boolean> EXTRACTION_RITUAL_FINISHED = (world, pos, successful) -> {
        Vec3 loc = pos.add(.5, .5, .5);
        ParticleOptions particle = Boolean.TRUE.equals(successful) ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.LAVA;
        for (int i = 0; i < 60; ++i) {
            ClientParticles.setVelocity(VectorRandomUtils.getRandomOffset(world, Vec3.ZERO, .25));
            ClientParticles.spawn(particle, world, loc, 1.5);
            ClientParticles.spawn(ParticleTypes.LARGE_SMOKE, world, loc, 1.5);
        }
    };

    public static final ParticleSystem<Direction> PEDESTAL_REMOVED = (world, pos, direction) -> {
        final Vec3 loc = pos.add(.5, 0, .5);
        ClientParticles.setParticleCount(20);
        ClientParticles.spawnPrecise(ParticleTypes.SMOKE, world,
                loc.add(direction.getStepX() * .15, .35, direction.getStepZ() * .15),
                direction.getStepZ() / 4d, 0.1, direction.getStepX() / 4d);
    };

    public static final ParticleSystem<BlockPos> LINK_SOUL_FUNNEL = (world, pos, offset) -> {
        float offsetX = 0.5f + offset.getX() / 8f;
        float offsetY = 0.35f;
        float offsetZ = 0.5f + offset.getZ() / 8f;
        ClientParticles.setParticleCount(20);
        ClientParticles.spawnPrecise(ParticleTypes.WITCH, world, new Vec3(offsetX, offsetY, offsetZ).add(pos),
                offset.getZ() / 12d, 0.1f, offset.getX() / 12d);
    };

    public static final ParticleSystem<Void> SOULFIRE_FORGE_SOULS = (world, pos, data) -> {
        ClientParticles.setParticleCount(3);
        ClientParticles.spawnPrecise(ParticleTypes.SOUL, world, pos.add(.5, .75, .5), .45, 0, .45);
    };

    public static void register() {}

    public record Line(Vec3 start, Vec3 end) {}
}
