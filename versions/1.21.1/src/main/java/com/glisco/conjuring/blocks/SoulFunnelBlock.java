package com.glisco.conjuring.blocks;

import com.glisco.conjuring.items.ConjuringFocus;
import com.glisco.conjuring.items.ConjuringScepter;
import com.glisco.conjuring.shim.ClientParticles;
import com.glisco.conjuring.shim.Interactions;
import com.glisco.conjuring.shim.ItemOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SoulFunnelBlock extends BaseEntityBlock {

    private static final VoxelShape PILLAR1 = Block.box(12, 0, 0, 16, 9, 4);
    private static final VoxelShape PILLAR2 = Block.box(12, 0, 12, 16, 9, 16);
    private static final VoxelShape PILLAR3 = Block.box(0, 0, 12, 4, 9, 16);
    private static final VoxelShape PILLAR4 = Block.box(0, 0, 0, 4, 9, 4);

    private static final VoxelShape WALL1 = Block.box(4, 0, 0, 12, 6, 4);
    private static final VoxelShape WALL2 = Block.box(12, 0, 4, 16, 6, 12);
    private static final VoxelShape WALL3 = Block.box(4, 0, 12, 12, 6, 16);
    private static final VoxelShape WALL4 = Block.box(0, 0, 4, 4, 6, 12);

    private static final VoxelShape SOUL_SAND = Block.box(4, 0, 4, 12, 5, 12);

    private static final VoxelShape SHAPE = Shapes.or(SOUL_SAND, PILLAR1, PILLAR2, PILLAR3, PILLAR4, WALL1, WALL2, WALL3, WALL4);

    public static final BooleanProperty FILLED = BooleanProperty.create("filled");

    public SoulFunnelBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FILLED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SoulFunnelBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoulFunnelBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack itemStack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (itemStack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return Interactions.toItemResult(handleUse(state, world, pos, player, hand), world.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hitResult) {
        return handleUse(state, world, pos, player, InteractionHand.MAIN_HAND);
    }

    private InteractionResult handleUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand) {
        if (!(world.getBlockEntity(pos) instanceof SoulFunnelBlockEntity funnel)) return InteractionResult.PASS;

        final ItemStack playerStack = player.getItemInHand(hand);
        if (playerStack.isEmpty() && player.isShiftKeyDown()) {
            if (!world.isClientSide()) return InteractionResult.SUCCESS;

            List<BlockPos> possiblePedestals = new ArrayList<>();
            possiblePedestals.add(pos.offset(3, 0, 0));
            possiblePedestals.add(pos.offset(-3, 0, 0));
            possiblePedestals.add(pos.offset(0, 0, 3));
            possiblePedestals.add(pos.offset(0, 0, -3));

            ClientParticles.setParticleCount(50);
            ClientParticles.persist();

            for (BlockPos pedestal : possiblePedestals) {
                if (world.getBlockEntity(pedestal) instanceof BlackstonePedestalBlockEntity) continue;
                ClientParticles.spawnPrecise(ParticleTypes.DRIPPING_OBSIDIAN_TEAR, world,
                        new Vec3(pedestal.getX() + 0.5, pedestal.getY() + 0.75, pedestal.getZ() + 0.5), 0.5, 0.75, 0.5);
            }

            ClientParticles.reset();
            return InteractionResult.SUCCESS;
        }

        if (playerStack.is(Items.SOUL_SAND) && !state.getValue(FILLED)) {
            world.setBlock(pos, state.setValue(FILLED, true), Block.UPDATE_ALL);

            ItemOps.decrementPlayerHandItem(player, hand);

            if (!world.isClientSide()) {
                world.playSound(null, pos, SoundEvents.SOUL_SAND_PLACE, SoundSource.BLOCKS, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }

        if (playerStack.getItem() instanceof ConjuringScepter) {
            if (funnel.tryStartRitual(player)) return InteractionResult.SUCCESS;
        }

        if (!state.getValue(FILLED)) return InteractionResult.PASS;

        ItemStack funnelFocus = funnel.getItem();

        if (funnelFocus.isEmpty()) {
            if (!(playerStack.getItem() instanceof ConjuringFocus))
                return InteractionResult.PASS;

            if (!world.isClientSide()) {
                funnel.setItem(playerStack.copy());
                player.setItemInHand(hand, ItemStack.EMPTY);
            }
        } else {
            if (!world.isClientSide() && !funnel.isRitualRunning()) {
                if (playerStack.isEmpty()) {
                    player.setItemInHand(hand, funnelFocus);
                } else {
                    Containers.dropItemStack(world, pos.getX(), pos.getY() + 0.55d, pos.getZ(), funnelFocus);
                }
                funnel.setItem(ItemStack.EMPTY);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !world.isClientSide()) {
            if (world.getBlockEntity(pos) instanceof SoulFunnelBlockEntity funnel) {
                funnel.onBroken();
            }
            if (state.getValue(FILLED)) {
                Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(Items.SOUL_SAND));
            }
        }
        super.onRemove(state, world, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ConjuringBlocks.Entities.SOUL_FUNNEL.get(),
                world.isClientSide() ? SoulFunnelBlockEntity.CLIENT_TICKER : SoulFunnelBlockEntity.SERVER_TICKER);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (!(world.getBlockEntity(pos) instanceof SoulFunnelBlockEntity funnel)) return;

        for (BlockPos p : funnel.getPedestalPositions()) {
            if (random.nextDouble() > 0.5f) continue;
            if (!(world.getBlockEntity(p) instanceof BlackstonePedestalBlockEntity pedestal)) continue;

            if (pedestal.getLinkedFunnel() == null) continue;
            if (pedestal.getLinkedFunnel().compareTo(pos) != 0) return;

            ClientParticles.spawnEnchantParticles(world, Vec3.atLowerCornerOf(p).add(0.5, 0.5, 0.5), Vec3.atLowerCornerOf(pos).add(0.5, 1, 0.5), 0);
        }
    }
}
