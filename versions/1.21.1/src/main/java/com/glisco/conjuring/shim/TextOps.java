package com.glisco.conjuring.shim;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public final class TextOps {
    private TextOps() {}

    public static MutableComponent translateWithColor(String key, int color) {
        return Component.translatable(key).withStyle(style -> style.withColor(color));
    }

    public static MutableComponent withFormatting(Object text, ChatFormatting formatting) {
        if (text instanceof Component component) {
            return component.copy().withStyle(formatting);
        }
        return Component.literal(String.valueOf(text)).withStyle(formatting);
    }

    public static MutableComponent withColor(String text, int color) {
        return Component.literal(text).withStyle(style -> style.withColor(color));
    }
}
