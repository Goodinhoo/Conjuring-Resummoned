package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.entities.SoulMagnetEntity;
import com.glisco.conjuring.shim.Data;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.UUID;
import java.util.function.Consumer;

public class SoulAlloyShovel extends ShovelItem implements SoulAlloyTool {

    public SoulAlloyShovel(Item.Properties properties) {
        super(SoulAlloyToolMaterial.INSTANCE, 1.5f, -3.0f, properties);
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
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack shovel = user.getItemInHand(hand);

        if (!world.isClientSide() && world instanceof ServerLevel server) {
            UUID uuid = Data.getUuid(shovel, "CurrentProjectile");
            Entity entity = uuid == null ? null : server.getEntity(uuid);

            if (entity instanceof SoulMagnetEntity magnet) {
                magnet.recall();
            } else {
                SoulMagnetEntity magnet = new SoulMagnetEntity(world, user);
                magnet.snapTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
                magnet.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);
                world.addFreshEntity(magnet);

                Data.setUuid(shovel, "CurrentProjectile", magnet.getUUID());
            }
        }

        return InteractionResult.SUCCESS;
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
    public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (Component component : SoulAlloyTool.getTooltip(stack)) {
            tooltip.accept(component);
        }
    }

    @Override
    public boolean canAoeDig() {
        return true;
    }

}
