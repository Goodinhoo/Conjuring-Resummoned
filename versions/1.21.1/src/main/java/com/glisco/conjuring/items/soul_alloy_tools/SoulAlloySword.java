package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.entities.SoulProjectileEntity;
import com.glisco.conjuring.shim.Interactions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import java.util.List;

public class SoulAlloySword extends SwordItem implements SoulAlloyTool {

    public SoulAlloySword(Item.Properties properties) {
        super(SoulAlloyToolMaterial.INSTANCE,
                properties.attributes(SwordItem.createAttributes(SoulAlloyToolMaterial.INSTANCE, 3, -2.4f)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!SoulAlloyTool.isSecondaryEnabled(stack)) return InteractionResultHolder.pass(stack);

        if (!world.isClientSide() && world instanceof ServerLevel server) {
            ItemStack mainHand = user.getMainHandItem();
            float attackDamage = (float) user.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float enchantBonus = EnchantmentHelper.modifyDamage(server, mainHand, user, server.damageSources().playerAttack(user), 0.0F);
            float damage = (attackDamage + enchantBonus) * 1.5f * Conjuring.CONFIG.tools_config.sword_projectile_damage_multiplier();

            for (int i = 0; i < 5; i++) {
                SoulProjectileEntity projectile = new SoulProjectileEntity(world, user);
                projectile.moveTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
                projectile.shootFromRotation(user, user.getXRot(), user.getYRot() - 10 + 5 * i, 0f, 1.5f, 1);
                projectile.setDamage(damage);

                world.addFreshEntity(projectile);
            }

            user.getCooldowns().addCooldown(stack.getItem(), Conjuring.CONFIG.tools_config.sword_secondary_cooldown());
            stack.hurtAndBreak(Conjuring.CONFIG.tools_config.sword_secondary_durability_cost(), user, EquipmentSlot.MAINHAND);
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
