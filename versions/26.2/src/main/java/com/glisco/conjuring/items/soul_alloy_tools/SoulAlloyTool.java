package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.shim.Data;
import com.glisco.conjuring.shim.TextOps;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public interface SoulAlloyTool {

    String MODIFIERS_KEY = "Modifiers";
    String SECONDARY_ENABLED_KEY = "SecondaryEnabled";

    default boolean canAoeDig() {
        return false;
    }

    default Predicate<BlockState> getAoeToolOverridePredicate() {
        return SoulAlloyToolAbilities.NO_TOOL_OVERRIDE;
    }

    static void toggleEnabledState(ItemStack stack) {
        Data.update(stack, tag -> tag.putBoolean(SECONDARY_ENABLED_KEY, !tag.getBooleanOr(SECONDARY_ENABLED_KEY, false)));
    }

    static boolean isSecondaryEnabled(ItemStack stack) {
        return Data.getBoolean(stack, SECONDARY_ENABLED_KEY);
    }

    static void addModifier(ItemStack stack, SoulAlloyModifier modifier) {
        Data.updateCompound(stack, MODIFIERS_KEY, tag -> {
            int level = tag.getIntOr(modifier.name(), 0);
            tag.putInt(modifier.name(), level + 1);
        });
    }

    static boolean canAddModifier(ItemStack stack, SoulAlloyModifier modifier) {
        CompoundTag modifierTag = Data.getCompound(stack, MODIFIERS_KEY);

        if (modifierTag.size() >= 2 && getModifierLevel(stack, modifier) == 0) return false;

        if (getModifierLevel(stack, modifier) >= 3) return false;

        int total = 0;
        for (String key : modifierTag.keySet()) {
            total += modifierTag.getIntOr(key, 0);
        }
        return total < 5;
    }

    static boolean canAddModifiers(ItemStack stack, List<SoulAlloyModifier> modifiers) {
        var modifierMap = new HashMap<>(getModifiers(stack));

        for (SoulAlloyModifier modifier : modifiers) {
            modifierMap.put(modifier, modifierMap.getOrDefault(modifier, 0) + 1);
        }

        for (var entry : modifierMap.entrySet()) {
            if (entry.getValue() < 3) continue;
            if (entry.getValue() > 3) return false;
            if (modifierMap.entrySet().stream().anyMatch(currentEntry -> currentEntry != entry && currentEntry.getValue() > 2))
                return false;
        }

        return modifierMap.size() <= 2;
    }

    static List<Component> getTooltip(ItemStack stack) {
        CompoundTag root = Data.get(stack);
        if (!root.contains(MODIFIERS_KEY)) return List.of();

        var tooltip = new ArrayList<Component>();
        var modifiers = root.getCompoundOrEmpty(MODIFIERS_KEY);

        for (String key : modifiers.keySet()) {
            int levelValue = modifiers.getIntOr(key, 0);
            var level = "\u25CF".repeat(Math.max(0, levelValue));

            var modifier = SoulAlloyModifier.valueOf(key);
            MutableComponent line = Component.translatable(modifier.translation_key)
                    .withStyle(style -> style.withColor(modifier.textColor));
            line.append(": ").append(TextOps.withFormatting(level, ChatFormatting.GRAY));
            tooltip.add(line);
        }

        if (!tooltip.isEmpty() && stack.isEnchanted()) {
            tooltip.add(Component.empty());
        }

        return tooltip;
    }

    static int getModifierLevel(ItemStack stack, SoulAlloyModifier modifier) {
        CompoundTag root = Data.get(stack);
        if (!root.contains(MODIFIERS_KEY)) return 0;
        return root.getCompoundOrEmpty(MODIFIERS_KEY).getIntOr(modifier.name(), 0);
    }

    static Map<SoulAlloyModifier, Integer> getModifiers(ItemStack stack) {
        CompoundTag root = Data.get(stack);
        if (root.isEmpty()) return Map.of();

        var modifierMap = new HashMap<SoulAlloyModifier, Integer>();
        var modifierTag = root.getCompoundOrEmpty(MODIFIERS_KEY);
        modifierTag.keySet().forEach(s -> modifierMap.put(SoulAlloyModifier.valueOf(s), modifierTag.getIntOr(s, 0)));
        return modifierMap;
    }

    enum SoulAlloyModifier {

        HASTE(0x007a18, "modifier.conjuring.haste"),
        ABUNDANCE(0xa80f01, "modifier.conjuring.abundance"),
        SCOPE(0x4d8184, "modifier.conjuring.scope"),
        IGNORANCE(0x123f89, "modifier.conjuring.ignorance");

        public final int textColor;
        public final String translation_key;

        SoulAlloyModifier(int textColor, String translation_key) {
            this.textColor = textColor;
            this.translation_key = translation_key;
        }
    }

}
