package com.glisco.conjuring.blocks.soulfire_forge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public record SoulfireForgeRecipeModel(Map<Character, Ingredient> key, List<String> pattern, int smeltTime,
                                       ItemStackTemplate result) {

    private static final Codec<Character> SYMBOL_CODEC = Codec.STRING.comapFlatMap(symbol -> {
        if (symbol.length() != 1) {
            return DataResult.error(() -> "Invalid key entry: '" + symbol + "' is an invalid symbol (must be 1 character only).");
        } else {
            return " ".equals(symbol) ? DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.") : DataResult.success(symbol.charAt(0));
        }
    }, String::valueOf);

    public static final Codec<List<String>> PATTERN_CODEC = Codec.STRING.listOf().flatXmap(rows -> {
        if (rows.size() != 3) {
            return DataResult.error(() -> "Invalid pattern: must have three rows");
        } else {
            for (var row : rows) {
                if (row.length() != 3) {
                    return DataResult.error(() -> "Invalid pattern: each row must be three characters");
                }
            }

            return DataResult.success(rows);
        }
    }, DataResult::success);

    public static final MapCodec<SoulfireForgeRecipeModel> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.strictUnboundedMap(SYMBOL_CODEC, Ingredient.CODEC).fieldOf("key").forGetter(SoulfireForgeRecipeModel::key),
            PATTERN_CODEC.fieldOf("pattern").forGetter(SoulfireForgeRecipeModel::pattern),
            Codec.INT.fieldOf("smeltTime").forGetter(SoulfireForgeRecipeModel::smeltTime),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(SoulfireForgeRecipeModel::result)
    ).apply(instance, SoulfireForgeRecipeModel::new));
}
