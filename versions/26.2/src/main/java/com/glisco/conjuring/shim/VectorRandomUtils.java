package com.glisco.conjuring.shim;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class VectorRandomUtils {
    private VectorRandomUtils() {}

    public static Vec3 getRandomOffset(Level world, Vec3 center, double maxLength) {
        RandomSource random = world.getRandom();
        double x = (random.nextDouble() * 2 - 1) * maxLength;
        double y = (random.nextDouble() * 2 - 1) * maxLength;
        double z = (random.nextDouble() * 2 - 1) * maxLength;
        return center.add(x, y, z);
    }
}
