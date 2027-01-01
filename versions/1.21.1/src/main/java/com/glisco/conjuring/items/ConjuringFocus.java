package com.glisco.conjuring.items;

import com.glisco.conjuring.shim.Data;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ConjuringFocus extends Item {

    private final boolean hasGlint;

    public ConjuringFocus(boolean hasGlint, Item.Properties properties) {
        super(properties);
        this.hasGlint = hasGlint;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (!Data.has(stack, "Entity")) return;

        String id = Data.getCompound(stack, "Entity").getString("id");
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) return;
        tooltip.add(Component.translatable(Util.makeDescriptionId("entity", location)).withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack writeData(ItemStack focus, EntityType<?> entityType) {
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
        if (key != null) {
            Data.updateCompound(focus, "Entity", tag -> tag.putString("id", key.toString()));
        }
        return focus;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return this.hasGlint;
    }
}
