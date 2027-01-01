package com.glisco.conjuring.blocks;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.ConjuringFocus;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.Data;
import com.glisco.conjuring.shim.LinearProcess;
import com.glisco.conjuring.shim.LinearProcessExecutor;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SoulFunnelBlockEntity extends BlockEntity implements RitualCore {

    public static final BlockEntityTicker<SoulFunnelBlockEntity> SERVER_TICKER = (world1, pos1, state, blockEntity) -> blockEntity.tickServer();
    public static final BlockEntityTicker<SoulFunnelBlockEntity> CLIENT_TICKER = (world1, pos1, state, blockEntity) -> blockEntity.tickClient();

    public static final LinearProcess<SoulFunnelBlockEntity> PROCESS = new LinearProcess<>(80);

    @NotNull
    private ItemStack item = ItemStack.EMPTY;
    private float itemHeight = 0;
    private int slownessCooldown = 0;

    private UUID ritualEntity = null;
    private float particleOffset = 0;
    private float ritualStability = 0.1f;

    private final List<BlockPos> pedestalPositions;

    private final LinearProcessExecutor<SoulFunnelBlockEntity> ritualExecutor;

    public SoulFunnelBlockEntity(BlockPos pos, BlockState state) {
        super(ConjuringBlocks.Entities.SOUL_FUNNEL.get(), pos, state);
        pedestalPositions = new ArrayList<>();
        this.ritualExecutor = PROCESS.createExecutor(this);
    }

    @Override
    public void setLevel(Level world) {
        super.setLevel(world);
        PROCESS.configureExecutor(ritualExecutor, world != null && world.isClientSide());
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null) {
            com.glisco.conjuring.shim.WorldOps.updateIfOnServer(this.level, this.getBlockPos());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.item);
        output.putInt("Cooldown", slownessCooldown);

        if (ritualExecutor.running()) {
            ValueOutput ritual = output.child("Ritual");
            if (ritualEntity != null) ritual.putIntArray("Entity", UUIDUtil.uuidToIntArray(ritualEntity));
            ritual.putFloat("ParticleOffset", particleOffset);
            ritual.putFloat("Stability", ritualStability);
            CompoundTag state = new CompoundTag();
            ritualExecutor.writeState(state);
            ritual.putBoolean("Running", state.getBooleanOr("Running", false));
            ritual.putInt("ProcessTick", state.getIntOr("ProcessTick", 0));
        }

        savePedestals(output, pedestalPositions);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        this.item = input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);

        loadPedestals(input, pedestalPositions);

        slownessCooldown = input.getIntOr("Cooldown", 0);

        var ritual = input.child("Ritual");
        if (ritual.isPresent()) {
            ValueInput r = ritual.get();
            int[] uuidData = r.getIntArray("Entity").orElse(null);
            ritualEntity = uuidData != null && uuidData.length == 4 ? UUIDUtil.uuidFromIntArray(uuidData) : null;
            particleOffset = r.getFloatOr("ParticleOffset", 0);
            ritualStability = r.getFloatOr("Stability", 0.1f);
            CompoundTag state = new CompoundTag();
            state.putBoolean("Running", r.getBooleanOr("Running", false));
            state.putInt("ProcessTick", r.getIntOr("ProcessTick", 0));
            ritualExecutor.readState(state);
        } else {
            ritualEntity = null;
            particleOffset = 0;
            ritualStability = 0.1f;
            ritualExecutor.readState(new CompoundTag());
        }
    }

    public void tickClient() {
        itemHeight = itemHeight >= 100 ? 0 : itemHeight + 1;
        if (slownessCooldown > 0) slownessCooldown--;

        ritualExecutor.tick();
    }

    public void tickServer() {
        ritualExecutor.tick();

        if (slownessCooldown > 0) slownessCooldown--;

        if (slownessCooldown == 0 && this.level != null) {
            var entities = level.getEntities((Entity) null, new AABB(worldPosition), EntitySelector.NO_SPECTATORS);
            if (entities.isEmpty()) return;

            Entity e = entities.get(0);
            if (e instanceof Player || e instanceof EnderDragon || e instanceof WitherBoss || !(e instanceof LivingEntity)
                    || e.entityTags().contains("affected")) {
                return;
            }

            ((LivingEntity) e).addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 15 * 20, 20));
            slownessCooldown = 30 * 20;
            this.setChanged();
        }
    }

    public void setItem(@NotNull ItemStack item) {
        this.item = item.copy();
        this.setChanged();
    }

    @NotNull
    public ItemStack getItem() {
        return item.copy();
    }

    @Override
    public boolean tryStartRitual(Player player) {
        if (level == null || item.isEmpty()) return false;

        AABB box = AABB.encapsulatingFullBlocks(worldPosition, worldPosition.offset(1, 3, 1));
        var nearby = level.getEntities(player, box, EntitySelector.NO_SPECTATORS);
        if (nearby.isEmpty()) return false;
        Entity e = nearby.get(0);

        if (e instanceof ItemEntity itemEntity && itemEntity.getItem().is(ConjuringItems.DISTILLED_SPIRIT.get()) && this.item != null) {
            if (level.isClientSide()) return true;
            if (!(level instanceof ServerLevel serverLevel)) return false;

            Entity loaded = EntityType.loadEntityRecursive(
                    Data.getCompound(this.item, "Entity"), level,
                    new EntitySpawnRequest(EntitySpawnReason.MOB_SUMMONED, false), entity -> entity);
            if (!(loaded instanceof Mob newEntity)) return false;

            final var health = newEntity.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) {
                health.setBaseValue(health.getBaseValue() * 1.5);
            }
            newEntity.setHealth(newEntity.getMaxHealth());

            final var attackDamage = newEntity.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attackDamage != null) attackDamage.setBaseValue(attackDamage.getBaseValue() * 1.5);

            newEntity.snapTo(worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), newEntity.getYRot(), newEntity.getXRot());
            level.addFreshEntity(newEntity);

            ConjuringParticleEvents.EXTRACTION_RITUAL_FINISHED.spawn(level, Vec3.atLowerCornerOf(worldPosition.above()), false);
            level.playSound(null, worldPosition, SoundEvents.WITHER_HURT, SoundSource.BLOCKS, 1, 0);

            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 0.75, worldPosition.getZ(), new ItemStack(this.item.getItem()));
            this.item = ItemStack.EMPTY;

            itemEntity.discard();
            this.setChanged();
            return true;
        }

        if (!(e instanceof Mob) || isBlacklisted(e)) {
            return false;
        }

        if (Data.has(item, "Entity")) return false;

        if (!level.isClientSide()) {
            ritualExecutor.begin();
            this.ritualEntity = e.getUUID();
            this.setChanged();

            if (player instanceof ServerPlayer serverPlayer) {
                Conjuring.EXTRACTION_RITUAL_CRITERION.get().trigger(serverPlayer);
            }
        }

        return true;
    }

    private static boolean isBlacklisted(Entity e) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if (id == null) return false;
        try {
            return Conjuring.CONFIG.conjurer_config.conjurer_blacklist().contains(id.toString());
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isRitualRunning() {
        return ritualExecutor.running();
    }

    public float getItemHeight() {
        return (float) Math.sin(2 * Math.PI * itemHeight / 100) / 25f;
    }

    public boolean onCooldown() {
        return slownessCooldown > 0;
    }

    private void disablePedestals() {
        if (level == null) return;
        for (BlockPos pos : pedestalPositions) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof BlackstonePedestalBlockEntity pedestal)) continue;

            pedestal.setActive(false);
            pedestal.setItem(ItemStack.EMPTY);
        }
    }

    @Override
    public boolean linkPedestal(BlockPos pedestal) {
        if (pedestalPositions.size() >= 4) return false;

        if (!pedestalPositions.contains(pedestal)) pedestalPositions.add(pedestal);
        if (level != null && !level.isClientSide()) {
            ConjuringParticleEvents.LINK_SOUL_FUNNEL.spawn(level, Vec3.atLowerCornerOf(worldPosition), pedestal.subtract(worldPosition));
        }

        this.setChanged();
        return true;
    }

    @Override
    public boolean removePedestal(BlockPos pedestal, boolean pedestalActive) {
        boolean returnValue = pedestalPositions.remove(pedestal);
        this.setChanged();

        if (level != null) {
            BlockPos offset = BlockPos.containing(Vec3.atLowerCornerOf(pedestal.subtract(worldPosition)).normalize());
            Direction direction = Direction.getApproximateNearest(offset.getX(), offset.getY(), offset.getZ());
            ConjuringParticleEvents.PEDESTAL_REMOVED.spawn(level, Vec3.atLowerCornerOf(worldPosition), direction);
        }

        if (pedestalActive) {
            ritualExecutor.cancel();
            this.setChanged();
        }

        return returnValue;
    }

    @Override
    public List<BlockPos> getPedestalPositions() {
        return pedestalPositions;
    }

    public void calculateStability() {
        if (level == null) return;
        if (level.getBiome(worldPosition).is(Biomes.SOUL_SAND_VALLEY)) {
            ritualStability += .1f;
        }

        List<Item> drops = new ArrayList<>();
        if (level instanceof ServerLevel serverLevel) {
            Entity target = serverLevel.getEntity(ritualEntity);
            if (target instanceof Mob mob) {
                var key = mob.getLootTable();
                if (key.isPresent()) {
                    var table = serverLevel.getServer().reloadableRegistries().getLootTable(key.get());
                    drops = extractDrops(table, serverLevel.registryAccess());
                }
            }
        }

        for (var pedestalPos : pedestalPositions) {
            if (!(level.getBlockEntity(pedestalPos) instanceof BlackstonePedestalBlockEntity pedestal)) continue;

            if (pedestal.getItem().isEmpty()) continue;
            if (!drops.contains(pedestal.getItem().getItem())) continue;

            ritualStability += 0.2f;
            pedestal.setActive(true);
        }
        this.setChanged();
    }

    public void onBroken() {
        if (level == null) return;
        if (!item.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1.25, worldPosition.getZ(), item);
        }

        for (BlockPos pos : pedestalPositions) {
            if (level.getBlockEntity(pos) instanceof BlackstonePedestalBlockEntity pedestal) {
                pedestal.setLinkedFunnel(null);
            }
        }

        ritualExecutor.cancel();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        onBroken();
        super.preRemoveSideEffects(pos, state);
    }

    private static List<Item> extractDrops(net.minecraft.world.level.storage.loot.LootTable table, HolderLookup.Provider registries) {
        var ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        var result = net.minecraft.world.level.storage.loot.LootTable.DIRECT_CODEC.encodeStart(ops, table);
        if (result.result().isEmpty()) return new ArrayList<>();
        var tableObject = (JsonObject) result.result().get();
        var extractedDrops = new ArrayList<Item>();

        try {
            JsonArray pools = tableObject.getAsJsonArray("pools");
            if (pools == null) return extractedDrops;
            for (JsonElement poolElement : pools) {
                JsonArray entries = poolElement.getAsJsonObject().getAsJsonArray("entries");
                if (entries == null) continue;

                for (JsonElement entryElement : entries) {
                    JsonObject entryObject = entryElement.getAsJsonObject();
                    if (!"minecraft:item".equals(entryObject.get("type").getAsString())) continue;

                    JsonElement nameElement = entryObject.get("name");
                    if (nameElement == null) continue;
                    String name = nameElement.isJsonPrimitive()
                            ? nameElement.getAsString()
                            : nameElement.getAsJsonObject().get("id").getAsString();
                    Identifier id = Identifier.tryParse(name);
                    if (id == null) continue;
                    Item item = BuiltInRegistries.ITEM.getValue(id);
                    if (item != null) extractedDrops.add(item);
                }
            }

            return extractedDrops;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private boolean verifyTargetedEntity() {
        if (level == null) return false;
        if (level.isClientSide()) return true;
        if (!(level instanceof ServerLevel serverLevel)) return false;
        Entity targetEntity = serverLevel.getEntity(ritualEntity);
        return targetEntity instanceof Mob mob && !mob.isDeadOrDying();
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

    static {
        PROCESS.runConditionally(executor -> executor.getTarget().verifyTargetedEntity());

        PROCESS.addClientEvent(1, (executor, funnel) -> {
            if (funnel.level != null) {
                funnel.level.playLocalSound(funnel.worldPosition.getX(), funnel.worldPosition.getY(), funnel.worldPosition.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 1, false);
            }
        });

        PROCESS.addClientStep(20, 60, (executor, funnel) -> {
            final var world = funnel.level;
            if (world == null) return;

            for (BlockPos pos : funnel.pedestalPositions) {
                if (!(world.getBlockEntity(pos) instanceof BlackstonePedestalBlockEntity pedestal) || !pedestal.isActive()) {
                    continue;
                }

                BlockPos particleOrigin = pos.above();
                BlockPos particleVelocity = pos.subtract(funnel.worldPosition);

                ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK, world.getBlockState(pos));
                ClientParticles.setParticleCount(4);
                ClientParticles.spawnWithOffsetFromBlock(particle, world, particleOrigin, new Vec3(0.5, 0.25, 0.5), 0.1);

                ClientParticles.setVelocity(new Vec3(particleVelocity.getX() * -0.05, funnel.particleOffset * 0.075, particleVelocity.getZ() * -0.05));
                ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL, world, particleOrigin, new Vec3(0.5, 0.3, 0.5), 0.1);
            }

            ClientParticles.setParticleCount(5);
            ClientParticles.setVelocity(new Vec3(0, -0.5, 0));
            ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, funnel.worldPosition, new Vec3(0.5, 1.75 + funnel.particleOffset, 0.5), 0.1);
        });

        PROCESS.addServerEvent(1, (executor, funnel) -> {
            if (!(funnel.level instanceof ServerLevel serverLevel)) return;
            if (!(serverLevel.getEntity(funnel.ritualEntity) instanceof Mob targetEntity)) return;

            funnel.particleOffset = targetEntity.getBbHeight() / 2;
            funnel.setChanged();

            targetEntity.snapTo(funnel.worldPosition.getX() + 0.5f, targetEntity.getY(), funnel.worldPosition.getZ() + 0.5f,
                    targetEntity.getYRot(), targetEntity.getXRot());
            targetEntity.setDeltaMovement(0, 0.075f, 0);
            targetEntity.setNoGravity(true);
            funnel.calculateStability();
        });

        PROCESS.addServerEvent(20, (executor, funnel) -> {
            if (!(funnel.level instanceof ServerLevel serverLevel)) return;
            if (!(serverLevel.getEntity(funnel.ritualEntity) instanceof Mob targetEntity)) return;

            targetEntity.setDeltaMovement(0, 0, 0);
            targetEntity.setNoAi(true);

            final Vec3 entityTargetPos = Vec3.atLowerCornerOf(funnel.worldPosition).add(0.5, 1.85, 0.5);
            targetEntity.snapTo(entityTargetPos.x, entityTargetPos.y, entityTargetPos.z, targetEntity.getYRot(), targetEntity.getXRot());
        });

        PROCESS.addServerStep(20, 60, (executor, funnel) -> {
            if (executor.getProcessTick() % 10 != 0) return;
            if (!(funnel.level instanceof ServerLevel serverLevel)) return;
            Entity entity = serverLevel.getEntity(funnel.ritualEntity);
            if (entity != null) {
                entity.hurtServer(serverLevel, serverLevel.damageSources().fellOutOfWorld(), 0.01f);
            }
        });

        PROCESS.whenFinishedServer((executor, funnel) -> {
            if (!(funnel.level instanceof ServerLevel world)) return;
            final var pos = funnel.worldPosition;

            Entity rawTarget = world.getEntity(funnel.ritualEntity);
            if (!(rawTarget instanceof Mob targetEntity)) return;

            boolean success = world.getRandom().nextDouble() < funnel.ritualStability;

            ConjuringParticleEvents.EXTRACTION_RITUAL_FINISHED.spawn(world, Vec3.atLowerCornerOf(pos.offset(0, 2, 0)), success);
            world.playSound(null, pos, success ? SoundEvents.TOTEM_USE : SoundEvents.WITHER_HURT, SoundSource.BLOCKS, 1, 0);
            world.setBlock(pos, world.getBlockState(pos).setValue(SoulFunnelBlock.FILLED, false), Block.UPDATE_ALL);

            ItemStack drop = success ? ConjuringFocus.writeData(funnel.item, targetEntity.getType()) : funnel.item;
            Containers.dropItemStack(world, pos.getX(), pos.getY() + 1.25, pos.getZ(), drop);

            funnel.disablePedestals();
            targetEntity.kill(world);

            funnel.item = ItemStack.EMPTY;
            funnel.ritualEntity = null;
            funnel.ritualStability = 0.1f;

            funnel.setChanged();
        });

        PROCESS.onCancelledServer((executor, funnel) -> {
            if (!(funnel.level instanceof ServerLevel world)) return;
            final var funnelPos = funnel.worldPosition;

            ConjuringParticleEvents.EXTRACTION_RITUAL_FINISHED.spawn(world, Vec3.atLowerCornerOf(funnelPos.offset(0, 2, 0)), false);
            world.playSound(null, funnelPos, SoundEvents.WITHER_HURT, SoundSource.BLOCKS, 1, 0);

            funnel.disablePedestals();

            Entity targetEntity = world.getEntity(funnel.ritualEntity);
            if (targetEntity instanceof Mob mob) mob.kill(world);

            funnel.ritualEntity = null;
            funnel.setChanged();
        });
    }
}
