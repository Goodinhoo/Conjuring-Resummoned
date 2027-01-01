package com.glisco.conjuring.items;

import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlockEntity;
import com.glisco.conjuring.entities.SoulProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SuperiorConjuringScepter extends ConjuringScepter {

    public SuperiorConjuringScepter(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockEntity blockEntity = context.getLevel().getBlockEntity(context.getClickedPos());
        if (!(blockEntity instanceof SoulfireForgeBlockEntity forge)) {
            return ConjuringScepter.onBlockUse(context);
        }

        if (!forge.isRunning()) return InteractionResult.PASS;

        forge.finishInstantly();
        Player player = context.getPlayer();
        if (player != null) {
            player.getCooldowns().addCooldown(context.getItemInHand(), 30);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (user.isShiftKeyDown()) {
            return ConjuringScepter.onUse(user, hand);
        }

        user.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)) return false;
        if (72000 - remainingUseTicks < 20) return false;

        if (world instanceof ServerLevel server) {
            SoulProjectileEntity projectile = new SoulProjectileEntity(world, user);
            projectile.snapTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
            projectile.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);
            server.addFreshEntity(projectile);

            world.playSound(null, user.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 2, 1);
        }

        if (!player.hasInfiniteMaterials()) {
            player.getCooldowns().addCooldown(stack, 100);
        }
        return true;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }
}
