package com.glisco.conjuring.blocks.soulfire_forge;

import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.shim.Interactions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SoulfireForgeBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty BURNING = BooleanProperty.create("burning");

    private static final VoxelShape BASE = Shapes.or(
            Block.box(0, 0, 0, 16, 3, 16),
            Block.box(3, 3, 3, 13, 6, 13),
            Block.box(2, 6, 2, 14, 9, 14)
    );

    private static final VoxelShape N = Shapes.or(
            Block.box(3, 9, 1, 13, 11, 3),
            Block.box(3, 9, 3, 13, 10, 13),
            Block.box(12, 10, 7, 13, 16, 9),
            Block.box(13, 9, 1, 15, 16, 13),
            Block.box(7, 10, 12, 9, 16, 13),
            Block.box(3, 10, 7, 4, 16, 9),
            Block.box(1, 9, 13, 15, 16, 15),
            Block.box(1, 9, 1, 3, 16, 13),
            Block.box(2, 16, 4, 14, 19, 14),
            Block.box(4, 19, 5, 12, 20, 11)
    );

    private static final VoxelShape S = Shapes.or(
            Block.box(3, 9, 13, 13, 11, 15),
            Block.box(3, 9, 3, 13, 10, 13),
            Block.box(3, 10, 7, 4, 16, 9),
            Block.box(1, 9, 3, 3, 16, 15),
            Block.box(7, 10, 3, 9, 16, 4),
            Block.box(12, 10, 7, 13, 16, 9),
            Block.box(1, 9, 1, 15, 16, 3),
            Block.box(13, 9, 3, 15, 16, 15),
            Block.box(2, 16, 2, 14, 19, 12),
            Block.box(4, 19, 5, 12, 20, 11)
    );

    private static final VoxelShape W = Shapes.or(
            Block.box(1, 9, 3, 3, 11, 13),
            Block.box(3, 9, 3, 13, 10, 13),
            Block.box(7, 10, 3, 9, 16, 4),
            Block.box(1, 9, 1, 13, 16, 3),
            Block.box(12, 10, 7, 13, 16, 9),
            Block.box(7, 10, 12, 9, 16, 13),
            Block.box(13, 9, 1, 15, 16, 15),
            Block.box(1, 9, 13, 13, 16, 15),
            Block.box(4, 16, 2, 14, 19, 14),
            Block.box(5, 19, 4, 11, 20, 12)
    );

    private static final VoxelShape E = Shapes.or(
            Block.box(13, 9, 3, 15, 11, 13),
            Block.box(3, 9, 3, 13, 10, 13),
            Block.box(7, 10, 12, 9, 16, 13),
            Block.box(3, 9, 13, 15, 16, 15),
            Block.box(3, 10, 7, 4, 16, 9),
            Block.box(7, 10, 3, 9, 16, 4),
            Block.box(1, 9, 1, 3, 16, 15),
            Block.box(3, 9, 1, 15, 16, 3),
            Block.box(2, 16, 2, 12, 19, 14),
            Block.box(5, 19, 4, 11, 20, 12)
    );

    private static final VoxelShape SHAPE_N = Shapes.or(BASE, N);
    private static final VoxelShape SHAPE_S = Shapes.or(BASE, S);
    private static final VoxelShape SHAPE_W = Shapes.or(BASE, W);
    private static final VoxelShape SHAPE_E = Shapes.or(BASE, E);

    public SoulfireForgeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BURNING, false).setValue(FACING, Direction.NORTH));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoulfireForgeBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SoulfireForgeBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> SHAPE_E;
            case WEST -> SHAPE_W;
            case SOUTH -> SHAPE_S;
            default -> SHAPE_N;
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(BURNING, false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BURNING, FACING);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (itemStack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (itemStack.is(Items.FLINT_AND_STEEL) && !state.getValue(BURNING)) {
            if (world.isClientSide()) return ItemInteractionResult.SUCCESS;

            world.setBlock(pos, state.setValue(BURNING, true), Block.UPDATE_ALL);
            itemStack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

            return ItemInteractionResult.CONSUME;
        }

        if (world.isClientSide()) return ItemInteractionResult.SUCCESS;

        MenuProvider screenHandlerFactory = state.getMenuProvider(world, pos);
        if (screenHandlerFactory != null) {
            player.openMenu(screenHandlerFactory);
        }

        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (world.isClientSide()) return InteractionResult.SUCCESS;

        MenuProvider screenHandlerFactory = state.getMenuProvider(world, pos);
        if (screenHandlerFactory != null) {
            player.openMenu(screenHandlerFactory);
        }

        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ConjuringBlocks.Entities.SOULFIRE_FORGE.get(),
                world.isClientSide() ? SoulfireForgeBlockEntity.CLIENT_TICKER : SoulfireForgeBlockEntity.SERVER_TICKER);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        if (!(world.getBlockEntity(pos) instanceof SoulfireForgeBlockEntity forge)) return 0;
        return Math.round(forge.getProgress() * 0.46875f);
    }
}
