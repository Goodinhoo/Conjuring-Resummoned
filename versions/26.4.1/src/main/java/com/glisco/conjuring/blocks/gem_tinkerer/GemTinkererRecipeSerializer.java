package com.glisco.conjuring.blocks.gem_tinkerer;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Holder for the 26.1 recipe serializer codecs of {@link GemTinkererRecipe}. */
public final class GemTinkererRecipeSerializer {

    private GemTinkererRecipeSerializer() {}

    public static final MapCodec<GemTinkererRecipe> MAP_CODEC = GemTinkererRecipe.MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, GemTinkererRecipe> STREAM_CODEC = GemTinkererRecipe.STREAM_CODEC;
}
