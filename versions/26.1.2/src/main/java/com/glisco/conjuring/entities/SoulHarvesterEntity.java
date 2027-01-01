package com.glisco.conjuring.entities;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.soul_alloy_tools.BlockCrawler;
import com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyScythe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.BiPredicate;

public class SoulHarvesterEntity extends SoulEntity {

    private int maxBlocks = 8;
    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(SoulHarvesterEntity.class, EntityDataSerializers.ITEM_STACK);

    public SoulHarvesterEntity(Level world, LivingEntity owner) {
        this(Conjuring.SOUL_HARVESTER.get(), world);
        setOwner(owner);
    }

    public SoulHarvesterEntity(EntityType<SoulHarvesterEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STACK, ItemStack.EMPTY);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Item", ItemStack.CODEC, this.getEntityData().get(STACK));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        ItemStack stack = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.setItem(stack.copy());
    }

    public void setItem(ItemStack stack) {
        this.getEntityData().set(STACK, stack);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().getBlockState(this.blockPosition()).getBlock() instanceof CropBlock) {
            this.onHitBlock(new BlockHitResult(this.position(), Direction.UP, this.blockPosition(), true));
        }
    }

    @Override
    public void shootFromRotation(Entity user, float pitch, float yaw, float roll, float modifierZ, float modifierXYZ) {
        super.shootFromRotation(user, pitch, yaw, roll, modifierZ, modifierXYZ);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.65f));
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.getOwner() == null) return;

        BlockPos pos = blockHitResult.getBlockPos();
        if (!(this.level() instanceof ServerLevel server)) {
            this.remove(RemovalReason.KILLED);
            return;
        }

        BlockState state = server.getBlockState(pos);
        BiPredicate<net.minecraft.world.level.block.Block, BlockState> predicate = SoulAlloyScythe.getCrawlPredicate(this.getEntityData().get(STACK));

        if (state.getBlock() instanceof CropBlock && predicate.test(state.getBlock(), state)) {
            BlockCrawler.crawl(server, pos, this.getEntityData().get(STACK), this.getOwner().getUUID(), maxBlocks, predicate);
        } else {
            state = server.getBlockState(pos.above());
            if (state.getBlock() instanceof CropBlock && predicate.test(state.getBlock(), state)) {
                BlockCrawler.crawl(server, pos.above(), this.getEntityData().get(STACK), this.getOwner().getUUID(), maxBlocks, predicate);
            }
        }

        this.remove(RemovalReason.KILLED);
    }

    public void setMaxBlocks(int maxBlocks) {
        this.maxBlocks = maxBlocks;
    }
}
