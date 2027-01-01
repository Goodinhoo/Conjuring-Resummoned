package com.glisco.conjuring.shim;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ScreenUtils {
    private ScreenUtils() {}

    public static ItemStack handleSlotTransfer(AbstractContainerMenu menu, Player player, int slotIndex, int containerSize) {
        Slot slot = menu.slots.get(slotIndex);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int playerStart = containerSize;
        int playerEnd = menu.slots.size();
        if (slotIndex < containerSize) {
            if (!moveItemStackTo(menu, stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(menu, stack, 0, containerSize, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    /**
     * Reimplementation of {@link AbstractContainerMenu#moveItemStackTo(ItemStack, int, int, boolean)}
     * which is protected in vanilla and therefore not callable from this helper.
     */
    private static boolean moveItemStackTo(AbstractContainerMenu menu, ItemStack itemStack, int startSlot, int endSlot, boolean backwards) {
        boolean anythingChanged = false;
        int destSlot = startSlot;
        if (backwards) {
            destSlot = endSlot - 1;
        }

        if (itemStack.isStackable()) {
            while (!itemStack.isEmpty() && (backwards ? destSlot >= startSlot : destSlot < endSlot)) {
                Slot slot = menu.slots.get(destSlot);
                ItemStack target = slot.getItem();
                if (!target.isEmpty() && ItemStack.isSameItemSameComponents(itemStack, target)) {
                    int totalStack = target.getCount() + itemStack.getCount();
                    int maxStackSize = slot.getMaxStackSize(target);
                    if (totalStack <= maxStackSize) {
                        itemStack.setCount(0);
                        target.setCount(totalStack);
                        slot.setChanged();
                        anythingChanged = true;
                    } else if (target.getCount() < maxStackSize) {
                        itemStack.shrink(maxStackSize - target.getCount());
                        target.setCount(maxStackSize);
                        slot.setChanged();
                        anythingChanged = true;
                    }
                }

                if (backwards) {
                    destSlot--;
                } else {
                    destSlot++;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            if (backwards) {
                destSlot = endSlot - 1;
            } else {
                destSlot = startSlot;
            }

            while (backwards ? destSlot >= startSlot : destSlot < endSlot) {
                Slot slotx = menu.slots.get(destSlot);
                ItemStack targetx = slotx.getItem();
                if (targetx.isEmpty() && slotx.mayPlace(itemStack)) {
                    int maxStackSize = slotx.getMaxStackSize(itemStack);
                    slotx.setByPlayer(itemStack.split(Math.min(itemStack.getCount(), maxStackSize)));
                    slotx.setChanged();
                    anythingChanged = true;
                    break;
                }

                if (backwards) {
                    destSlot--;
                } else {
                    destSlot++;
                }
            }
        }

        return anythingChanged;
    }
}
