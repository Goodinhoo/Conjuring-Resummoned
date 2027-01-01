package com.glisco.conjuring.compat.jei;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererRecipe;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipe;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class ConjuringJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = Conjuring.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new SoulfireForgeJeiCategory(guiHelper),
                new SoulWeavingJeiCategory(guiHelper),
                new GemTinkeringJeiCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Minecraft minecraft = Minecraft.getInstance();
        MinecraftServer server = minecraft.getSingleplayerServer();
        if (server == null) return;

        RecipeManager recipeManager = server.getRecipeManager();

        List<SoulfireForgeRecipe> soulfireRecipes = recipeManager
                .getAllRecipesFor(Conjuring.SOULFIRE_FORGE_RECIPE_TYPE.get()).stream()
                .map(RecipeHolder::value).toList();
        registration.addRecipes(SoulfireForgeJeiCategory.TYPE, soulfireRecipes);

        List<SoulWeaverRecipe> soulWeavingRecipes = recipeManager
                .getAllRecipesFor(Conjuring.SOUL_WEAVER_RECIPE_TYPE.get()).stream()
                .map(RecipeHolder::value).toList();
        registration.addRecipes(SoulWeavingJeiCategory.TYPE, soulWeavingRecipes);

        List<GemTinkererRecipe> gemTinkeringRecipes = recipeManager
                .getAllRecipesFor(Conjuring.GEM_TINKERER_RECIPE_TYPE.get()).stream()
                .map(RecipeHolder::value).toList();
        registration.addRecipes(GemTinkeringJeiCategory.TYPE, gemTinkeringRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(SoulfireForgeJeiCategory.TYPE, ConjuringBlocks.SOULFIRE_FORGE.get());
        registration.addRecipeCatalysts(SoulWeavingJeiCategory.TYPE, ConjuringBlocks.SOUL_WEAVER.get());
        registration.addRecipeCatalysts(SoulWeavingJeiCategory.TYPE, ConjuringBlocks.BLACKSTONE_PEDESTAL.get());
        registration.addRecipeCatalysts(GemTinkeringJeiCategory.TYPE, ConjuringBlocks.GEM_TINKERER.get());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(com.glisco.conjuring.client.ui.SoulfireForgeScreen.class,
                90, 27, 32, 32, SoulfireForgeJeiCategory.TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        // Soulfire Forge: 9 crafting slots (0..8), 1 output slot (9), player inventory starts at 10.
        registration.addRecipeTransferHandler(com.glisco.conjuring.util.SoulfireForgeScreenHandler.class,
                Conjuring.SOULFIRE_FORGE_MENU_TYPE.get(), SoulfireForgeJeiCategory.TYPE,
                0, 9, 10, 36);
    }
}
