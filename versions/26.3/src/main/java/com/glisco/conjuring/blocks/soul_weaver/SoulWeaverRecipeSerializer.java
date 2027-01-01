package com.glisco.conjuring.blocks.soul_weaver;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Holder for the 26.1 recipe serializer codecs of {@link SoulWeaverRecipe}. */
public final class SoulWeaverRecipeSerializer {

    private SoulWeaverRecipeSerializer() {}

    public static final MapCodec<SoulWeaverRecipe> MAP_CODEC = SoulWeaverRecipe.MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulWeaverRecipe> STREAM_CODEC = SoulWeaverRecipe.STREAM_CODEC;
}
