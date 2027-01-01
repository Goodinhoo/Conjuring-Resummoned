package com.glisco.conjuring.shim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class ItemOps {
    private ItemOps() {}

    public static ItemStack singleCopy(ItemStack stack) {
        return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
    }

    public static boolean canStack(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(a, b) && a.getCount() + b.getCount() <= a.getMaxStackSize();
    }

    public static boolean emptyAwareDecrement(ItemStack stack) {
        if (stack.isEmpty()) return false;
        stack.shrink(1);
        return !stack.isEmpty();
    }

    public static void decrementPlayerHandItem(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isCreative()) return;
        if (!emptyAwareDecrement(stack)) player.setItemInHand(hand, ItemStack.EMPTY);
    }

    public static void store(ItemStack stack, CompoundTag tag, String key) {
        if (stack == null || stack.isEmpty()) return;
        ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, stack).result().ifPresent(t -> tag.put(key, t));
    }

    public static ItemStack get(CompoundTag tag, String key) {
        if (!tag.contains(key)) return ItemStack.EMPTY;
        Tag t = tag.get(key);
        if (t == null) return ItemStack.EMPTY;
        return ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, t).result().orElse(ItemStack.EMPTY);
    }

    public static void scatter(Level world, BlockPos pos, List<ItemStack> stacks) {
        scatter(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stacks);
    }

    public static void scatter(Level world, double x, double y, double z, List<ItemStack> stacks) {
        if (world.isClientSide()) return;
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) Containers.dropItemStack(world, x, y, z, stack);
        }
    }
}
