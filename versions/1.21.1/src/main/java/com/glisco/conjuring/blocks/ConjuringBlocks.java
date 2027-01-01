package com.glisco.conjuring.blocks;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.conjurer.ConjurerBlock;
import com.glisco.conjuring.blocks.conjurer.ConjurerBlockEntity;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlock;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlockEntity;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverBlock;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverBlockEntity;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlock;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ConjuringBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Conjuring.MOD_ID);

    public static final DeferredBlock<ConjurerBlock> CONJURER = BLOCKS.registerBlock("conjurer", ConjurerBlock::new,
            BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F).sound(SoundType.METAL).noOcclusion());
    public static final DeferredBlock<SoulfireForgeBlock> SOULFIRE_FORGE = BLOCKS.registerBlock("soulfire_forge", SoulfireForgeBlock::new,
            BlockBehaviour.Properties.of().requiresCorrectToolForDrops().strength(5.0F, 1200.0F).sound(SoundType.STONE).noOcclusion()
                    .lightLevel(state -> state.getValue(SoulfireForgeBlock.BURNING) ? 13 : 0));
    public static final DeferredBlock<BlackstonePedestalBlock> BLACKSTONE_PEDESTAL = BLOCKS.registerBlock("blackstone_pedestal", BlackstonePedestalBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BLACKSTONE).noOcclusion());
    public static final DeferredBlock<SoulFunnelBlock> SOUL_FUNNEL = BLOCKS.registerBlock("soul_funnel", SoulFunnelBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BLACKSTONE).noOcclusion());
    public static final DeferredBlock<SoulWeaverBlock> SOUL_WEAVER = BLOCKS.registerBlock("soul_weaver", SoulWeaverBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BLACKSTONE).noOcclusion());
    public static final DeferredBlock<GemTinkererBlock> GEM_TINKERER = BLOCKS.registerBlock("gem_tinkerer", GemTinkererBlock::new,
            BlockBehaviour.Properties.ofLegacyCopy(Blocks.BLACKSTONE).noOcclusion());

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        Entities.register(eventBus);
    }

    public static class Entities {

        public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Conjuring.MOD_ID);

        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ConjurerBlockEntity>> CONJURER =
                BLOCK_ENTITY_TYPES.register("conjurer", () -> BlockEntityType.Builder.of(ConjurerBlockEntity::new, ConjuringBlocks.CONJURER.get()).build(null));
        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulfireForgeBlockEntity>> SOULFIRE_FORGE =
                BLOCK_ENTITY_TYPES.register("soulfire_forge", () -> BlockEntityType.Builder.of(SoulfireForgeBlockEntity::new, ConjuringBlocks.SOULFIRE_FORGE.get()).build(null));
        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlackstonePedestalBlockEntity>> BLACKSTONE_PEDESTAL =
                BLOCK_ENTITY_TYPES.register("blackstone_pedestal", () -> BlockEntityType.Builder.of(BlackstonePedestalBlockEntity::new, ConjuringBlocks.BLACKSTONE_PEDESTAL.get()).build(null));
        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulFunnelBlockEntity>> SOUL_FUNNEL =
                BLOCK_ENTITY_TYPES.register("soul_funnel", () -> BlockEntityType.Builder.of(SoulFunnelBlockEntity::new, ConjuringBlocks.SOUL_FUNNEL.get()).build(null));
        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulWeaverBlockEntity>> SOUL_WEAVER =
                BLOCK_ENTITY_TYPES.register("soul_weaver", () -> BlockEntityType.Builder.of(SoulWeaverBlockEntity::new, ConjuringBlocks.SOUL_WEAVER.get()).build(null));
        public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GemTinkererBlockEntity>> GEM_TINKERER =
                BLOCK_ENTITY_TYPES.register("gem_tinkerer", () -> BlockEntityType.Builder.of(GemTinkererBlockEntity::new, ConjuringBlocks.GEM_TINKERER.get()).build(null));

        public static void register(IEventBus eventBus) {
            BLOCK_ENTITY_TYPES.register(eventBus);
        }
    }
}
