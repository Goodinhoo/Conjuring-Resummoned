package com.glisco.conjuring.entities;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class SoulEntity extends Projectile {

    protected int maxAge = 60;

    protected SoulEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }

    @Override
    public void shootFromRotation(Entity user, float pitch, float yaw, float roll, float modifierZ, float modifierXYZ) {
        float f = -Mth.sin(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
        float g = -Mth.sin((pitch + roll) * (float) (Math.PI / 180.0));
        float h = Mth.cos(yaw * (float) (Math.PI / 180.0)) * Mth.cos(pitch * (float) (Math.PI / 180.0));
        this.shoot(f, g, h, modifierZ, modifierXYZ);
        Vec3 delta = this.getDeltaMovement();
        double subtractY = user.onGround() ? 0.0D : user.getDeltaMovement().y;
        this.setDeltaMovement(delta.x, delta.y - subtractY, delta.z);

        // Offset so it's not in your face
        Vec3 newPos = this.position().add(this.getDeltaMovement().scale(0.5));
        this.setPos(newPos.x, newPos.y, newPos.z);
    }

    @Override
    public void tick() {
        super.tick();

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult.getType() != HitResult.Type.MISS) {
            this.onHit(hitResult);
        }

        if (this.tickCount > maxAge) this.remove(RemovalReason.KILLED);

        Vec3 newPos = this.position().add(this.getDeltaMovement());
        this.setPos(newPos.x, newPos.y, newPos.z);
    }
}
