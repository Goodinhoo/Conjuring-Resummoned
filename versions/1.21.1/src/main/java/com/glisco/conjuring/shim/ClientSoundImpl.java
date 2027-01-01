package com.glisco.conjuring.shim;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

final class ClientSoundImpl {
    private ClientSoundImpl() {}

    static void stopSound(ResourceLocation sound, SoundSource source) {
        Minecraft.getInstance().getSoundManager().stop(sound, source);
    }
}
