package com.glisco.conjuring.shim;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class InventoryIO {
    private InventoryIO() {}

    public static CompoundTag write(List<ItemStack> items) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                final String key = "s" + i;
                ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, stack).result().ifPresent(t -> tag.put(key, t));
            }
        }
        return tag;
    }

    public static void read(CompoundTag tag, List<ItemStack> items) {
        for (int i = 0; i < items.size(); i++) {
            String key = "s" + i;
            if (tag.contains(key)) {
                final int index = i;
                ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, tag.get(key)).result().ifPresentOrElse(
                        s -> items.set(index, s), () -> items.set(index, ItemStack.EMPTY));
            } else {
                items.set(i, ItemStack.EMPTY);
            }
        }
    }
}
