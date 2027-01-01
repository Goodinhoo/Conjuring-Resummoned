package com.glisco.conjuring.shim;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** Adapts a Container (or a range of its slots) to the 26.1 RecipeInput interface. */
public class ContainerRecipeInput implements RecipeInput {
    private final Container container;
    private final int offset;
    private final int size;

    public ContainerRecipeInput(Container container, int offset, int size) {
        this.container = container;
        this.offset = offset;
        this.size = size;
    }

    public ContainerRecipeInput(Container container) {
        this(container, 0, container.getContainerSize());
    }

    @Override
    public ItemStack getItem(int index) {
        if (index < 0 || index >= this.size) {
            throw new IllegalArgumentException("index out of range: " + index);
        }
        return this.container.getItem(this.offset + index);
    }

    @Override
    public int size() {
        return this.size;
    }
}
