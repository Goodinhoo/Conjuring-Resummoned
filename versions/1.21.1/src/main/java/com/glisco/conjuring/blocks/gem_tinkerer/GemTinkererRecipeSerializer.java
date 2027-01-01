package com.glisco.conjuring.blocks.gem_tinkerer;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class GemTinkererRecipeSerializer implements RecipeSerializer<GemTinkererRecipe> {

    public static final MapCodec<GemTinkererRecipe> MAP_CODEC = GemTinkererRecipe.MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, GemTinkererRecipe> STREAM_CODEC = GemTinkererRecipe.STREAM_CODEC;

    @Override
    public MapCodec<GemTinkererRecipe> codec() {
        return MAP_CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, GemTinkererRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
