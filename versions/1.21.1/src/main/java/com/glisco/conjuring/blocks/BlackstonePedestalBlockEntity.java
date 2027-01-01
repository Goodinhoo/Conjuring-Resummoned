package com.glisco.conjuring.blocks;

import com.glisco.conjuring.shim.WorldOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlackstonePedestalBlockEntity extends BlockEntity {

    @NotNull
    private ItemStack renderedItem = ItemStack.EMPTY;
    private boolean active = false;
    private BlockPos linkedFunnel = null;

    public BlackstonePedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.BLACKSTONE_PEDESTAL.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Item", this.renderedItem.saveOptional(registries));

        if (linkedFunnel == null) {
            tag.putIntArray("LinkedFunnel", new int[0]);
        } else {
            tag.putIntArray("LinkedFunnel", new int[]{linkedFunnel.getX(), linkedFunnel.getY(), linkedFunnel.getZ()});
        }

        tag.putBoolean("Active", active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Item")) {
            this.renderedItem = ItemStack.parse(registries, tag.get("Item")).orElse(ItemStack.EMPTY);
        } else {
            this.renderedItem = ItemStack.EMPTY;
        }

        int[] funnelPos = tag.getIntArray("LinkedFunnel");
        if (funnelPos.length > 0) {
            this.linkedFunnel = new BlockPos(funnelPos[0], funnelPos[1], funnelPos[2]);
        } else {
            this.linkedFunnel = null;
        }

        active = tag.getBoolean("Active");
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null) WorldOps.updateIfOnServer(this.level, this.getBlockPos());
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        this.setChanged();
    }

    public void setLinkedFunnel(BlockPos linkedFunnel) {
        this.linkedFunnel = linkedFunnel;
        this.setChanged();
    }

    public BlockPos getLinkedFunnel() {
        return linkedFunnel;
    }

    public boolean isLinked() {
        return linkedFunnel != null;
    }

    public void setItem(@NotNull ItemStack item) {
        this.renderedItem = item;
        this.setChanged();
    }

    @NotNull
    public ItemStack getItem() {
        return renderedItem;
    }

    public void onRemoved() {
        if (this.level == null || this.level.isClientSide()) return;

        if (!this.renderedItem.isEmpty()) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), this.renderedItem);
            this.renderedItem = ItemStack.EMPTY;
        }

        if (this.isLinked()) {
            if (this.level.getBlockEntity(this.linkedFunnel) instanceof RitualCore core) {
                core.removePedestal(this.worldPosition, this.isActive());
            }
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
