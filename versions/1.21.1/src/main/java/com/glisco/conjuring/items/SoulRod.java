package com.glisco.conjuring.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SoulRod extends Item {

    public SoulRod(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
