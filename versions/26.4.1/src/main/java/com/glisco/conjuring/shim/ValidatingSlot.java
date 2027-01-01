package com.glisco.conjuring.shim;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class ValidatingSlot extends Slot {
    private final Predicate<ItemStack> predicate;

    public ValidatingSlot(Container container, int slot, int x, int y, Predicate<ItemStack> predicate) {
        this(container, slot, x, y, Slot.Section.CONTAINER, predicate);
    }

    public ValidatingSlot(Container container, int slot, int x, int y, Slot.Section section, Predicate<ItemStack> predicate) {
        super(container, slot, x, y, section);
        this.predicate = predicate;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return predicate.test(stack);
    }
}
