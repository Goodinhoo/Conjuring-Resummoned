package com.glisco.conjuring.compat.jei;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class SoulfireForgeJeiCategory implements IRecipeCategory<SoulfireForgeRecipe> {

    public static final int WIDTH = 120;
    public static final int HEIGHT = 70;
    public static final IRecipeType<SoulfireForgeRecipe> TYPE =
            IRecipeType.create(Conjuring.id("soulfire_forge"), SoulfireForgeRecipe.class);

    private final IDrawable icon;

    public SoulfireForgeJeiCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableItemLike(ConjuringBlocks.SOULFIRE_FORGE.get());
    }

    @Override
    public IRecipeType<SoulfireForgeRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("conjuring.gui.soulfire_forge");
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
    public void setRecipe(IRecipeLayoutBuilder builder, SoulfireForgeRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> inputs = recipe.getInputs();
        for (int i = 0; i < 9; i++) {
            int x = 2 + (i % 3) * 18;
            int y = 2 + (i / 3) * 18;
            var slot = builder.addInputSlot(x, y).setStandardSlotBackground();
            if (i < inputs.size() && inputs.get(i) != null) {
                slot.add(inputs.get(i));
            }
        }

        builder.addOutputSlot(94, 20).setOutputSlotBackground().add(recipe.getResult());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, SoulfireForgeRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrowWidget().setPosition(62, 24);
        builder.addText(Component.literal(recipe.getSmeltTime() / 20 + "s"), 26, 9)
                .setPosition(57, 14)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(0x3F3F3F)
                .setShadow(false);
    }
}
