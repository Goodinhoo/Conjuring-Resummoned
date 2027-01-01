package com.glisco.conjuring.shim;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

final class ClientSoundImpl {
    private ClientSoundImpl() {}

    static void stopSound(Identifier sound, SoundSource source) {
        Minecraft.getInstance().getSoundManager().stop(sound, source);
    }
}
