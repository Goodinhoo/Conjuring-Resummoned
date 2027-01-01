package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.shim.WorldOps;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiPredicate;

public class BlockCrawler {

    public static final BiPredicate<Block, BlockState> IDENTITY_PREDICATE = (block, blockState) -> block == blockState.getBlock();
    private static final ConcurrentLinkedQueue<CrawlData> blocksToCrawl = new ConcurrentLinkedQueue<>();

    public static void crawl(Level world, BlockPos firstBlock, ItemStack breakStack, UUID miner, int maxBlocks) {
        crawl(world, firstBlock, breakStack, miner, maxBlocks, IDENTITY_PREDICATE);
    }

    public static void crawl(Level world, BlockPos firstBlock, ItemStack breakStack, UUID miner, int maxBlocks, BiPredicate<Block, BlockState> predicate) {

        if (world.isClientSide()) return;

        Block blockType = world.getBlockState(firstBlock).getBlock();

        List<BlockPos> foundBlocks = new ArrayList<>(Collections.singletonList(firstBlock));
        ConcurrentLinkedQueue<BlockPos> scanBlocks = new ConcurrentLinkedQueue<>(foundBlocks);

        int counter = 0;
        do {

            //Scan current layer
            outerLoop:
            for (BlockPos foundBlock : scanBlocks) {

                scanBlocks.remove(foundBlock);

                //Scan neighbours
                for (BlockPos pos : BlockPos.betweenClosed(foundBlock.offset(-1, -1, -1), foundBlock.offset(1, 1, 1))) {
                    if (foundBlocks.size() >= maxBlocks) break outerLoop;
                    if (!predicate.test(blockType, world.getBlockState(pos)) || foundBlocks.contains(pos)) continue;

                    var immutable = pos.immutable();
                    foundBlocks.add(immutable);
                    scanBlocks.add(immutable);

                }
            }

            counter++;
        } while (!scanBlocks.isEmpty() && counter < 25);

        blocksToCrawl.add(new CrawlData(world.dimension(), breakStack, foundBlocks, miner));

    }

    public static void tick(ServerLevel world) {
        if (world.getGameTime() % 2 != 0) return;

        for (CrawlData data : blocksToCrawl) {
            if (!data.world().equals(world.dimension())) continue;

            if (data.isEmpty()) {
                blocksToCrawl.remove(data);
                continue;
            }

            BlockPos pos = data.getFirstAndRemove();
            WorldOps.breakBlockWithItem(world, pos, data.mineItem(), world.getEntity(data.miner()));
            ConjuringParticleEvents.BREAK_BLOCK.spawn(world, Vec3.atLowerCornerOf(pos), null);
        }
    }

    private record CrawlData(ResourceKey<Level> world, ItemStack mineItem, List<BlockPos> blocksToMine, UUID miner) {

        public boolean isEmpty() {
            return this.blocksToMine.isEmpty();
        }

        public BlockPos getFirstAndRemove() {
            return this.blocksToMine.remove(0);
        }
    }

}
