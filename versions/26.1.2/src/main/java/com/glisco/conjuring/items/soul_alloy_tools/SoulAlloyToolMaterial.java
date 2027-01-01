package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;

public final class SoulAlloyToolMaterial {

    public static final ToolMaterial INSTANCE = new ToolMaterial(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            2500,
            10.0F,
            5.0F,
            18,
            ItemTags.create(Identifier.fromNamespaceAndPath(Conjuring.MOD_ID, "soul_alloy_repair"))
    );

    private SoulAlloyToolMaterial() {
    }
}
