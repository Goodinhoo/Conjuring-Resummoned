package com.glisco.conjuring;

import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererRecipe;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererRecipeSerializer;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipe;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverRecipeSerializer;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlock;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeRecipe;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeRecipeSerializer;
import com.glisco.conjuring.client.ConjuringClient;
import com.glisco.conjuring.compat.guideme.ConjuringGuides;
import com.glisco.conjuring.entities.*;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.items.soul_alloy_tools.BlockCrawler;
import com.glisco.conjuring.items.soul_alloy_tools.ChangeToolModePacket;
import com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyToolAbilities;
import com.glisco.conjuring.util.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.IgniteDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

@Mod(Conjuring.MOD_ID)
public class Conjuring {

    public static final String MOD_ID = "conjuring_resummoned";

    public static final ConjuringConfig CONFIG = ConjuringConfig.createAndLoad();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CONJURING_GROUP = CREATIVE_MODE_TABS.register("conjuring",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ConjuringBlocks.CONJURER.get()))
                    .title(Component.translatable("itemGroup.conjuring.conjuring"))
                    .displayItems((params, output) -> {
                        output.accept(ConjuringItems.CONJURER.get());
                        output.accept(ConjuringItems.SOULFIRE_FORGE.get());
                        output.accept(ConjuringItems.BLACKSTONE_PEDESTAL.get());
                        output.accept(ConjuringItems.SOUL_FUNNEL.get());
                        output.accept(ConjuringItems.SOUL_WEAVER.get());
                        output.accept(ConjuringItems.GEM_TINKERER.get());

                        output.accept(ConjuringItems.CONJURING_SCEPTER.get());
                        output.accept(ConjuringItems.SUPERIOR_CONJURING_SCEPTER.get());
                        output.accept(ConjuringItems.CONJURING_FOCUS.get());
                        output.accept(ConjuringItems.STABILIZED_CONJURING_FOCUS.get());
                        output.accept(ConjuringItems.ENCHIRIDION.get());

                        output.accept(ConjuringItems.SOUL_ALLOY_SWORD.get());
                        output.accept(ConjuringItems.SOUL_ALLOY_PICKAXE.get());
                        output.accept(ConjuringItems.SOUL_ALLOY_HATCHET.get());
                        output.accept(ConjuringItems.SOUL_ALLOY_SHOVEL.get());
                        output.accept(ConjuringItems.SOUL_ALLOY_SCYTHE.get());

                        output.accept(ConjuringItems.SOUL_ALLOY.get());
                        output.accept(ConjuringItems.SOUL_SLICE.get());
                        output.accept(ConjuringItems.SOUL_ROD.get());
                        output.accept(ConjuringItems.CONJURATION_ESSENCE.get());
                        output.accept(ConjuringItems.LESSER_CONJURATION_ESSENCE.get());
                        output.accept(ConjuringItems.DISTILLED_SPIRIT.get());

                        output.accept(ConjuringItems.GEM_SOCKET.get());
                        output.accept(ConjuringItems.HASTE_CHARM.get());
                        output.accept(ConjuringItems.IGNORANCE_CHARM.get());
                        output.accept(ConjuringItems.ABUNDANCE_CHARM.get());
                        output.accept(ConjuringItems.SCOPE_CHARM.get());
                        output.accept(ConjuringItems.HASTE_GEM.get());
                        output.accept(ConjuringItems.IGNORANCE_GEM.get());
                        output.accept(ConjuringItems.ABUNDANCE_GEM.get());
                        output.accept(ConjuringItems.SCOPE_GEM.get());

                        output.accept(ConjuringItems.PIZZA.get());
                    })
                    .build());

    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<ConjurerScreenHandler>> CONJURER_MENU_TYPE =
            MENU_TYPES.register("conjurer", () -> new MenuType<>(ConjurerScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<SoulfireForgeScreenHandler>> SOULFIRE_FORGE_MENU_TYPE =
            MENU_TYPES.register("soulfire_forge", () -> new MenuType<>(SoulfireForgeScreenHandler::new, FeatureFlags.VANILLA_SET));

    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SoulProjectileEntity>> SOUL_PROJECTILE =
            ENTITIES.registerEntityType("soul_projectile", SoulProjectileEntity::new, MobCategory.MISC, builder -> builder.sized(0.25f, 0.25f));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulDiggerEntity>> SOUL_DIGGER =
            ENTITIES.registerEntityType("soul_digger", SoulDiggerEntity::new, MobCategory.MISC, builder -> builder.sized(0.25f, 0.25f));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulHarvesterEntity>> SOUL_HARVESTER =
            ENTITIES.registerEntityType("soul_harvester", SoulHarvesterEntity::new, MobCategory.MISC, builder -> builder.sized(0.25f, 0.25f));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulFellerEntity>> SOUL_FELLER =
            ENTITIES.registerEntityType("soul_feller", SoulFellerEntity::new, MobCategory.MISC, builder -> builder.sized(0.25f, 0.25f));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulMagnetEntity>> SOUL_MAGNET =
            ENTITIES.registerEntityType("soul_magnet", SoulMagnetEntity::new, MobCategory.MISC, builder -> builder.sized(0.25f, 0.25f));

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);
    public static final DeferredHolder<SoundEvent, SoundEvent> WEEE =
            SOUND_EVENTS.register("block.soul_weaver.weee", () -> SoundEvent.createVariableRangeEvent(id("block.soul_weaver.weee")));

    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPES =
            DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, MOD_ID);
    public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<SoulfireForgeIgniteDispenseBehavior>> SOULFIRE_FORGE_IGNITE_DISPENSE_BEHAVIOR =
            DISPENSE_BEHAVIOR_TYPES.register("soulfire_forge_ignite", () -> SoulfireForgeIgniteDispenseBehavior.MAP_CODEC);

    public static final DeferredRegister<CriterionTrigger<?>> CRITERIA_TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, MOD_ID);
    public static final DeferredHolder<CriterionTrigger<?>, ExtractionRitualCriterion> EXTRACTION_RITUAL_CRITERION =
            CRITERIA_TRIGGERS.register("extraction_ritual", ExtractionRitualCriterion::new);
    public static final DeferredHolder<CriterionTrigger<?>, GemTinkeringCriterion> GEM_TINKERING_CRITERION =
            CRITERIA_TRIGGERS.register("gem_tinkering", GemTinkeringCriterion::new);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<SoulfireForgeRecipe>> SOULFIRE_FORGE_RECIPE_TYPE =
            RECIPE_TYPES.register("soulfire_forge", () -> RecipeType.simple(id("soulfire_forge")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SoulfireForgeRecipe>> SOULFIRE_FORGE_RECIPE_SERIALIZER =
            RECIPE_SERIALIZERS.register("soulfire_forge", () -> new RecipeSerializer<>(SoulfireForgeRecipeSerializer.MAP_CODEC, SoulfireForgeRecipeSerializer.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<SoulWeaverRecipe>> SOUL_WEAVER_RECIPE_TYPE =
            RECIPE_TYPES.register("soul_weaving", () -> RecipeType.simple(id("soul_weaving")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SoulWeaverRecipe>> SOUL_WEAVER_RECIPE_SERIALIZER =
            RECIPE_SERIALIZERS.register("soul_weaving", () -> new RecipeSerializer<>(SoulWeaverRecipeSerializer.MAP_CODEC, SoulWeaverRecipeSerializer.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<GemTinkererRecipe>> GEM_TINKERER_RECIPE_TYPE =
            RECIPE_TYPES.register("gem_tinkering", () -> RecipeType.simple(id("gem_tinkering")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GemTinkererRecipe>> GEM_TINKERER_RECIPE_SERIALIZER =
            RECIPE_SERIALIZERS.register("gem_tinkering", () -> new RecipeSerializer<>(GemTinkererRecipeSerializer.MAP_CODEC, GemTinkererRecipeSerializer.STREAM_CODEC));

    private static final Identifier SPAWNER_LOOT_TABLE = Identifier.withDefaultNamespace("blocks/spawner");

    public Conjuring(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.LOCAL, ConjuringConfig.SPEC);

        ConjuringBlocks.register(modEventBus);
        ConjuringItems.register(modEventBus);

        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        ENTITIES.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);
        DISPENSE_BEHAVIOR_TYPES.register(modEventBus);
        CRITERIA_TRIGGERS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(Conjuring::onRegisterPayloads);
        modEventBus.addListener(Conjuring::onModifyDefaultComponents);

        NeoForge.EVENT_BUS.addListener(Conjuring::onServerTick);
        NeoForge.EVENT_BUS.addListener(Conjuring::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(Conjuring::onLootTableLoad);
        NeoForge.EVENT_BUS.addListener(Conjuring::onDatapackSync);

        SoulAlloyToolAbilities.registerCommonEvents();
        ConjuringParticleEvents.register();

        // GuideME's static guide builder builds client-only scene extensions, so guides can only be
        // registered on the client. The guide ID is still resolved through GuideME's proxy on use.
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ConjuringGuides.register();
            ConjuringClient.register(modEventBus);
        }
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        event.sendRecipes(
                SOULFIRE_FORGE_RECIPE_TYPE.get(),
                SOUL_WEAVER_RECIPE_TYPE.get(),
                GEM_TINKERER_RECIPE_TYPE.get());
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(ChangeToolModePacket.TYPE, ChangeToolModePacket.CODEC, ChangeToolModePacket::onPacket);
    }

    private static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modify(Items.FLINT_AND_STEEL, (components, context, item) -> components.set(
                DataComponents.DISPENSE_BEHAVIOR,
                Holder.direct(List.of(SoulfireForgeIgniteDispenseBehavior.INSTANCE, IgniteDispenseBehavior.INSTANCE))));
    }

    public static final class SoulfireForgeIgniteDispenseBehavior implements DispenseBehavior {
        public static final SoulfireForgeIgniteDispenseBehavior INSTANCE = new SoulfireForgeIgniteDispenseBehavior();
        public static final MapCodec<SoulfireForgeIgniteDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

        private SoulfireForgeIgniteDispenseBehavior() {}

        @Override
        public DispenseResult execute(BlockSource source, ItemStack stack) {
            Direction direction = source.state().getValue(DispenserBlock.FACING);
            BlockPos targetPos = source.pos().relative(direction);
            BlockState state = source.level().getBlockState(targetPos);

            if (state.getBlock() instanceof SoulfireForgeBlock && !state.getValue(SoulfireForgeBlock.BURNING)) {
                source.level().setBlockAndUpdate(targetPos, state.setValue(SoulfireForgeBlock.BURNING, true));
                stack.hurtAndBreak(1, source.level(), (ServerPlayer) null, item -> {});
                return DispenseResult.success(stack.isEmpty() ? ItemStack.EMPTY : stack);
            }

            return DispenseResult.failure();
        }

        @Override
        public MapCodec<SoulfireForgeIgniteDispenseBehavior> codec() {
            return MAP_CODEC;
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            BlockCrawler.tick(level);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CreateConjuringFocusCommand.register(event.getDispatcher(), event.getBuildContext());
    }

    private static void onLootTableLoad(LootTableLoadEvent event) {
        if (SPAWNER_LOOT_TABLE.equals(event.getName())) {
            var entry = LootItem.lootTableItem(ConjuringItems.CONJURATION_ESSENCE.get());

            if (CONFIG.conjurer_config.fortuneEnabled()) {
                Holder<Enchantment> fortune = event.getRegistries().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
                entry.apply(ApplyBonusCount.addOreBonusCount(fortune));
            }

            if (CONFIG.conjurer_config.respectSilkTouch()) {
                Holder<Enchantment> silkTouch = event.getRegistries().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
                ItemPredicate.Builder predicate = ItemPredicate.Builder.item().withComponents(
                        DataComponentMatchers.Builder.components()
                                .partial(DataComponentPredicates.ENCHANTMENTS,
                                        EnchantmentsPredicate.enchantments(List.of(
                                                new EnchantmentPredicate(silkTouch, MinMaxBounds.Ints.atLeast(1)))))
                                .build());
                entry.when(InvertedLootItemCondition.invert(MatchTool.toolMatches(predicate)));
            }

            event.getTable().addPool(LootPool.lootPool().add(entry).build());
        }

        injectChestLoot(event, BuiltInLootTables.SIMPLE_DUNGEON, 0.35f);
        injectChestLoot(event, BuiltInLootTables.BASTION_TREASURE, 0.175f);
        injectChestLoot(event, BuiltInLootTables.DESERT_PYRAMID, 0.2f);
        injectChestLoot(event, BuiltInLootTables.STRONGHOLD_CORRIDOR, 0.2f);
        injectChestLoot(event, BuiltInLootTables.STRONGHOLD_LIBRARY, 0.05f);
    }

    private static void injectChestLoot(LootTableLoadEvent event, ResourceKey<LootTable> tableKey, float chance) {
        if (!event.getName().equals(tableKey.identifier())) return;

        event.getTable().addPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(ConjuringItems.CONJURATION_ESSENCE.get()))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .build());
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ResourceKey<DamageType> damageTypeKey(String path) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, id(path));
    }
}
