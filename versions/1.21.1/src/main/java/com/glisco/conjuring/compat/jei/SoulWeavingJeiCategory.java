package com.glisco.conjuring.compat.jei;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipe;
import com.glisco.conjuring.items.ConjuringItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;

public class SoulWeavingJeiCategory implements IRecipeCategory<SoulWeaverRecipe> {

    public static final int WIDTH = 206;
    public static final int HEIGHT = 120;
    public static final RecipeType<SoulWeaverRecipe> TYPE =
            RecipeType.create(Conjuring.MOD_ID, "soul_weaving", SoulWeaverRecipe.class);

    private static final int BACKGROUND_X = 8;
    private static final int BACKGROUND_Y = 10;
    private static final int BACKGROUND_WIDTH = 190;
    private static final int BACKGROUND_HEIGHT = 96;
    private static final int TEXT_COLOR = 0x3F3F3F;

    private static final int WEAVER_ITEM_X = 76;
    private static final int WEAVER_ITEM_Y = 31;
    private static final int ESSENCE_X = 112;
    private static final int ESSENCE_Y = 31;
    private static final int OUTPUT_X = 94;
    private static final int OUTPUT_Y = 88;
    private static final int PEDESTAL_LEFT_X = 8;
    private static final int PEDESTAL_RIGHT_X = WIDTH - 8 - 18;
    private static final int PEDESTAL_TOP_Y = 10;
    private static final int PEDESTAL_BOTTOM_Y = 52;

    private final IDrawable icon;
    private final IDrawable background;

    public SoulWeavingJeiCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableItemLike(ConjuringBlocks.SOUL_WEAVER.get());
        this.background = helper.createDrawable(Conjuring.id("textures/gui/soul_weaver.png"), 0, 0, BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
    }

    @Override
    public RecipeType<SoulWeaverRecipe> getRecipeType() {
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
    public void draw(SoulWeaverRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, BACKGROUND_X, BACKGROUND_Y);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, SoulWeaverRecipe recipe, IFocusGroup focuses) {
        builder.addText(Component.translatable("block.conjuring_resummoned.soul_weaver"), WIDTH, 10)
                .setPosition(0, 1)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(TEXT_COLOR)
                .setShadow(false);
        builder.addText(Component.translatable("jei.conjuring_resummoned.soul_weaving.pedestals_caption"), WIDTH, 10)
                .setPosition(0, HEIGHT - 11)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setColor(TEXT_COLOR)
                .setShadow(false);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SoulWeaverRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> inputs = recipe.getInputs();

        addInput(builder, inputs, 0, WEAVER_ITEM_X, WEAVER_ITEM_Y).addRichTooltipCallback((slotView, tooltip) -> {
            tooltip.add(Component.translatable("block.conjuring_resummoned.soul_weaver")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("jei.conjuring_resummoned.soul_weaving.weaver_hint")
                    .withStyle(ChatFormatting.DARK_GRAY));
            if (recipe.transferTag) {
                tooltip.add(Component.translatable("jei.conjuring_resummoned.soul_weaving.transfer_tag")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        });

        addPedestalInput(builder, inputs, 1, PEDESTAL_LEFT_X, PEDESTAL_TOP_Y);
        addPedestalInput(builder, inputs, 2, PEDESTAL_LEFT_X, PEDESTAL_BOTTOM_Y);
        addPedestalInput(builder, inputs, 3, PEDESTAL_RIGHT_X, PEDESTAL_TOP_Y);
        addPedestalInput(builder, inputs, 4, PEDESTAL_RIGHT_X, PEDESTAL_BOTTOM_Y);

        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, ESSENCE_X, ESSENCE_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(ConjuringItems.CONJURATION_ESSENCE.get()))
                .addRichTooltipCallback((slotView, tooltip) -> {
                    tooltip.add(Component.translatable("block.conjuring_resummoned.soul_weaver")
                            .withStyle(ChatFormatting.GRAY));
                    tooltip.add(Component.translatable("jei.conjuring_resummoned.soul_weaving.essence_hint")
                            .withStyle(ChatFormatting.DARK_GRAY));
                });
        builder.addOutputSlot(OUTPUT_X, OUTPUT_Y).setOutputSlotBackground().addItemStack(recipe.getResult());
    }

    private static IRecipeSlotBuilder addInput(IRecipeLayoutBuilder builder, List<Ingredient> inputs, int index, int x, int y) {
        var slot = builder.addInputSlot(x, y).setStandardSlotBackground();
        if (index < inputs.size() && inputs.get(index) != null) {
            slot.addIngredients(inputs.get(index));
        }
        return slot;
    }

    private static void addPedestalInput(IRecipeLayoutBuilder builder, List<Ingredient> inputs, int index, int x, int y) {
        addInput(builder, inputs, index, x, y).addRichTooltipCallback((slotView, tooltip) ->
                tooltip.add(Component.translatable("block.conjuring_resummoned.blackstone_pedestal")
                        .withStyle(ChatFormatting.GRAY)));
    }
}