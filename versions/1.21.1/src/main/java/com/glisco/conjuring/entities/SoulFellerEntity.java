package com.glisco.conjuring.entities;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.soul_alloy_tools.BlockCrawler;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class SoulFellerEntity extends SoulEntity {

    private int maxBlocks = 8;
    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(SoulFellerEntity.class, EntityDataSerializers.ITEM_STACK);

    public SoulFellerEntity(Level world, LivingEntity owner) {
        this(Conjuring.SOUL_FELLER.get(), world);
        setOwner(owner);
    }

    public SoulFellerEntity(EntityType<SoulFellerEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STACK, ItemStack.EMPTY);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Item", this.getEntityData().get(STACK).saveOptional(this.registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ItemStack stack = tag.contains("Item") ? ItemStack.parse(this.registryAccess(), tag.get("Item")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        this.setItem(stack.copy());
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(STACK, stack);
    }

    @Override
    public void shootFromRotation(Entity user, float pitch, float yaw, float roll, float modifierZ, float modifierXYZ) {
        super.shootFromRotation(user, pitch, yaw, roll, modifierZ, modifierXYZ);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.65f));
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.getOwner() == null) return;

        if (this.level() instanceof ServerLevel server && server.getBlockState(blockHitResult.getBlockPos()).is(BlockTags.LOGS)) {
            BlockCrawler.crawl(server, blockHitResult.getBlockPos(), this.getEntityData().get(STACK), this.getOwner().getUUID(), maxBlocks);
        }
        this.remove(RemovalReason.KILLED);
    }

    public void setMaxBlocks(int maxBlocks) {
        this.maxBlocks = maxBlocks;
    }
}
