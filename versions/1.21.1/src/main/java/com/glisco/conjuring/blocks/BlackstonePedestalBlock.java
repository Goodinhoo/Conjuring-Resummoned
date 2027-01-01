package com.glisco.conjuring.blocks;

import com.glisco.conjuring.shim.Interactions;
import com.glisco.conjuring.shim.ItemOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlackstonePedestalBlock extends BaseEntityBlock {

    private static final VoxelShape BASE1 = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape BASE2 = Block.box(2, 2, 2, 14, 4, 14);
    private static final VoxelShape PILLAR = Block.box(4, 4, 4, 12, 17, 12);

    private static final VoxelShape PLATE_SOUTH = Block.box(4, 12, 12, 12, 16, 13);
    private static final VoxelShape PLATE_NORTH = Block.box(4, 12, 3, 12, 16, 4);
    private static final VoxelShape PLATE_WEST = Block.box(12, 12, 4, 13, 16, 12);
    private static final VoxelShape PLATE_EAST = Block.box(3, 12, 4, 4, 16, 12);

    private static final VoxelShape ARM_NW = Block.box(12, 11, 2, 14, 20, 4);
    private static final VoxelShape ARM_SW = Block.box(12, 11, 12, 14, 20, 14);
    private static final VoxelShape ARM_SE = Block.box(2, 11, 12, 4, 20, 14);
    private static final VoxelShape ARM_NE = Block.box(2, 11, 2, 4, 20, 4);

    private static final VoxelShape SHAPE = Shapes.or(BASE1, BASE2, PILLAR, PLATE_SOUTH, PLATE_NORTH, PLATE_WEST, PLATE_EAST, ARM_NW, ARM_SW, ARM_SE, ARM_NE);

    public BlackstonePedestalBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BlackstonePedestalBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlackstonePedestalBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (itemStack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return Interactions.toItemResult(handleUse(level, pos, player, hand), level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return handleUse(level, pos, player, InteractionHand.MAIN_HAND);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide()) {
            if (level.getBlockEntity(pos) instanceof BlackstonePedestalBlockEntity pedestal) {
                pedestal.onRemoved();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    private InteractionResult handleUse(Level world, BlockPos pos, Player player, InteractionHand hand) {
        if (!(world.getBlockEntity(pos) instanceof BlackstonePedestalBlockEntity pedestal)) return InteractionResult.PASS;
        if (pedestal.isActive()) return InteractionResult.PASS;

        final ItemStack playerStack = player.getItemInHand(hand);
        final ItemStack pedestalItem = pedestal.getItem();

        if (pedestalItem.isEmpty()) {
            if (playerStack.isEmpty()) return InteractionResult.PASS;
            if (world.isClientSide()) return InteractionResult.SUCCESS;

            pedestal.setItem(ItemOps.singleCopy(playerStack));
            ItemOps.decrementPlayerHandItem(player, hand);
        } else if (!world.isClientSide()) {
            if (playerStack.isEmpty()) {
                player.setItemInHand(hand, pedestalItem);
            } else if (ItemOps.canStack(playerStack, pedestalItem)) {
                playerStack.grow(1);
            } else {
                Containers.dropItemStack(world, pos.getX(), pos.getY() + 1f, pos.getZ(), pedestalItem);
            }
            pedestal.setItem(ItemStack.EMPTY);
        }

        return InteractionResult.SUCCESS;
    }
}
