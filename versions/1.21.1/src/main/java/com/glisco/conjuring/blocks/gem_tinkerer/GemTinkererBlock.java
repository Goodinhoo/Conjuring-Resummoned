package com.glisco.conjuring.blocks.gem_tinkerer;

import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.shim.Interactions;
import com.glisco.conjuring.shim.ItemOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class GemTinkererBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Block.box(6, 3.6, 6, 10, 14.8, 10);
    private static final Map<Direction, Integer> SIDE_TO_INDEX = new EnumMap<>(Direction.class);

    static {
        SIDE_TO_INDEX.put(Direction.EAST, 4);
        SIDE_TO_INDEX.put(Direction.NORTH, 2);
        SIDE_TO_INDEX.put(Direction.WEST, 1);
        SIDE_TO_INDEX.put(Direction.SOUTH, 3);
        SIDE_TO_INDEX.put(Direction.UP, 0);
        SIDE_TO_INDEX.put(Direction.DOWN, 0);
    }

    public GemTinkererBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(GemTinkererBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GemTinkererBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ConjuringBlocks.Entities.GEM_TINKERER.get(), GemTinkererBlockEntity::tick);
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !world.isClientSide()) {
            if (world.getBlockEntity(pos) instanceof GemTinkererBlockEntity tinkerer) {
                tinkerer.dropContents();
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // We don't allow offhand because it confuses people
        if (hand == InteractionHand.OFF_HAND) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (itemStack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return Interactions.toItemResult(handleUse(state, world, pos, player, hand, hit), world.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return handleUse(state, world, pos, player, InteractionHand.MAIN_HAND, hit);
    }

    private InteractionResult handleUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof GemTinkererBlockEntity tinkerer)) return InteractionResult.PASS;

        final Integer sideIndex = SIDE_TO_INDEX.get(hit.getDirection());
        if (sideIndex == null) return InteractionResult.PASS;

        if (tinkerer.isRunning()) {
            if (!tinkerer.isCraftingComplete() || !player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;

            player.setItemInHand(hand, tinkerer.getInventory().get(sideIndex));
            tinkerer.getInventory().set(sideIndex, ItemStack.EMPTY);
            tinkerer.setChanged();
            return InteractionResult.SUCCESS;
        }

        ItemStack playerStack = player.getItemInHand(hand);
        var tinkererInventory = tinkerer.getInventory();

        if (playerStack.isEmpty()) {
            if (player.isShiftKeyDown()) {
                if (hit.getDirection() == Direction.UP) {
                    for (int i = 1; i < 5; i++) {
                        player.getInventory().placeItemBackInInventory(tinkererInventory.get(i));
                        tinkererInventory.set(i, ItemStack.EMPTY);
                    }

                    tinkerer.setChanged();
                    return InteractionResult.SUCCESS;
                }

                return tinkerer.onUse(player);
            }

            ItemStack sideStack = tinkererInventory.get(sideIndex);
            if (sideStack.isEmpty()) return InteractionResult.PASS;

            player.setItemInHand(hand, sideStack);

            tinkererInventory.set(sideIndex, ItemStack.EMPTY);
            tinkerer.setChanged();
        } else {
            ItemStack sideStack = tinkererInventory.get(sideIndex);

            if (hit.getDirection() == Direction.UP && !tinkererInventory.get(sideIndex).isEmpty() && !ItemStack.isSameItem(sideStack, playerStack)) {
                for (int i = 1; i < 5; i++) {
                    if (!tinkererInventory.get(i).isEmpty()) continue;
                    tinkererInventory.set(i, ItemOps.singleCopy(playerStack));

                    if (!ItemOps.emptyAwareDecrement(playerStack)) {
                        player.setItemInHand(hand, ItemStack.EMPTY);
                        break;
                    }
                }

                tinkerer.setChanged();
            } else {
                if (sideStack.isEmpty()) {
                    tinkererInventory.set(sideIndex, ItemOps.singleCopy(playerStack));
                    tinkerer.setChanged();

                    ItemOps.decrementPlayerHandItem(player, hand);
                } else {
                    if (!ItemOps.canStack(playerStack, sideStack)) return InteractionResult.PASS;

                    tinkererInventory.set(sideIndex, ItemStack.EMPTY);
                    tinkerer.setChanged();

                    playerStack.grow(1);
                }
            }
        }

        return InteractionResult.SUCCESS;
    }
}
