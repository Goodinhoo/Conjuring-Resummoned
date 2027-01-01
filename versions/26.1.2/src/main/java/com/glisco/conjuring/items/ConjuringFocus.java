package com.glisco.conjuring.items;

import com.glisco.conjuring.shim.Data;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class ConjuringFocus extends Item {

    private final boolean hasGlint;

    public ConjuringFocus(boolean hasGlint, Item.Properties properties) {
        super(properties);
        this.hasGlint = hasGlint;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (!Data.has(stack, "Entity")) return;

        String id = Data.getCompound(stack, "Entity").getStringOr("id", "");
        Identifier identifier = Identifier.tryParse(id);
        if (identifier == null) return;
        tooltip.accept(Component.translatable(Util.makeDescriptionId("entity", identifier)).withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack writeData(ItemStack focus, EntityType<?> entityType) {
        Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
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
