package com.glisco.conjuring.util;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.conjurer.ConjurerBlockEntity;
import com.glisco.conjuring.items.ConjuringFocus;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.shim.Data;
import com.glisco.conjuring.shim.ScreenUtils;
import com.glisco.conjuring.shim.ValidatingSlot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ConjurerScreenHandler extends AbstractContainerMenu {

    private final Container inventory;

    public ConjurerScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(5));
    }

    public ConjurerScreenHandler(int syncId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(syncId, playerInventory, resolveContainer(playerInventory, buffer));
    }

    private static Container resolveContainer(Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        var pos = buffer.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof ConjurerBlockEntity conjurer) {
            return conjurer;
        }
        return new SimpleContainer(5);
    }

    public ConjurerScreenHandler(int syncId, Inventory playerInventory, Container inventory) {
        super(Conjuring.CONJURER_MENU_TYPE.get(), syncId);
        this.inventory = inventory;

        this.addSlot(new ValidatingSlot(this.inventory, 0, 77, 41, Slot.Section.CONTAINER, stack -> stack.getItem() instanceof ConjuringFocus && Data.has(stack, "Entity")));

        this.addSlot(new ValidatingSlot(this.inventory, 1, 77, 2, Slot.Section.CONTAINER, stack -> stack.getItem() == ConjuringItems.HASTE_CHARM.get()));
        this.addSlot(new ValidatingSlot(this.inventory, 2, 117, 41, Slot.Section.CONTAINER, stack -> stack.getItem() == ConjuringItems.ABUNDANCE_CHARM.get()));
        this.addSlot(new ValidatingSlot(this.inventory, 3, 77, 80, Slot.Section.CONTAINER, stack -> stack.getItem() == ConjuringItems.SCOPE_CHARM.get()));
        this.addSlot(new ValidatingSlot(this.inventory, 4, 38, 41, Slot.Section.CONTAINER, stack -> stack.getItem() == ConjuringItems.IGNORANCE_CHARM.get()));

        this.addStandardInventorySlots(playerInventory, 8, 110);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        return ScreenUtils.handleSlotTransfer(this, player, invSlot, this.inventory.getContainerSize());
    }
}
