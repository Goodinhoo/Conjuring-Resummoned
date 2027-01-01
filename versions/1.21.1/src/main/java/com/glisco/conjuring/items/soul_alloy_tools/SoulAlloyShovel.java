package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.entities.SoulMagnetEntity;
import com.glisco.conjuring.shim.Data;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

public class SoulAlloyShovel extends ShovelItem implements SoulAlloyTool {

    public SoulAlloyShovel(Item.Properties properties) {
        super(SoulAlloyToolMaterial.INSTANCE,
                properties.attributes(ShovelItem.createAttributes(SoulAlloyToolMaterial.INSTANCE, 1.5f, -3.0f)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return super.useOn(context);
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack shovel = user.getItemInHand(hand);

        if (!world.isClientSide() && world instanceof ServerLevel server) {
            UUID uuid = Data.getUuid(shovel, "CurrentProjectile");
            Entity entity = uuid == null ? null : server.getEntity(uuid);

            if (entity instanceof SoulMagnetEntity magnet) {
                magnet.recall();
            } else {
                SoulMagnetEntity magnet = new SoulMagnetEntity(world, user);
                magnet.moveTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
                magnet.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);
                world.addFreshEntity(magnet);

                Data.setUuid(shovel, "CurrentProjectile", magnet.getUUID());
            }
        }

        return InteractionResultHolder.success(shovel);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return SoulAlloyTool.isSecondaryEnabled(stack) || super.isBarVisible(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return SoulAlloyTool.isSecondaryEnabled(stack)
                ? 0x00FFFFF
                : super.getBarColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.addAll(SoulAlloyTool.getTooltip(stack));
    }

    @Override
    public boolean canAoeDig() {
        return true;
    }

}
