package com.glisco.conjuring.blocks.soulfire_forge;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.ContainerRecipeInput;
import com.glisco.conjuring.shim.ItemOps;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import com.glisco.conjuring.util.SoulfireForgeScreenHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SoulfireForgeBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider, ContainerData {

    public static final BlockEntityTicker<SoulfireForgeBlockEntity> SERVER_TICKER = (world, pos, state, blockEntity) -> blockEntity.tickServer();
    public static final BlockEntityTicker<SoulfireForgeBlockEntity> CLIENT_TICKER = (world, pos, state, blockEntity) -> blockEntity.tickClient();

    private final NonNullList<ItemStack> items = NonNullList.withSize(10, ItemStack.EMPTY);

    private static final int[] SIDE_AND_TOP_SLOTS = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int[] BOTTOM_SLOT = new int[]{9};

    private int progress;
    private int smeltTime;
    private int targetSmeltTime;
    private SoulfireForgeRecipe cachedRecipe;

    public SoulfireForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.SOULFIRE_FORGE.get(), pos, state);
    }

    public void tickClient() {
        if (level == null) return;
        if (!getBlockState().getValue(SoulfireForgeBlock.BURNING)) return;

        final Vec3 loc = Vec3.atLowerCornerOf(worldPosition);
        ClientParticles.setParticleCount(4);
        ClientParticles.spawnPrecise(ParticleTypes.SMOKE, level, loc.add(.5, .6, .5), .3, 0, .3);
    }

    public void tickServer() {
        if (level == null) return;
        if (!getBlockState().getValue(SoulfireForgeBlock.BURNING) || !updateCachedRecipe()) return;

        targetSmeltTime = cachedRecipe.getSmeltTime();

        if (smeltTime == targetSmeltTime) {
            this.decrementCraftingItems();
            this.incrementOutput(cachedRecipe.getResult());

            this.progress = 0;
            this.smeltTime = 0;

            level.setBlock(worldPosition, level.getBlockState(worldPosition).setValue(SoulfireForgeBlock.BURNING, false), Block.UPDATE_ALL);
            this.setChanged();
        } else {
            this.smeltTime++;
            this.progress = Math.round(((float) smeltTime / (float) targetSmeltTime) * 32);

            if (level.getRandom().nextDouble() < .05) {
                ConjuringParticleEvents.SOULFIRE_FORGE_SOULS.spawn(level, Vec3.atLowerCornerOf(worldPosition), null);
            }
        }

        level.updateNeighbourForOutputSignal(worldPosition, ConjuringBlocks.SOULFIRE_FORGE.get());
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private boolean updateCachedRecipe() {
        if (!(level instanceof ServerLevel serverLevel)) return false;

        var recipe = serverLevel.getRecipeManager().getRecipeFor(
                Conjuring.SOULFIRE_FORGE_RECIPE_TYPE.get(), new ContainerRecipeInput(this), serverLevel);
        if (recipe.isPresent()) {
            this.cachedRecipe = recipe.get().value();
            return ItemOps.canStack(this.items.get(9), this.cachedRecipe.getResult());
        } else {
            this.progress = 0;
            this.smeltTime = 0;
            return false;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Progress", progress);
        tag.putInt("SmeltTime", smeltTime);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        this.progress = tag.getInt("Progress");
        this.smeltTime = tag.getInt("SmeltTime");
    }

    public boolean isRunning() {
        return smeltTime > 0;
    }

    public int getProgress() {
        return progress;
    }

    public void finishInstantly() {
        if (level == null || level.isClientSide()) return;

        this.smeltTime = targetSmeltTime;
        ConjuringParticleEvents.CONJURER_SUMMON.spawn(level, Vec3.atLowerCornerOf(this.worldPosition), null);
    }

    // ContainerData

    @Override
    public int get(int index) {
        return progress;
    }

    @Override
    public void set(int index, int value) {
        progress = value;
    }

    @Override
    public int getCount() {
        return 1;
    }

    // MenuProvider

    @Override
    public Component getDisplayName() {
        return Component.translatable("conjuring.gui.soulfire_forge");
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new SoulfireForgeScreenHandler(syncId, inv, this, this);
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.worldPosition);
    }

    // Container / WorldlyContainer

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
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? BOTTOM_SLOT : SIDE_AND_TOP_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return slot != 9 && items.get(slot).isEmpty();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot == 9;
    }

    private void decrementCraftingItems() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = items.get(i);
            if (!ItemOps.emptyAwareDecrement(stack)) items.set(i, ItemStack.EMPTY);
        }
    }

    private void incrementOutput(ItemStack craftingResult) {
        if (items.get(9).isEmpty()) {
            items.set(9, craftingResult);
        } else {
            items.get(9).grow(craftingResult.getCount());
        }
    }
}
