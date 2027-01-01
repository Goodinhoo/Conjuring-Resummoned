package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.entities.SoulDiggerEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SoulAlloyPickaxe extends Item implements SoulAlloyTool {

    public SoulAlloyPickaxe(Item.Properties properties) {
        super(properties.pickaxe(SoulAlloyToolMaterial.INSTANCE, 1, -2.8f));
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!SoulAlloyTool.isSecondaryEnabled(stack)) return InteractionResult.PASS;

        if (!world.isClientSide()) {
            SoulDiggerEntity digger = new SoulDiggerEntity(world, user);
            digger.snapTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
            digger.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);

            digger.setItem(stack);

            world.addFreshEntity(digger);

            user.getCooldowns().addCooldown(stack, Conjuring.CONFIG.tools_config.pickaxe_secondary_cooldown());
            stack.hurtAndBreak(Conjuring.CONFIG.tools_config.pickaxe_secondary_durability_cost(), user, EquipmentSlot.MAINHAND);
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
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (Component component : SoulAlloyTool.getTooltip(stack)) {
            tooltip.accept(component);
        }
    }

    @Override
    public boolean canAoeDig() {
        return true;
    }

}
