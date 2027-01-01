package com.glisco.conjuring.items;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.compat.guideme.ConjuringGuides;
import com.glisco.conjuring.shim.Data;
import guideme.GuidesCommon;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class EnchiridionItem extends Item {

    public EnchiridionItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            GuidesCommon.openGuide(player, Conjuring.id(ConjuringGuides.ENCHIRIDION_PATH));
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.SNOW_BLOCK)) return InteractionResult.PASS;

        ItemStack stack = context.getItemInHand();
        boolean sandwich = !Data.getBoolean(stack, "Sandwich");
        Data.update(stack, tag -> tag.putBoolean("Sandwich", sandwich));
        return InteractionResult.SUCCESS;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Data.getBoolean(stack, "Sandwich") ? Component.literal("Ice Cream Sandwich") : super.getName(stack);
    }
}
