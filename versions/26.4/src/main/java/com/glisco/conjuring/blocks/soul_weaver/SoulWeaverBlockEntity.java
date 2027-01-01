package com.glisco.conjuring.blocks.soul_weaver;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.BlackstonePedestalBlockEntity;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.RitualCore;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.ClientSoundHelper;
import com.glisco.conjuring.shim.ContainerRecipeInput;
import com.glisco.conjuring.shim.LinearProcess;
import com.glisco.conjuring.shim.LinearProcessExecutor;
import com.glisco.conjuring.shim.VectorRandomUtils;
import com.glisco.conjuring.shim.WorldOps;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SoulWeaverBlockEntity extends BlockEntity implements RitualCore {

    private static final LinearProcess<SoulWeaverBlockEntity> PROCESS = new LinearProcess<>(165);

    private final List<BlockPos> pedestals = new ArrayList<>();

    @NotNull
    private ItemStack item = ItemStack.EMPTY;
    private boolean lit = false;

    private final LinearProcessExecutor<SoulWeaverBlockEntity> ritualExecutor;
    private RecipeHolder<SoulWeaverRecipe> cachedRecipe = null;
    @Nullable
    private Identifier pendingRecipeId = null;

    public SoulWeaverBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.SOUL_WEAVER.get(), pos, state);
        this.ritualExecutor = PROCESS.createExecutor(this);
    }

    public static void tick(Level world, BlockPos pos, BlockState state, SoulWeaverBlockEntity weaver) {
        weaver.ritualExecutor.tick();
    }

    @Override
    public void setLevel(Level world) {
        super.setLevel(world);
        PROCESS.configureExecutor(ritualExecutor, world != null && world.isClientSide());
        if (world instanceof ServerLevel serverLevel && cachedRecipe == null && pendingRecipeId != null) {
            this.cachedRecipe = resolveCachedRecipe(serverLevel);
        }
    }

    @Nullable
    private RecipeHolder<SoulWeaverRecipe> resolveCachedRecipe(ServerLevel serverLevel) {
        if (pendingRecipeId == null) return null;
        try {
            ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key = ResourceKey.create(Registries.RECIPE, pendingRecipeId);
            return serverLevel.recipeAccess().byKey(key)
                    .filter(holder -> holder.value() instanceof SoulWeaverRecipe)
                    .map(holder -> {
                        @SuppressWarnings("unchecked")
                        RecipeHolder<SoulWeaverRecipe> typed = (RecipeHolder<SoulWeaverRecipe>) (RecipeHolder<?>) holder;
                        return typed;
                    })
                    .orElse(null);
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loadPedestals(input, pedestals);

        CompoundTag state = new CompoundTag();
        state.putBoolean("Running", input.getBooleanOr("Running", false));
        state.putInt("ProcessTick", input.getIntOr("ProcessTick", 0));
        ritualExecutor.readState(state);

        this.item = input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

        this.cachedRecipe = null;
        this.pendingRecipeId = null;
        var recipeId = input.getString("CachedRecipe");
        if (recipeId.isPresent()) {
            try {
                this.pendingRecipeId = Identifier.parse(recipeId.get());
            } catch (Exception ignored) {
                this.pendingRecipeId = null;
            }
        }
        if (this.pendingRecipeId != null && level instanceof ServerLevel serverLevel) {
            this.cachedRecipe = resolveCachedRecipe(serverLevel);
        }

        lit = input.getBooleanOr("Lit", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        savePedestals(output, pedestals);

        output.putBoolean("Running", ritualExecutor.running());
        output.putInt("ProcessTick", ritualExecutor.getProcessTick());

        output.store("Item", ItemStack.OPTIONAL_CODEC, item);
        Identifier recipeId = cachedRecipe != null ? cachedRecipe.id().identifier() : pendingRecipeId;
        if (recipeId != null) output.putString("CachedRecipe", recipeId.toString());

        output.putBoolean("Lit", lit);
    }

    public boolean linkPedestal(BlockPos pedestal) {
        if (pedestals.size() >= 4) return false;

        if (!pedestals.contains(pedestal)) pedestals.add(pedestal);
        if (level != null && level.isClientSide()) {
            ClientParticles.setParticleCount(25);
            ClientParticles.spawnLine(ParticleTypes.WITCH, level, Vec3.atLowerCornerOf(worldPosition).add(0.5, 0.4, 0.5), Vec3.atLowerCornerOf(pedestal).add(0.5, 0.75, 0.5), 0);
        }
        this.setChanged();
        return true;
    }

    public boolean removePedestal(BlockPos pedestal, boolean pedestalActive) {
        boolean returnValue = pedestals.remove(pedestal);
        this.setChanged();

        if (level != null && !level.isClientSide()) {
            ConjuringParticleEvents.UNLINK_WEAVER.spawn(level, Vec3.atLowerCornerOf(worldPosition), pedestal);
        }

        ritualExecutor.cancel();

        return returnValue;
    }

    @NotNull
    public ItemStack getItem() {
        return item;
    }

    public void setItem(@NotNull ItemStack stack) {
        item = stack;
        setChanged();
    }

    @Override
    public List<BlockPos> getPedestalPositions() {
        return pedestals;
    }

    @Override
    public boolean tryStartRitual(Player player) {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        if (!verifyRecipe() || !isLit()) return false;

        if (serverLevel.getRandom().nextDouble() < 0.014) {
            serverLevel.playSound(null, worldPosition, Conjuring.WEEE.get(), SoundSource.BLOCKS, 1, 1);
        } else {
            serverLevel.playSound(null, worldPosition, SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 1, 0);
        }

        ritualExecutor.begin();
        setChanged();
        return true;
    }

    public boolean verifyRecipe() {
        if (!(level instanceof ServerLevel serverLevel)) return false;
        if (item.isEmpty()) return false;

        SimpleContainer testInventory = new SimpleContainer(5);
        testInventory.setItem(0, item);

        int index = 1;
        for (BlockPos pedestal : pedestals) {
            if (index >= 5) break;
            if (!(level.getBlockEntity(pedestal) instanceof BlackstonePedestalBlockEntity entity)) return false;
            if (entity.getItem().isEmpty()) return false;
            testInventory.setItem(index, entity.getItem());
            index++;
        }

        var recipeOptional = serverLevel.recipeAccess().getRecipeFor(
                Conjuring.SOUL_WEAVER_RECIPE_TYPE.get(), new ContainerRecipeInput(testInventory), serverLevel);
        if (recipeOptional.isEmpty()) {
            this.cachedRecipe = null;
            this.pendingRecipeId = null;
            return false;
        }

        this.cachedRecipe = recipeOptional.get();
        this.pendingRecipeId = this.cachedRecipe.id().identifier();
        return true;
    }

    public void onBroken() {
        if (level != null && !level.isClientSide() && !item.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1.25, worldPosition.getZ(), item);
        }
        ritualExecutor.cancel();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        onBroken();
        super.preRemoveSideEffects(pos, state);
    }

    public double getShakeScaleFactor() {
        return ritualExecutor.getProcessTick() > 40 ? ritualExecutor.getProcessTick() * 0.001 : 0;
    }

    public boolean isLit() {
        return lit;
    }

    public void setLit(boolean lit) {
        this.lit = lit;
        setChanged();
    }

    public boolean isRunning() {
        return ritualExecutor.running();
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

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null) WorldOps.updateIfOnServer(level, worldPosition);
    }

    static {
        PROCESS.addClientStep(0, 5, (executor, weaver) -> {
            if (weaver.level == null) return;
            for (BlockPos pos : weaver.pedestals) {
                if (!(weaver.level.getBlockEntity(pos) instanceof BlackstonePedestalBlockEntity)) continue;
                BlockPos pVector = pos.subtract(weaver.worldPosition);

                ClientParticles.setVelocity(new Vec3(pVector.getX() * 0.115, 0, pVector.getZ() * 0.115));
                ClientParticles.spawnWithMaxAge(ParticleTypes.SOUL_FIRE_FLAME, Vec3.atLowerCornerOf(weaver.worldPosition).add(0.5, 0.4, 0.5), 10);
            }
        });

        PROCESS.addClientEvent(10, (executor, weaver) -> {
            if (weaver.level == null) return;
            ClientParticles.setParticleCount(16);
            ClientParticles.persist();

            for (BlockPos pedestal : weaver.pedestals) {
                ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.LAVA, weaver.level, pedestal, new Vec3(0.5, 1.25, 0.5), 0.1);
            }

            ClientParticles.reset();
        });

        PROCESS.addClientStep(10, 155, (executor, weaver) -> {
            final Level world = weaver.level;
            final BlockPos pos = weaver.worldPosition;
            if (world == null) return;

            if (executor.getProcessTick() % 2 == 0) {
                if (executor.getProcessTick() < 140) {
                    for (BlockPos pedestalPos : weaver.pedestals) {
                        if (!(world.getBlockEntity(pedestalPos) instanceof BlackstonePedestalBlockEntity pedestal)) continue;
                        if (!pedestal.isActive()) continue;

                        BlockPos p = pedestalPos.above();
                        BlockPos pVector = pedestalPos.subtract(weaver.worldPosition);
                        Vec3 particleOrigin = VectorRandomUtils.getRandomOffset(world, new Vec3(0.5, 0.3, 0.5).add(Vec3.atLowerCornerOf(p)), 0.1);

                        ClientParticles.setVelocity(new Vec3(pVector.getX() * -0.055f, -0.05f, pVector.getZ() * -0.055f));
                        ClientParticles.spawnWithMaxAge(ParticleTypes.SOUL, particleOrigin, 30);
                    }
                }

                if (executor.getProcessTick() > 33) {
                    ClientParticles.setParticleCount(2);
                    ClientParticles.spawnCenteredOnBlock(ParticleTypes.SOUL_FIRE_FLAME, world, pos.above(), 0.45f);

                    ClientParticles.setVelocity(new Vec3(0.05, 0.03, 0));
                    ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, pos, new Vec3(0.5, 0.3, 0.5), 0.1);

                    ClientParticles.setVelocity(new Vec3(-0.05, 0.03, 0));
                    ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, pos, new Vec3(0.5, 0.3, 0.5), 0.1);

                    ClientParticles.setVelocity(new Vec3(0, 0.03, 0.05));
                    ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, pos, new Vec3(0.5, 0.3, 0.5), 0.1);

                    ClientParticles.setVelocity(new Vec3(0, 0.03, -0.05));
                    ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, pos, new Vec3(0.5, 0.3, 0.5), 0.1);
                }
            }
        });

        PROCESS.whenFinishedClient((executor, weaver) -> {
            if (weaver.level == null || !weaver.level.isClientSide()) return;
            ClientSoundHelper.stopSound(Identifier.withDefaultNamespace("block.beacon.ambient"), SoundSource.BLOCKS);

            BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GILDED_BLACKSTONE.defaultBlockState());

            ClientParticles.setParticleCount(30);
            ClientParticles.spawnWithOffsetFromBlock(particle, weaver.level, weaver.worldPosition, new Vec3(0.5, 1.3, 0.5), 0.2);

            ClientParticles.setParticleCount(40);
            ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.LAVA, weaver.level, weaver.worldPosition, new Vec3(0.5, 1.25, 0.5), 0.15);
        });

        PROCESS.addServerEvent(10, (executor, weaver) -> {
            if (weaver.level == null) return;
            for (BlockPos pedestal : weaver.pedestals) {
                if (weaver.level.getBlockEntity(pedestal) instanceof BlackstonePedestalBlockEntity pedestalEntity) {
                    pedestalEntity.setActive(true);
                    pedestalEntity.setItem(ItemStack.EMPTY);
                }
            }
        });

        PROCESS.addServerEvent(15, (executor, weaver) -> {
            if (weaver.level == null) return;
            weaver.level.playSound(null, weaver.worldPosition, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.5f, 0.7f);
        });

        PROCESS.addServerEvent(127, (executor, weaver) -> {
            if (weaver.level == null) return;
            weaver.level.playSound(null, weaver.worldPosition, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.15f, 2f);
        });

        PROCESS.whenFinishedServer((executor, weaver) -> {
            if (weaver.level == null) return;
            var cachedRecipe = weaver.cachedRecipe;
            if (cachedRecipe == null && weaver.pendingRecipeId != null && weaver.level instanceof ServerLevel serverLevel) {
                cachedRecipe = weaver.resolveCachedRecipe(serverLevel);
            }
            weaver.level.playSound(null, weaver.worldPosition, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 1, 0);

            for (BlockPos pedestal : weaver.pedestals) {
                if (weaver.level.getBlockEntity(pedestal) instanceof BlackstonePedestalBlockEntity pedestalEntity) {
                    pedestalEntity.setActive(false);
                }
            }

            if (cachedRecipe != null) {
                if (cachedRecipe.value().transferTag) {
                    ItemStack output = cachedRecipe.value().getResult();
                    output.applyComponents(weaver.getItem().getComponentsPatch());
                    weaver.setItem(output);
                } else {
                    weaver.setItem(cachedRecipe.value().getResult());
                }
            }

            weaver.setLit(false);
            weaver.cachedRecipe = null;
            weaver.pendingRecipeId = null;
        });

        PROCESS.onCancelledServer((executor, weaver) -> {
            final Level world = weaver.level;
            if (world == null) return;
            final BlockPos pos = weaver.worldPosition;

            for (BlockPos pedestal : weaver.pedestals) {
                if (world.getBlockEntity(pedestal) instanceof BlackstonePedestalBlockEntity pedestalEntity) {
                    pedestalEntity.setActive(false);
                }
            }

            if (world instanceof ServerLevel serverLevel) {
                var playerList = serverLevel.getServer().getPlayerList();
                playerList.broadcast(null, pos.getX(), pos.getY(), pos.getZ(), 25, world.dimension(),
                        new ClientboundLevelParticlesPacket(ParticleTypes.LARGE_SMOKE, false, false,
                                pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 0.15f, 0.15f, 0.15f, 0.05f, 15));

                playerList.broadcast(null, pos.getX(), pos.getY(), pos.getZ(), 25, world.dimension(),
                        new ClientboundStopSoundPacket(Identifier.withDefaultNamespace("block.beacon.ambient"), SoundSource.BLOCKS));
            }

            world.playSound(null, pos, SoundEvents.WITHER_HURT, SoundSource.BLOCKS, 1f, 0f);

            weaver.cachedRecipe = null;
            weaver.pendingRecipeId = null;
            weaver.setLit(false);
            weaver.setItem(ItemStack.EMPTY);
        });

        PROCESS.finish();
    }
}
