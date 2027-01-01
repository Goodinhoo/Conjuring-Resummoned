package com.glisco.conjuring.compat.jei;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipe;
import com.glisco.conjuring.items.ConjuringItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class SoulWeavingJeiCategory implements IRecipeCategory<SoulWeaverRecipe> {

    public static final int WIDTH = 170;
    public static final int HEIGHT = 120;
    public static final IRecipeType<SoulWeaverRecipe> TYPE =
            IRecipeType.create(Conjuring.id("soul_weaving"), SoulWeaverRecipe.class);

    private final IDrawable icon;

    public SoulWeavingJeiCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableItemLike(ConjuringBlocks.SOUL_WEAVER.get());
    }

    @Override
    public IRecipeType<SoulWeaverRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("conjuring.gui.soul_weaver");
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
    public void setRecipe(IRecipeLayoutBuilder builder, SoulWeaverRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> inputs = recipe.getInputs();

        addInput(builder, inputs, 0, 77, 31);
        addInput(builder, inputs, 1, 8, 10);
        addInput(builder, inputs, 2, 8, 52);
        addInput(builder, inputs, 3, 146, 10);
        addInput(builder, inputs, 4, 146, 52);

        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 24, 88)
                .setStandardSlotBackground()
                .add(ConjuringItems.CONJURATION_ESSENCE.get());
        builder.addOutputSlot(77, 88).setOutputSlotBackground().add(recipe.getResult());
    }

    private static void addInput(IRecipeLayoutBuilder builder, List<Ingredient> inputs, int index, int x, int y) {
        var slot = builder.addInputSlot(x, y).setStandardSlotBackground();
        if (index < inputs.size() && inputs.get(index) != null) {
            slot.add(inputs.get(index));
        }
    }
}
