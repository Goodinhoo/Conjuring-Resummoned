package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.entities.SoulFellerEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

public class SoulAlloyHatchet extends AxeItem implements SoulAlloyTool {

    public SoulAlloyHatchet(Item.Properties properties) {
        super(SoulAlloyToolMaterial.INSTANCE,
                properties.attributes(AxeItem.createAttributes(SoulAlloyToolMaterial.INSTANCE, 5.0f, -3.0f)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (SoulAlloyTool.isSecondaryEnabled(context.getItemInHand())) {
            return InteractionResult.PASS;
        } else {
            return super.useOn(context);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!SoulAlloyTool.isSecondaryEnabled(stack)) return InteractionResultHolder.pass(stack);

        if (!world.isClientSide()) {
            SoulFellerEntity feller = new SoulFellerEntity(world, user);
            feller.moveTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
            feller.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);

            feller.setItem(stack);

            int scopeGems = SoulAlloyTool.getModifierLevel(stack, SoulAlloyModifier.SCOPE);
            if (scopeGems > 0) {
                feller.setMaxBlocks((int) (8 + Math.pow(scopeGems, Conjuring.CONFIG.tools_config.axe_scope_exponent()) * 8));
            }

            world.addFreshEntity(feller);

            user.getCooldowns().addCooldown(stack.getItem(), Conjuring.CONFIG.tools_config.axe_secondary_cooldown());
            stack.hurtAndBreak(Conjuring.CONFIG.tools_config.axe_secondary_base_durability_cost() + Conjuring.CONFIG.tools_config.axe_secondary_per_scope_durability_cost() * scopeGems, user, EquipmentSlot.MAINHAND);
        }

        return InteractionResultHolder.success(stack);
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

}
