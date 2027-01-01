package com.glisco.conjuring.blocks.conjurer;

import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.util.ConjurerScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class ConjurerBlockEntity extends BlockEntity implements Container, WorldlyContainer, MenuProvider {

    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);

    private final ConjurerLogic logic = new ConjurerLogic() {
        @Override
        public void sendStatus(Level world, BlockPos pos, int i) {
            if (world == null || pos == null) return;
            world.blockEvent(pos, ConjuringBlocks.CONJURER.get(), i, 0);
        }

        @Override
        public Level getWorld() {
            return ConjurerBlockEntity.this.level;
        }

        @Override
        public BlockPos getPos() {
            return ConjurerBlockEntity.this.worldPosition;
        }
    };

    public ConjurerBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.CONJURER.get(), pos, state);
    }

    public static void tick(Level world, BlockPos pos, BlockState state, ConjurerBlockEntity conjurer) {
        if (world.isClientSide()) {
            conjurer.getLogic().clientTick(world, pos);
        } else {
            conjurer.getLogic().serverTick((ServerLevel) world, pos);
        }
    }

    public ConjurerLogic getLogic() {
        return logic;
    }

    @Override
    public void setChanged() {
        ConjurerHelper.updateConjurerProperties(this);
        super.setChanged();
    }

    public boolean isActive() {
        return logic.isActive();
    }

    public void setActive(boolean active) {
        this.logic.setActive(active);

        if (this.level == null) return;
        this.level.setBlock(this.worldPosition, this.level.getBlockState(this.worldPosition).setValue(ConjurerBlock.ACTIVE, active), 3);
    }

    public void setRequiresPlayer(boolean requiresPlayer) {
        this.logic.setRequiresPlayer(requiresPlayer);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        this.logic.loadAdditional(tag, this.level, this.worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        this.logic.saveAdditional(tag);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = this.saveCustomOnly(registries);
        tag.remove("SpawnPotentials");
        tag.remove("Items");
        return tag;
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new ConjurerScreenHandler(syncId, playerInventory, this);
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.worldPosition);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        return ContainerHelper.removeItem(items, slot, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.empty();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return false;
    }
}
