package com.glisco.conjuring.items;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ConjurationEssence extends Item {

    public ConjurationEssence(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) return InteractionResult.PASS;

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!world.getBlockState(pos).is(BlockTags.BASE_STONE_OVERWORLD)) return InteractionResult.PASS;

        ItemStack stack = context.getItemInHand();
        stack.shrink(1);
        if (stack.getCount() == 0) {
            player.setItemInHand(context.getHand(), ItemStack.EMPTY);
        }

        Vec3 hit = context.getClickLocation();
        if (world instanceof ServerLevel) {
            Containers.dropItemStack(world, hit.x, hit.y, hit.z, new ItemStack(ConjuringItems.LESSER_CONJURATION_ESSENCE.get(), 4));
        }

        return InteractionResult.SUCCESS;
    }
}
