package com.glisco.conjuring.blocks;

import com.glisco.conjuring.shim.WorldOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.renderedItem);

        if (linkedFunnel == null) {
            output.putIntArray("LinkedFunnel", new int[0]);
        } else {
            output.putIntArray("LinkedFunnel", new int[]{linkedFunnel.getX(), linkedFunnel.getY(), linkedFunnel.getZ()});
        }

        output.putBoolean("Active", active);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.renderedItem = input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

        int[] funnelPos = input.getIntArray("LinkedFunnel").orElse(new int[0]);
        if (funnelPos.length > 0) {
            this.linkedFunnel = new BlockPos(funnelPos[0], funnelPos[1], funnelPos[2]);
        } else {
            this.linkedFunnel = null;
        }

        active = input.getBooleanOr("Active", false);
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

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            if (!this.renderedItem.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.renderedItem);
            }

            if (this.isLinked()) {
                if (this.level.getBlockEntity(this.linkedFunnel) instanceof RitualCore core) {
                    core.removePedestal(pos, this.isActive());
                }
            }
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }
}
