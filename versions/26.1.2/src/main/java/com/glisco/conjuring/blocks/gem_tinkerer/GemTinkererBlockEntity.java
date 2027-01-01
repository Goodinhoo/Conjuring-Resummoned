package com.glisco.conjuring.blocks.gem_tinkerer;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.shim.ContainerRecipeInput;
import com.glisco.conjuring.shim.ItemOps;
import com.glisco.conjuring.shim.LinearProcess;
import com.glisco.conjuring.shim.LinearProcessExecutor;
import com.glisco.conjuring.shim.WorldOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GemTinkererBlockEntity extends BlockEntity {

    private static final LinearProcess<GemTinkererBlockEntity> PROCESS = new LinearProcess<>(200);

    private final NonNullList<ItemStack> inventory = NonNullList.withSize(5, ItemStack.EMPTY);
    private final LinearProcessExecutor<GemTinkererBlockEntity> executor;
    private @Nullable GemTinkererRecipe cachedRecipe;

    private boolean particlesShown = false;

    public GemTinkererBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.GEM_TINKERER.get(), pos, state);
        this.executor = PROCESS.createExecutor(this);
    }

    public static void tick(Level world, BlockPos pos, BlockState state, GemTinkererBlockEntity tinkerer) {
        tinkerer.executor.tick();
    }

    @Override
    public void setLevel(Level world) {
        super.setLevel(world);
        PROCESS.configureExecutor(executor, world != null && world.isClientSide());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        inventory.clear();
        ContainerHelper.loadAllItems(input, inventory);
        CompoundTag state = new CompoundTag();
        state.putBoolean("Running", input.getBooleanOr("Running", false));
        state.putInt("ProcessTick", input.getIntOr("ProcessTick", 0));
        executor.readState(state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, inventory);
        output.putBoolean("Running", executor.running());
        output.putInt("ProcessTick", executor.getProcessTick());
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

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null) WorldOps.updateIfOnServer(this.level, this.worldPosition);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && !this.level.isClientSide()) {
            ItemOps.scatter(this.level, pos, this.inventory);
        }
        super.preRemoveSideEffects(pos, state);
    }

    public boolean verifyRecipe() {
        if (!(this.level instanceof ServerLevel serverLevel)) return false;

        SimpleContainer testInventory = new SimpleContainer(5);
        for (int i = 0; i < inventory.size(); i++) {
            testInventory.setItem(i, inventory.get(i));
        }

        Optional<RecipeHolder<GemTinkererRecipe>> recipeOptional = serverLevel.recipeAccess()
                .getRecipeFor(Conjuring.GEM_TINKERER_RECIPE_TYPE.get(), new ContainerRecipeInput(testInventory), serverLevel);
        if (recipeOptional.isEmpty()) return false;

        cachedRecipe = recipeOptional.get().value();
        return true;
    }

    public InteractionResult onUse(Player player) {

        if (verifyRecipe()) {
            if (level != null && level.isClientSide()) return InteractionResult.SUCCESS;

            executor.begin();
            setChanged();

            return InteractionResult.SUCCESS;
        }

        if (!(inventory.get(0).getItem() instanceof com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool)) return InteractionResult.PASS;

        List<com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool.SoulAlloyModifier> presentModifiers = new ArrayList<>();

        for (int i = 1; i < inventory.size(); i++) {
            if (inventory.get(i).isEmpty()) continue;
            if (!(inventory.get(i).getItem() instanceof com.glisco.conjuring.items.GemItem gemItem)) return InteractionResult.PASS;

            final var modifier = gemItem.getModifier();
            presentModifiers.add(modifier);
        }

        if (presentModifiers.size() < 1) return InteractionResult.PASS;
        if (!com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool.canAddModifiers(inventory.get(0), presentModifiers)) return InteractionResult.PASS;

        if (level != null && !level.isClientSide()) {
            executor.begin();
            setChanged();
            if (player instanceof ServerPlayer serverPlayer) {
                Conjuring.GEM_TINKERING_CRITERION.get().trigger(serverPlayer);
            }
        }

        return InteractionResult.SUCCESS;
    }

    public NonNullList<ItemStack> getInventory() {
        return inventory;
    }

    public boolean isRunning() {
        return executor.running();
    }

    public double getScalar() {
        return executor.getProcessTick() < 100 ? 1 + executor.getProcessTick() / 4d : 1 + ((200 - executor.getProcessTick()) / 4d);
    }

    public boolean particles() {
        if (!particlesShown && executor.getProcessTick() == 100) {
            particlesShown = true;
            return true;
        }

        return false;
    }

    public boolean isCraftingComplete() {
        return executor.getProcessTick() > 100;
    }

    static {
        PROCESS.whenFinishedClient((executor, tinkerer) -> executor.getTarget().particlesShown = false);

        PROCESS.addServerEvent(1, (executor, tinkerer) -> {
            if (tinkerer.world( ) != null) {
                tinkerer.world().playSound(null, tinkerer.getBlockPos(), SoundEvents.EVOKER_PREPARE_ATTACK, SoundSource.BLOCKS, 0.25f, 0);
            }
        });

        PROCESS.addServerEvent(100, (executor, tinkerer) -> {
            final var inventory = tinkerer.getInventory();

            if (tinkerer.world() != null) {
                tinkerer.world().playSound(null, tinkerer.getBlockPos(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 0);
            }
            tinkerer.verifyRecipe();

            if (tinkerer.cachedRecipe == null) {
                for (int i = 1; i < inventory.size(); i++) {
                    if (!(inventory.get(i).getItem() instanceof com.glisco.conjuring.items.GemItem gem)) continue;
                    if (!com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool.canAddModifier(inventory.get(0), gem.getModifier())) continue;

                    com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool.addModifier(inventory.get(0), gem.getModifier());
                    inventory.set(i, ItemStack.EMPTY);
                }
            } else {
                inventory.clear();
                inventory.set(0, tinkerer.cachedRecipe.getResult());
            }

            tinkerer.cachedRecipe = null;
            tinkerer.setChanged();
        });

        PROCESS.finish();
    }

    private Level world() {
        return this.level;
    }
}
