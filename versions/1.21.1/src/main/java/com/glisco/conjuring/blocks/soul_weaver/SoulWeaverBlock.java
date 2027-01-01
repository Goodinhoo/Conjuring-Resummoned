package com.glisco.conjuring.blocks.soul_weaver;

import com.glisco.conjuring.blocks.BlackstonePedestalBlockEntity;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.items.ConjuringScepter;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.Interactions;
import com.glisco.conjuring.shim.ItemOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SoulWeaverBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 2, 14, 2, 14),
            Block.box(4, 2, 4, 12, 4, 12),
            Block.box(10, 4, 4, 12, 9, 6),
            Block.box(10, 4, 10, 12, 9, 12),
            Block.box(4, 14, 4, 12, 16, 12),
            Block.box(5, 9, 5, 11, 14, 11),
            Block.box(4, 9, 11, 12, 12, 12),
            Block.box(4, 9, 4, 12, 12, 5),
            Block.box(11, 9, 5, 12, 12, 11),
            Block.box(4, 9, 5, 5, 12, 11),
            Block.box(4, 4, 4, 6, 9, 6),
            Block.box(4, 4, 10, 6, 9, 12)
    );

    public SoulWeaverBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SoulWeaverBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoulWeaverBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (itemStack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return Interactions.toItemResult(handleUse(state, world, pos, player, hand), world.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return handleUse(state, world, pos, player, InteractionHand.MAIN_HAND);
    }

    private InteractionResult handleUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand) {
        if (!(world.getBlockEntity(pos) instanceof SoulWeaverBlockEntity weaver)) return InteractionResult.PASS;

        if (weaver.isRunning()) return InteractionResult.PASS;

        final ItemStack playerStack = player.getItemInHand(hand);
        final ItemStack weaverItem = weaver.getItem();

        if (playerStack.getItem() == ConjuringItems.CONJURATION_ESSENCE.get() && !weaver.isLit()) {
            weaver.setLit(true);
            if (!ItemOps.emptyAwareDecrement(playerStack)) player.setItemInHand(hand, ItemStack.EMPTY);
            return InteractionResult.SUCCESS;
        }

        if (playerStack.getItem() instanceof ConjuringScepter) {
            weaver.tryStartRitual(player);
            return InteractionResult.SUCCESS;
        }

        if (weaverItem.isEmpty()) {
            if (playerStack.isEmpty()) return InteractionResult.PASS;

            weaver.setItem(ItemOps.singleCopy(playerStack));

            ItemOps.decrementPlayerHandItem(player, hand);
        } else if (!world.isClientSide()) {
            if (playerStack.isEmpty()) {
                player.setItemInHand(hand, weaverItem);
            } else if (ItemOps.canStack(playerStack, weaverItem)) {
                playerStack.grow(1);
            } else {
                Containers.dropItemStack(world, pos.getX(), pos.getY() + 1f, pos.getZ(), weaverItem);
            }
            weaver.setItem(ItemStack.EMPTY);
        }

        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ConjuringBlocks.Entities.SOUL_WEAVER.get(), SoulWeaverBlockEntity::tick);
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !world.isClientSide()) {
            if (world.getBlockEntity(pos) instanceof SoulWeaverBlockEntity weaver) {
                weaver.onBroken();
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (!(world.getBlockEntity(pos) instanceof SoulWeaverBlockEntity weaver)) return;

        for (BlockPos p : weaver.getPedestalPositions()) {
            if (random.nextDouble() > 0.5f) continue;
            if (!(world.getBlockEntity(p) instanceof BlackstonePedestalBlockEntity pedestal)) continue;
            if (pedestal.getLinkedFunnel() == null) continue;
            if (pedestal.getLinkedFunnel().compareTo(pos) != 0) return;

            ClientParticles.spawnEnchantParticles(world, Vec3.atLowerCornerOf(p).add(0.5, 0.5, 0.5), Vec3.atLowerCornerOf(pos).add(0.5, 1.5, 0.5), 0);
        }
    }
}
