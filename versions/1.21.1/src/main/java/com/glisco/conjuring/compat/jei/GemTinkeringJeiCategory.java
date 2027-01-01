package com.glisco.conjuring.compat.jei;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class GemTinkeringJeiCategory implements IRecipeCategory<GemTinkererRecipe> {

    public static final int WIDTH = 128;
    public static final int HEIGHT = 120;
    public static final RecipeType<GemTinkererRecipe> TYPE =
            RecipeType.create(Conjuring.MOD_ID, "gem_tinkering", GemTinkererRecipe.class);

    private final IDrawable icon;

    public GemTinkeringJeiCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableItemLike(ConjuringBlocks.GEM_TINKERER.get());
    }

    @Override
    public RecipeType<GemTinkererRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("conjuring.gui.gem_tinkerer");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, GemTinkererRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> inputs = recipe.getInputs();
        for (int i = 0; i < 5; i++) {
            var slot = builder.addInputSlot(3 + i * 22, 40).setStandardSlotBackground();
            if (i < inputs.size() && inputs.get(i) != null) {
                slot.addIngredients(inputs.get(i));
            }
        }

        builder.addOutputSlot(52, 78).setOutputSlotBackground().addItemStack(recipe.getResult());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, GemTinkererRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(53, 54);
    }
}
