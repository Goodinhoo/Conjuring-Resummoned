package com.glisco.conjuring.blocks.conjurer;

import com.glisco.conjuring.util.ConjuringParticleEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Modified version of Minecraft's MobSpawnerLogic
 * <p>
 * Used to provide control over the logics properties,
 * to make it usable for a player-modifiable spawner
 */
public abstract class ConjurerLogic {
    private static final Logger LOGGER = LogUtils.getLogger();
    private int spawnDelay = 20;
    private SimpleWeightedRandomList<SpawnData> spawnPotentials = SimpleWeightedRandomList.empty();
    private SpawnData spawnEntry = new SpawnData();
    private double field_9161;
    private double field_9159;
    private int minSpawnDelay = 200;
    private int maxSpawnDelay = 800;
    private int spawnCount = 4;
    @Nullable
    private Entity renderedEntity;
    private int maxNearbyEntities = 6;
    private int requiredPlayerRange = 16;
    private int spawnRange = 4;

    // These fields are appended
    private boolean requiresPlayer = true;
    private boolean active = false;

    public boolean isPlayerInRange(Level world, BlockPos pos) {
        return world.getBestNeighborSignal(pos) == 0 && (!requiresPlayer || world.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, requiredPlayerRange));
    }

    public void clientTick(Level world, BlockPos pos) {
        if (!this.isPlayerInRange(world, pos) || !active) {
            this.field_9159 = this.field_9161;
        } else {
            var random = world.getRandom();
            double d = (double) pos.getX() + random.nextDouble();
            double e = (double) pos.getY() + random.nextDouble();
            double f = (double) pos.getZ() + random.nextDouble();

            world.addParticle(ParticleTypes.ENCHANTED_HIT, d, e, f, 0.0, 0.0, 0.0);
            world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, d, e, f, 0.0, 0.0, 0.0);

            if (this.spawnDelay > 0) {
                --this.spawnDelay;
            }

            this.field_9159 = this.field_9161;
            this.field_9161 = (this.field_9161 + (double) (1000.0F / ((float) this.spawnDelay + 200.0F))) % 360.0;
        }
    }

    public void serverTick(ServerLevel world, BlockPos pos) {
        if (this.isPlayerInRange(world, pos) && active) {
            if (this.spawnDelay == -1) {
                this.updateSpawns(world, pos);
            }

            if (this.spawnDelay > 0) {
                --this.spawnDelay;
            } else {
                boolean bl = false;

                for (int i = 0; i < this.spawnCount; ++i) {
                    CompoundTag nbtCompound = this.spawnEntry.getEntityToSpawn();

                    Optional<EntityType<?>> optional = EntityType.by(nbtCompound);
                    if (optional.isEmpty()) {
                        this.updateSpawns(world, pos);
                        return;
                    }

                    var random = world.getRandom();
                    ListTag posList = nbtCompound.getList("Pos", 6);
                    int posSize = posList.size();
                    double d = posSize >= 1
                            ? posList.getDouble(0)
                            : (double) pos.getX() + (random.nextDouble() - random.nextDouble()) * (double) this.spawnRange + 0.5;
                    double e = posSize >= 2
                            ? posList.getDouble(1)
                            : (double) (pos.getY() + random.nextInt(3) - 1);
                    double f = posSize >= 3
                            ? posList.getDouble(2)
                            : (double) pos.getZ() + (random.nextDouble() - random.nextDouble()) * (double) this.spawnRange + 0.5;

                    if (world.noCollision(optional.get().getSpawnAABB(d, e, f))) {
                        BlockPos blockPos = BlockPos.containing(d, e, f);
                        if (this.spawnEntry.getCustomSpawnRules().isPresent()) {
                            if (!optional.get().getCategory().isFriendly() && world.getDifficulty() == Difficulty.PEACEFUL) {
                                continue;
                            }

                            SpawnData.CustomSpawnRules customSpawnRules = this.spawnEntry.getCustomSpawnRules().get();
                            if (!customSpawnRules.isValidPosition(blockPos, world)) {
                                continue;
                            }
                        } else if (!SpawnPlacements.checkSpawnRules(optional.get(), world, MobSpawnType.SPAWNER, blockPos, world.getRandom())) {
                            continue;
                        }

                        final double spawnX = d;
                        final double spawnY = e;
                        final double spawnZ = f;
                        Entity entity = EntityType.loadEntityRecursive(nbtCompound, world, entityx -> {
                            entityx.moveTo(spawnX, spawnY, spawnZ, entityx.getYRot(), entityx.getXRot());
                            return entityx;
                        });
                        if (entity == null) {
                            this.updateSpawns(world, pos);
                            return;
                        }

                        int k = world.getEntities(
                                EntityTypeTest.forClass(entity.getClass()),
                                new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(this.spawnRange),
                                EntitySelector.NO_SPECTATORS
                        ).size();
                        if (k >= this.maxNearbyEntities) {
                            this.updateSpawns(world, pos);
                            return;
                        }

                        entity.moveTo(entity.getX(), entity.getY(), entity.getZ(), random.nextFloat() * 360.0F, 0.0F);
                        if (entity instanceof Mob mobEntity) {
                            if (this.spawnEntry.getCustomSpawnRules().isEmpty() && !mobEntity.checkSpawnRules(world, MobSpawnType.SPAWNER)
                                    || !mobEntity.checkSpawnObstruction(world)) {
                                continue;
                            }

                            if (this.spawnEntry.getEntityToSpawn().size() == 1 && this.spawnEntry.getEntityToSpawn().contains("id", 8)) {
                                mobEntity.finalizeSpawn(world, world.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWNER, null);
                            }
                        }

                        if (!world.tryAddFreshEntityWithPassengers(entity)) {
                            this.updateSpawns(world, pos);
                            return;
                        }

                        world.levelEvent(2004, pos, 0);
                        ConjuringParticleEvents.CONJURER_SUMMON.spawn(world, Vec3.atLowerCornerOf(pos), null);
                        if (entity instanceof Mob mob) {
                            mob.spawnAnim();
                        }

                        bl = true;
                    }
                }

                if (bl) {
                    this.updateSpawns(world, pos);
                }
            }
        }
    }

    public void updateSpawns(Level world, BlockPos pos) {
        var random = world.getRandom();
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        } else {
            this.spawnDelay = this.minSpawnDelay + random.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }

        this.spawnPotentials.getRandomValue(random).ifPresent(entry -> this.setSpawnData(world, pos, entry));
        this.sendStatus(world, pos, 1);
    }

    public void loadAdditional(CompoundTag tag, @Nullable Level world, BlockPos pos) {
        this.spawnDelay = tag.contains("Delay", 99) ? tag.getShort("Delay") : 20;

        Optional<SimpleWeightedRandomList<SpawnData>> potentials = tag.contains("SpawnPotentials", 9)
                ? SpawnData.LIST_CODEC.parse(NbtOps.INSTANCE, tag.getList("SpawnPotentials", 10)).result()
                : Optional.empty();
        Optional<SpawnData> spawnData = tag.contains("SpawnData", 10)
                ? SpawnData.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("SpawnData")).result()
                : Optional.empty();

        if (potentials.isEmpty() || potentials.get().isEmpty()) {
            SpawnData entry = spawnData.orElseGet(SpawnData::new);
            this.spawnPotentials = SimpleWeightedRandomList.single(entry);
            this.setSpawnData(world, pos, entry);
        } else {
            this.spawnPotentials = potentials.get();
            if (spawnData.isPresent()) {
                this.setSpawnData(world, pos, spawnData.get());
            } else if (world != null) {
                this.spawnPotentials.getRandomValue(world.getRandom()).ifPresent(entry -> this.setSpawnData(world, pos, entry));
            }
        }

        if (tag.contains("MinSpawnDelay", 99)) {
            this.minSpawnDelay = tag.getShort("MinSpawnDelay");
            this.maxSpawnDelay = tag.getShort("MaxSpawnDelay");
            this.spawnCount = tag.getShort("SpawnCount");
        }

        if (tag.contains("MaxNearbyEntities", 99)) {
            this.maxNearbyEntities = tag.getShort("MaxNearbyEntities");
            this.requiredPlayerRange = tag.getShort("RequiredPlayerRange");
        }

        if (tag.contains("SpawnRange", 99)) {
            this.spawnRange = tag.getShort("SpawnRange");
        }

        if (tag.contains("RequiresPlayer")) {
            this.requiresPlayer = tag.getBoolean("RequiresPlayer");
        }
        if (tag.contains("Active")) {
            this.active = tag.getBoolean("Active");
        }

        this.renderedEntity = null;
    }

    public void saveAdditional(CompoundTag tag) {
        tag.putShort("Delay", (short) this.spawnDelay);
        tag.putShort("MinSpawnDelay", (short) this.minSpawnDelay);
        tag.putShort("MaxSpawnDelay", (short) this.maxSpawnDelay);
        tag.putShort("SpawnCount", (short) this.spawnCount);
        tag.putShort("MaxNearbyEntities", (short) this.maxNearbyEntities);
        tag.putShort("RequiredPlayerRange", (short) this.requiredPlayerRange);
        tag.putShort("SpawnRange", (short) this.spawnRange);
        tag.put("SpawnData", SpawnData.CODEC.encodeStart(NbtOps.INSTANCE, this.spawnEntry)
                .getOrThrow(message -> new IllegalStateException("Invalid SpawnData: " + message)));
        tag.put("SpawnPotentials", SpawnData.LIST_CODEC.encodeStart(NbtOps.INSTANCE, this.spawnPotentials)
                .getOrThrow(message -> new IllegalStateException("Invalid SpawnPotentials: " + message)));

        tag.putBoolean("RequiresPlayer", requiresPlayer);
        tag.putBoolean("Active", active);
    }

    @Nullable
    public Entity getRenderedEntity(Level world) {
        if (this.renderedEntity == null) {
            this.renderedEntity = EntityType.loadEntityRecursive(this.spawnEntry.getEntityToSpawn(), world, entity -> entity);
            if (this.spawnEntry.getEntityToSpawn().size() == 1 && this.spawnEntry.getEntityToSpawn().contains("id", 8) && this.renderedEntity instanceof Mob) {
            }
        }

        return this.renderedEntity;
    }

    public void setSpawnData(@Nullable Level world, BlockPos pos, SpawnData spawnData) {
        this.spawnEntry = spawnData;
    }

    public abstract void sendStatus(Level world, BlockPos pos, int status);

    public abstract @Nullable Level getWorld();

    public abstract BlockPos getPos();

    public double method_8278() {
        return this.field_9161;
    }

    public double method_8279() {
        return this.field_9159;
    }

    public void setRequiredPlayerRange(int requiredPlayerRange) {
        this.requiredPlayerRange = requiredPlayerRange;
    }

    public void setMinSpawnDelay(int minSpawnDelay) {
        this.minSpawnDelay = minSpawnDelay;
    }

    public void setMaxSpawnDelay(int maxSpawnDelay) {
        this.maxSpawnDelay = maxSpawnDelay;
    }

    public void setSpawnCount(int spawnCount) {
        this.spawnCount = spawnCount;
    }

    public void setMaxNearbyEntities(int maxNearbyEntities) {
        this.maxNearbyEntities = maxNearbyEntities;
    }

    public void setEntry(SpawnData entry) {
        this.spawnPotentials = SimpleWeightedRandomList.single(entry);
        this.spawnEntry = entry;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setRequiresPlayer(boolean requiresPlayer) {
        this.requiresPlayer = requiresPlayer;
    }

    public boolean isActive() {
        return active;
    }
}
