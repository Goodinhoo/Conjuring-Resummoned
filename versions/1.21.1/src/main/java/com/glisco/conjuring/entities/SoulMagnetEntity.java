package com.glisco.conjuring.entities;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.shim.ClientParticles;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SoulMagnetEntity extends SoulEntity {

    int ticksInBlock = 0;
    boolean recalled = false;

    public SoulMagnetEntity(Level world, LivingEntity owner) {
        this(Conjuring.SOUL_MAGNET.get(), world);
        setOwner(owner);
    }

    public SoulMagnetEntity(EntityType<SoulMagnetEntity> entityType, Level world) {
        super(entityType, world);
        maxAge = 100;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void tick() {
        if ((recalled || this.tickCount > 40) && getOwner() != null) {
            Vec3 ownerVector = getOwner().position().add(0, 0.75, 0).subtract(this.position());
            if (ownerVector.length() < 1) this.remove(RemovalReason.KILLED);

            double scalar = ownerVector.length() > 3 ? 0.075 : 0.15d;
            setDeltaMovement(ownerVector.scale(scalar));
        }

        super.tick();

        if (this.level().getBlockState(this.blockPosition()).isSolidRender(this.level(), this.blockPosition())) {
            ticksInBlock++;
        } else {
            ticksInBlock = 0;
        }

        int range = Conjuring.CONFIG.tools_config.shovel_magnet_range();
        AABB box = new AABB(this.position().subtract(range, range, range), this.position().add(range, range, range));

        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, box, ItemEntity::isAlive)) {
            Vec3 difference = this.position().subtract(item.position()).scale(0.25d);
            item.setDeltaMovement(difference);

            if (this.level().isClientSide() && difference.length() > 0.5) {
                ParticleOptions dust = new DustParticleOptions(net.minecraft.world.phys.Vec3.fromRGB24(0x80FFFF).toVector3f(), 0.5f);
                ClientParticles.setParticleCount(45);
                ClientParticles.spawnLine(dust, this.level(), this.position(), item.position(), 0);
            }
        }

        for (ExperienceOrb orb : this.level().getEntitiesOfClass(ExperienceOrb.class, box, ExperienceOrb::isAlive)) {
            Vec3 difference = this.position().subtract(orb.position()).scale(0.25d);
            orb.setDeltaMovement(difference);
        }

        if (ticksInBlock > (recalled ? 30 : 8)) {
            if (recalled || this.tickCount > 40) {
                this.remove(RemovalReason.KILLED);
            } else {
                recall();
                ticksInBlock = 0;
            }
        }
    }

    @Override
    public void shootFromRotation(Entity user, float pitch, float yaw, float roll, float modifierZ, float modifierXYZ) {
        super.shootFromRotation(user, pitch, yaw, roll, modifierZ, modifierXYZ);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.35));
    }

    public void recall() {
        this.recalled = true;
    }
}
