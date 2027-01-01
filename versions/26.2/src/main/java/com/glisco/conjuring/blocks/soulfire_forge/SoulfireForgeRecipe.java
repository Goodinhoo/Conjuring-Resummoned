package com.glisco.conjuring.blocks.soulfire_forge;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.mojang.serialization.DataResult;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SoulfireForgeRecipe implements Recipe<RecipeInput> {

    private static final RecipeBookCategory BOOK_CATEGORY = new RecipeBookCategory();

    private final List<Ingredient> inputs;
    private final ItemStackTemplate result;
    private final int smeltTime;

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

    public SoulfireForgeRecipe(ItemStackTemplate result, int smeltTime, List<Ingredient> inputs) {
        this.result = result;
        this.smeltTime = smeltTime;
        this.inputs = inputs;
    }

    @Override
    public boolean matches(RecipeInput inventory, Level world) {
        return matchesGrid(inventory, this.inputs);
    }

    public static boolean matchesGrid(RecipeInput inventory, List<Ingredient> inputs) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int index = r * 3 + c;
                Ingredient ingredient = inputs.get(index);
                ItemStack stack = inventory.getItem(index);
                if (ingredient == null) {
                    if (!stack.isEmpty()) return false;
                } else if (!ingredient.test(stack)) {
                    return false;
                }
            }
        }
        return true;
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
        return this.inputs;
    }

    @SuppressWarnings("unchecked")
    public List<Ingredient> getIngredients() {
        return (List<Ingredient>) (Object) this.inputs;
    }

    public SoulfireForgeRecipeModel toModel() {
        Map<Character, Ingredient> key = new HashMap<>();
        List<String> pattern = new ArrayList<>();
        char next = 'a';
        for (int r = 0; r < 3; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < 3; c++) {
                Ingredient ingredient = inputs.get(r * 3 + c);
                if (ingredient == null) {
                    row.append(' ');
                } else {
                    char symbol = 0;
                    for (var e : key.entrySet()) {
                        if (e.getValue().equals(ingredient)) { symbol = e.getKey(); break; }
                    }
                    if (symbol == 0) {
                        symbol = next++;
                        key.put(symbol, ingredient);
                    }
                    row.append(symbol);
                }
            }
            pattern.add(row.toString());
        }
        return new SoulfireForgeRecipeModel(key, pattern, smeltTime, result);
    }

    public int getSmeltTime() {
        return smeltTime;
    }

    @Override
    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return Conjuring.SOULFIRE_FORGE_RECIPE_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return Conjuring.SOULFIRE_FORGE_RECIPE_TYPE.get();
    }

    public static class Type {
        private Type() {}
    }
}
