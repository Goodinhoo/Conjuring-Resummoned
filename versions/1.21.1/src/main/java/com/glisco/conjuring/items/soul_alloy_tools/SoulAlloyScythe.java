package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.entities.SoulHarvesterEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public class SoulAlloyScythe extends HoeItem implements SoulAlloyTool {

    private static final BiPredicate<Block, BlockState> MATURE_PREDICATE = (block, blockState) ->
            block == blockState.getBlock() && blockState.getBlock() instanceof CropBlock crop && crop.isMaxAge(blockState);

    public SoulAlloyScythe(Item.Properties properties) {
        super(SoulAlloyToolMaterial.INSTANCE,
                properties.attributes(HoeItem.createAttributes(SoulAlloyToolMaterial.INSTANCE, 2, -3.0f)));
    }

    @Override
    public boolean canAoeDig() {
        return true;
    }

    @Override
    public Predicate<BlockState> getAoeToolOverridePredicate() {
        return blockState -> blockState.getBlock() instanceof net.minecraft.world.level.block.BushBlock
                || blockState.getBlock() instanceof net.minecraft.world.level.block.CactusBlock
                || blockState.getBlock() instanceof net.minecraft.world.level.block.SugarCaneBlock
                || blockState.getBlock() instanceof net.minecraft.world.level.block.BambooStalkBlock;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (SoulAlloyTool.isSecondaryEnabled(context.getItemInHand())) {
            return InteractionResult.PASS;
        } else {
            return super.useOn(context);
        }
    }

    public static BiPredicate<Block, BlockState> getCrawlPredicate(ItemStack stack) {
        return SoulAlloyTool.getModifierLevel(stack, SoulAlloyModifier.IGNORANCE) < 1 ?
                BlockCrawler.IDENTITY_PREDICATE : MATURE_PREDICATE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (!SoulAlloyTool.isSecondaryEnabled(stack)) return InteractionResultHolder.pass(stack);

        if (!world.isClientSide()) {
            SoulHarvesterEntity harvester = new SoulHarvesterEntity(world, user);
            harvester.moveTo(user.getX(), user.getEyeY(), user.getZ(), 0, 0);
            harvester.shootFromRotation(user, user.getXRot(), user.getYRot(), 0f, 1.5f, 1);

            harvester.setItem(stack);

            int scopeGems = SoulAlloyTool.getModifierLevel(stack, SoulAlloyModifier.SCOPE);
            if (scopeGems > 0) {
                harvester.setMaxBlocks((int) (8 + Math.pow(scopeGems, Conjuring.CONFIG.tools_config.scythe_scope_exponent()) * 8));
            }

            world.addFreshEntity(harvester);

            user.getCooldowns().addCooldown(stack.getItem(), Conjuring.CONFIG.tools_config.scythe_secondary_cooldown());
            stack.hurtAndBreak(Conjuring.CONFIG.tools_config.scythe_secondary_base_durability_cost() + Conjuring.CONFIG.tools_config.scythe_secondary_per_scope_durability_cost(),
                    user, EquipmentSlot.MAINHAND);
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
