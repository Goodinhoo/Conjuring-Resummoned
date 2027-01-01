package com.glisco.conjuring.entities;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;

public class SoulProjectileEntity extends SoulEntity {

    public static final ResourceKey<DamageType> DAMAGE_TYPE = Conjuring.damageTypeKey("soul_projectile");

    private float damage = 1.5f;
    private static final HashMap<SoulProjectileEntity, Entity> TARGET_ENTITIES = new HashMap<>();

    public SoulProjectileEntity(Level world, LivingEntity owner) {
        this(Conjuring.SOUL_PROJECTILE.get(), world);
        setOwner(owner);
    }

    public SoulProjectileEntity(EntityType<SoulProjectileEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("Damage", damage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        damage = input.getFloatOr("Damage", 0.0f);
    }

    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);

        if (!(entityHitResult.getEntity() instanceof LivingEntity e) || entityHitResult.getEntity() instanceof EnderDragon || entityHitResult.getEntity() instanceof WitherBoss || entityHitResult.getEntity() instanceof Player)
            return;
        this.remove(RemovalReason.KILLED);

        if (this.level() instanceof ServerLevel server) {
            e.hurtServer(server, createDamageSource(), damage);

            if (!e.isAlive() && damage == 1.5f) {
                e.spawnAtLocation(server, ConjuringItems.CONJURATION_ESSENCE.get());
                ConjuringParticleEvents.EXTRACTION_RITUAL_FINISHED.spawn(server, Vec3.atLowerCornerOf(e.blockPosition()), true);
                BlockPos pos = e.blockPosition();
                server.playSound(null, pos, SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 0.5f, 0);
            }
        } else if (!e.isAlive() && damage == 1.5f) {
            ConjuringParticleEvents.EXTRACTION_RITUAL_FINISHED.spawn(this.level(), Vec3.atLowerCornerOf(e.blockPosition()), true);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        TARGET_ENTITIES.remove(this);
    }

    @Override
    public void tick() {
        Entity closest = findClosestTarget();
        if (closest == null && TARGET_ENTITIES.containsKey(this)) closest = TARGET_ENTITIES.get(this);
        if (closest != null) {
            Vec3 targetVector = closest.position().add(0, closest.getBbHeight() * 0.5, 0).subtract(this.position());
            setDeltaMovement(targetVector.scale(0.25f));
            TARGET_ENTITIES.put(this, closest);
        }

        super.tick();
    }

    private Entity findClosestTarget() {
        List<Mob> candidates = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(3, 2, 3),
                living -> living.isAlive() && (!TARGET_ENTITIES.containsValue(living) || TARGET_ENTITIES.get(this) == living));
        Entity closest = null;
        double best = 8.0 * 8.0;
        for (Mob mob : candidates) {
            double dist = mob.distanceToSqr(this.position());
            if (dist <= best) {
                best = dist;
                closest = mob;
            }
        }
        return closest;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        this.remove(RemovalReason.KILLED);
    }

    public DamageSource createDamageSource() {
        return this.level().damageSources().source(DAMAGE_TYPE, this.getOwner());
    }
}
