package com.glisco.conjuring.compat.guideme;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererRecipe;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipe;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeRecipe;
import com.glisco.conjuring.items.ConjuringItems;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytSlotGrid;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.document.flow.LytFlowText;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/**
 * Supplies GuideME recipe layouts for the Conjuring custom recipe types so that {@code <Recipe>} and
 * {@code <RecipeFor>} tags can display them in the Enchiridion (and any other GuideME guide).
 */
public class ConjuringRecipeTypeMappings implements RecipeTypeMappingSupplier {

    @Override
    public void collect(RecipeTypeMappings mappings) {
        mappings.add(Conjuring.SOULFIRE_FORGE_RECIPE_TYPE.get(), ConjuringRecipeTypeMappings::soulfireForge);
        mappings.add(Conjuring.SOUL_WEAVER_RECIPE_TYPE.get(), ConjuringRecipeTypeMappings::soulWeaver);
        mappings.add(Conjuring.GEM_TINKERER_RECIPE_TYPE.get(), ConjuringRecipeTypeMappings::gemTinkerer);
    }

    private static LytStandardRecipeBox<SoulfireForgeRecipe> soulfireForge(RecipeHolder<SoulfireForgeRecipe> holder) {
        var recipe = holder.value();
        var inputs = recipe.getInputs();

        var grid = new LytSlotGrid(3, 3);
        for (int i = 0; i < 9; i++) {
            Ingredient ingredient = i < inputs.size() ? inputs.get(i) : null;
            if (ingredient != null && !ingredient.isEmpty()) {
                grid.setIngredient(i % 3, i / 3, ingredient);
            }
        }

        return LytStandardRecipeBox.builder()
                .icon(ConjuringItems.SOULFIRE_FORGE.get())
                .title("Soulfire Forge")
                .input(grid)
                .output(recipe.getResult())
                .addBottom(paragraph((recipe.getSmeltTime() / 20) + "s"))
                .build(holder);
    }

    private static LytStandardRecipeBox<SoulWeaverRecipe> soulWeaver(RecipeHolder<SoulWeaverRecipe> holder) {
        var recipe = holder.value();
        var grid = ritualGrid(recipe.getInputs());

        return LytStandardRecipeBox.builder()
                .icon(ConjuringItems.SOUL_WEAVER.get())
                .title("Soul Weaving")
                .input(grid)
                .output(recipe.getResult())
                .addBottom(paragraph("Requires Conjuration Essence"))
                .build(holder);
    }

    private static LytStandardRecipeBox<GemTinkererRecipe> gemTinkerer(RecipeHolder<GemTinkererRecipe> holder) {
        var recipe = holder.value();
        var grid = ritualGrid(recipe.getInputs());

        return LytStandardRecipeBox.builder()
                .icon(ConjuringItems.GEM_TINKERER.get())
                .title("Gem Tinkering")
                .input(grid)
                .output(recipe.getResult())
                .build(holder);
    }

    private static LytParagraph paragraph(String text) {
        var paragraph = new LytParagraph();
        paragraph.append(LytFlowText.of(text));
        return paragraph;
    }

    /**
     * Arranges a recipe's inputs the same way the associated ritual is laid out in-world: the first input sits
     * in the center (on the Soul Weaver / Gem Tinkerer) and the remaining four sit on the surrounding pedestals.
     */
    private static LytSlotGrid ritualGrid(List<Ingredient> inputs) {
        var grid = new LytSlotGrid(3, 3);
        grid.setRenderEmptySlots(false);

        for (int i = 0; i < Math.min(inputs.size(), 5); i++) {
            Ingredient ingredient = inputs.get(i);
            if (ingredient == null || ingredient.isEmpty()) {
                continue;
            }

            int x;
            int y;
            switch (i) {
                case 0 -> {
                    x = 1;
                    y = 1;
                }
                case 1 -> {
                    x = 1;
                    y = 0;
                }
                case 2 -> {
                    x = 0;
                    y = 1;
                }
                case 3 -> {
                    x = 2;
                    y = 1;
                }
                default -> {
                    x = 1;
                    y = 2;
                }
            }
            grid.setIngredient(x, y, ingredient);
        }

        return grid;
    }
}
