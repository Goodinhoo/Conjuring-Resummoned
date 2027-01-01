package com.glisco.conjuring.shim;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Isolates client-only sound manager access so common block entity classes can
 * stop sounds without loading client classes on a dedicated server.
 */
public final class ClientSoundHelper {
    private ClientSoundHelper() {}

    public static void stopSound(ResourceLocation sound, SoundSource source) {
        if (!FMLEnvironment.dist.isClient()) return;
        try {
            ClientSoundImpl.stopSound(sound, source);
        } catch (Exception ignored) {
        }
    }
}
