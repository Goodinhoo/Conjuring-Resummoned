package com.glisco.conjuring.shim;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class WorldOps {
    private WorldOps() {}

    public static void updateIfOnServer(Level world, BlockPos pos) {
        if (world instanceof ServerLevel server && !server.isClientSide()) {
            BlockState state = server.getBlockState(pos);
            server.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
    }

    public static boolean breakBlockWithItem(Level world, BlockPos pos, ItemStack stack, Entity miner) {
        if (world.isClientSide()) return false;
        BlockState state = world.getBlockState(pos);
        if (state.isAir()) return false;
        if (miner instanceof Player player) {
            boolean destroyed = world.destroyBlock(pos, true, player);
            if (destroyed && !player.isCreative() && stack != null && !stack.isEmpty()) {
                stack.mineBlock(world, state, pos, player);
            }
            return destroyed;
        }
        return world.destroyBlock(pos, true, miner);
    }
}
