package com.glisco.conjuring.blocks.soulfire_forge;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class SoulfireForgeRecipeSerializer {

    private SoulfireForgeRecipeSerializer() {}

    public static final MapCodec<SoulfireForgeRecipe> MAP_CODEC = SoulfireForgeRecipeModel.CODEC.flatXmap(model -> {
        List<Ingredient> inputs = new ArrayList<>(Collections.nCopies(9, null));

        int rowIdx = 0;
        for (var row : model.pattern()) {
            int columnIdx = 0;
            for (char c : row.toCharArray()) {
                if (c != ' ') {
                    var ingredient = model.key().get(c);
                    if (ingredient == null) {
                        return DataResult.error(() -> "Pattern references symbol '" + c + "' which was not defined in key");
                    }
                    inputs.set(rowIdx * 3 + columnIdx, ingredient);
                } else {
                    inputs.set(rowIdx * 3 + columnIdx, null);
                }
                columnIdx++;
            }
            rowIdx++;
        }

        return DataResult.success(new SoulfireForgeRecipe(model.result(), model.smeltTime(), inputs));
    }, recipe -> DataResult.success(recipe.toModel()));

    public static final StreamCodec<RegistryFriendlyByteBuf, SoulfireForgeRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(MAP_CODEC.codec());
}
