package com.glisco.conjuring.shim;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/** Helper for the custom compound data that the original mod stored in ItemStack NBT. */
public final class Data {
    private Data() {}

    public static CompoundTag get(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static boolean has(ItemStack stack, String key) {
        return stack.has(DataComponents.CUSTOM_DATA) && get(stack).contains(key);
    }

    public static void set(ItemStack stack, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> action) {
        CompoundTag tag = get(stack);
        action.accept(tag);
        set(stack, tag);
    }

    public static void updateCompound(ItemStack stack, String key, Consumer<CompoundTag> action) {
        update(stack, tag -> {
            CompoundTag child = tag.getCompoundOrEmpty(key);
            action.accept(child);
            if (child.isEmpty()) tag.remove(key);
            else tag.put(key, child);
        });
    }

    public static void remove(ItemStack stack, String key) {
        update(stack, tag -> tag.remove(key));
    }

    public static boolean getBoolean(ItemStack stack, String key) {
        return get(stack).getBooleanOr(key, false);
    }

    public static int getInt(ItemStack stack, String key, int def) {
        return get(stack).getIntOr(key, def);
    }

    public static CompoundTag getCompound(ItemStack stack, String key) {
        return get(stack).getCompoundOrEmpty(key);
    }

    public static void setUuid(ItemStack stack, String key, java.util.UUID uuid) {
        update(stack, tag -> tag.putIntArray(key, new int[]{
                (int) (uuid.getMostSignificantBits() >> 32),
                (int) uuid.getMostSignificantBits(),
                (int) (uuid.getLeastSignificantBits() >> 32),
                (int) uuid.getLeastSignificantBits()
        }));
    }

    public static java.util.UUID getUuid(ItemStack stack, String key) {
        int[] data = get(stack).getIntArray(key).orElse(null);
        if (data == null || data.length != 4) return null;
        long msb = ((long) data[0] << 32) | (data[1] & 0xFFFFFFFFL);
        long lsb = ((long) data[2] << 32) | (data[3] & 0xFFFFFFFFL);
        return new java.util.UUID(msb, lsb);
    }
}
