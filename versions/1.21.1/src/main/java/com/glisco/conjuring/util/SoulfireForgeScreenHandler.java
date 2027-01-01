package com.glisco.conjuring.util;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlockEntity;
import com.glisco.conjuring.shim.ScreenUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SoulfireForgeScreenHandler extends AbstractContainerMenu {

    private final Container inventory;
    private final ContainerData propertyDelegate;

    public SoulfireForgeScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(10), new SimpleContainerData(1));
    }

    public SoulfireForgeScreenHandler(int syncId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(syncId, playerInventory, buffer.readBlockPos());
    }

    private SoulfireForgeScreenHandler(int syncId, Inventory playerInventory, net.minecraft.core.BlockPos pos) {
        this(syncId, playerInventory, resolveContainer(playerInventory, pos), resolveData(playerInventory, pos));
    }

    private static Container resolveContainer(Inventory playerInventory, net.minecraft.core.BlockPos pos) {
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SoulfireForgeBlockEntity forge) {
            return forge;
        }
        return new SimpleContainer(10);
    }

    private static ContainerData resolveData(Inventory playerInventory, net.minecraft.core.BlockPos pos) {
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SoulfireForgeBlockEntity forge) {
            return forge;
        }
        return new SimpleContainerData(1);
    }

    public SoulfireForgeScreenHandler(int syncId, Inventory playerInventory, Container inventory, ContainerData propertyDelegate) {
        super(Conjuring.SOULFIRE_FORGE_MENU_TYPE.get(), syncId);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;
        this.addDataSlots(propertyDelegate);

        // Crafting Inventory
        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 3; ++l) {
                this.addSlot(new Slot(inventory, l + m * 3, 26 + l * 18, 16 + m * 18));
            }
        }

        // Result Slot
        this.addSlot(new Slot(inventory, 9, 134, 34) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 84 + 58));
        }
    }

    public Container getInventory() {
        return inventory;
    }

    public int getProgress() {
        return propertyDelegate.get(0);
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
