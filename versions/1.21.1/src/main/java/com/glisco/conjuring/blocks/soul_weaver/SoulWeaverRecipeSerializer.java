package com.glisco.conjuring.blocks.soul_weaver;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class SoulWeaverRecipeSerializer implements RecipeSerializer<SoulWeaverRecipe> {

    public static final MapCodec<SoulWeaverRecipe> MAP_CODEC = SoulWeaverRecipe.MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulWeaverRecipe> STREAM_CODEC = SoulWeaverRecipe.STREAM_CODEC;

    @Override
    public MapCodec<SoulWeaverRecipe> codec() {
        return MAP_CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, SoulWeaverRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
