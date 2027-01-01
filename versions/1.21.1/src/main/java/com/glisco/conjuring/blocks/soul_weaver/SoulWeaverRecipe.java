package com.glisco.conjuring.blocks.soul_weaver;

import com.glisco.conjuring.Conjuring;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class SoulWeaverRecipe implements Recipe<RecipeInput> {

    private static final RecipeBookCategory BOOK_CATEGORY = new RecipeBookCategory();

    private final List<Ingredient> inputs;
    private final ItemStackTemplate result;
    public final boolean transferTag;

    public static final MapCodec<SoulWeaverRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
            Codec.lazyInitialized(() -> Ingredient.CODEC.listOf()).validate(ingredients -> {
                if (ingredients.size() <= 5) {
                    return DataResult.success(ingredients);
                } else {
                    return DataResult.error(() -> "Soul weaver recipes cannot have more than 5 inputs");
                }
            }).fieldOf("inputs").forGetter(r -> r.inputs),
            Codec.BOOL.optionalFieldOf("transferTag", false).forGetter(r -> r.transferTag)
    ).apply(instance, SoulWeaverRecipe::new));

    public static final Codec<SoulWeaverRecipe> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulWeaverRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    public SoulWeaverRecipe(ItemStackTemplate result, List<Ingredient> inputs, boolean transferTag) {
        this.result = result;
        this.inputs = inputs;
        this.transferTag = transferTag;
    }

    public static boolean matchesShapeless(RecipeInput inventory, List<Ingredient> inputs) {
        List<ItemStack> testList = new ArrayList<>();
        for (int i = 0; i < inventory.size(); i++) {
            testList.add(inventory.getItem(i));
        }

        for (Ingredient ingredient : inputs) {
            boolean matched = false;
            for (int i = 0; i < testList.size(); i++) {
                if (ingredient.test(testList.get(i))) {
                    testList.remove(i);
                    matched = true;
                    break;
                }
            }
            if (!matched) return false;
        }

        for (ItemStack left : testList) {
            if (!left.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public boolean matches(RecipeInput inventory, Level world) {
        return matchesShapeless(inventory, this.inputs);
    }

    @Override
    public ItemStack assemble(RecipeInput input) {
        return ItemStack.EMPTY;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return BOOK_CATEGORY;
    }

    public ItemStack getResult() {
        return result.create();
    }

    public List<Ingredient> getInputs() {
        return inputs;
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return Conjuring.SOUL_WEAVER_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return Conjuring.SOUL_WEAVER_RECIPE_TYPE.get();
    }

    public static class Type {
        private Type() {}
    }
}
