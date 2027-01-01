package com.glisco.conjuring.items;

import com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool;
import com.glisco.conjuring.shim.TextOps;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class GemItem extends Item {

    public final SoulAlloyTool.SoulAlloyModifier modifier;

    public GemItem(SoulAlloyTool.SoulAlloyModifier modifier, Item.Properties properties) {
        super(properties);
        this.modifier = modifier;
    }

    public SoulAlloyTool.SoulAlloyModifier getModifier() {
        return modifier;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(TextOps.translateWithColor(modifier.translation_key, modifier.textColor));
        tooltip.accept(Component.translatable(modifier.translation_key + ".description").withStyle(ChatFormatting.GRAY));
    }
}
