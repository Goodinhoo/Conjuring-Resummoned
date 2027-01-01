package com.glisco.conjuring.client;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.client.ber.*;
import com.glisco.conjuring.client.ui.ConjurerScreen;
import com.glisco.conjuring.client.ui.SoulfireForgeScreen;
import com.glisco.conjuring.entities.SoulEntityRenderer;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.items.ConjuringScepter;
import com.glisco.conjuring.items.soul_alloy_tools.ChangeToolModePacket;
import com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyTool;
import com.glisco.conjuring.items.soul_alloy_tools.SoulAlloyToolAbilities;
import com.glisco.conjuring.shim.Data;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Conjuring.MOD_ID, value = Dist.CLIENT)
public final class ConjuringClient {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Conjuring.id("main"));
    public static @Nullable KeyMapping TOGGLE_TOOL_MODE;

    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(Conjuring.MOD_ID);
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(Conjuring.MOD_ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(Conjuring.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES =
            DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, Conjuring.MOD_ID);

    static {
        MENU_SCREENS.registerScreen(Conjuring.CONJURER_MENU_TYPE, ConjurerScreen::new);
        MENU_SCREENS.registerScreen(Conjuring.SOULFIRE_FORGE_MENU_TYPE, SoulfireForgeScreen::new);

        BLOCK_ENTITY_RENDERERS.registerRenderer(ConjuringBlocks.Entities.CONJURER, ConjurerBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ConjuringBlocks.Entities.BLACKSTONE_PEDESTAL, BlackstonePedestalBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ConjuringBlocks.Entities.SOUL_FUNNEL, SoulFunnelBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ConjuringBlocks.Entities.SOUL_WEAVER, SoulWeaverBlockEntityRenderer::new);
        BLOCK_ENTITY_RENDERERS.registerRenderer(ConjuringBlocks.Entities.GEM_TINKERER, GemTinkererBlockEntityRenderer::new);

        ENTITY_RENDERERS.registerRenderer(Conjuring.SOUL_PROJECTILE, SoulEntityRenderer::new);
        ENTITY_RENDERERS.registerRenderer(Conjuring.SOUL_DIGGER, SoulEntityRenderer::new);
        ENTITY_RENDERERS.registerRenderer(Conjuring.SOUL_FELLER, SoulEntityRenderer::new);
        ENTITY_RENDERERS.registerRenderer(Conjuring.SOUL_MAGNET, SoulEntityRenderer::new);
        ENTITY_RENDERERS.registerRenderer(Conjuring.SOUL_HARVESTER, SoulEntityRenderer::new);

        CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register("has_soul", () -> HasSoulProperty.MAP_CODEC);
        CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register("is_sandwich", () -> IsSandwichProperty.MAP_CODEC);
        CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register("is_brinsa", () -> IsBrinsaProperty.MAP_CODEC);
    }

    private ConjuringClient() {}

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.register(modEventBus);
        BLOCK_ENTITY_RENDERERS.register(modEventBus);
        ENTITY_RENDERERS.register(modEventBus);
        CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register(modEventBus);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        KeyMapping mapping = new KeyMapping("key.conjuring.toggle_tool_mode", InputConstants.KEY_LALT, CATEGORY);
        TOGGLE_TOOL_MODE = mapping;
        event.register(mapping);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            ConjuringScepter.clientTick(client.player);
        }

        KeyMapping mapping = TOGGLE_TOOL_MODE;
        if (mapping == null) return;
        while (mapping.consumeClick()) {
            ClientPacketDistributor.sendToServer(ChangeToolModePacket.create());
        }
    }

    @SubscribeEvent
    public static void registerHudLayers(RegisterHudLayersEvent event) {
        event.wrapLayer(VanillaHudLayers.CROSSHAIR, original -> graphics -> {
            original.render(graphics);

            Minecraft client = Minecraft.getInstance();
            if (client.player == null) return;
            if (client.options.attackIndicator().get() != AttackIndicatorStatus.CROSSHAIR) return;
            if (client.options.getCameraType().isFirstPerson() == false) return;
            if (client.player.getMainHandItem().getItem() != ConjuringItems.SOUL_ALLOY_SWORD.get()) return;
            if (client.player.getAttackStrengthScale(0.0F) < 1.0F) return;
            if (!(client.crosshairPickEntity instanceof LivingEntity target) || !target.isAlive()) return;

            // Vanilla already draws the full indicator when the attack delay is above 5 ticks;
            // a Soul Alloy Sword with Haste can drop below that, but the original mod still shows it.
            if (client.player.getCurrentItemAttackStrengthDelay() > 5.0F) return;

            int x = graphics.guiWidth() / 2 - 8;
            int y = graphics.guiHeight() / 2 - 7 + 16;
            graphics.blitSprite(GuiPipeline.CROSSHAIR,
                    Identifier.withDefaultNamespace("hud/crosshair_attack_indicator_full"), x, y, 16, 16);
        });
    }

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (!SoulAlloyToolAbilities.canAoeDig(client.player)) return;
        if (!(client.player.getMainHandItem().getItem() instanceof SoulAlloyTool tool)) return;

        BlockState targetedState = event.getBlockState();
        List<OutlineTarget> outlines = new ArrayList<>();
        for (BlockPos pos : SoulAlloyToolAbilities.getBlocksToDig(client.player, tool.getAoeToolOverridePredicate())) {
            BlockState blockState = event.getLevel().getBlockState(pos);
            if (!blockState.isAir()) {
                VoxelShape shape = blockState.getShape(event.getLevel(), pos, event.getCollisionContext());
                outlines.add(new OutlineTarget(pos.immutable(), shape));
            }
        }

        if (outlines.isEmpty()) return;

        event.addCustomRenderer((renderState, submitNodeCollector, poseStack, levelRenderState) -> {
            Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
            float lineWidth = Minecraft.getInstance().gameRenderer.gameRenderState().windowRenderState.appropriateLineWidth;
            int color = ARGB.colorFromFloat(0.4F, 0.0F, 0.0F, 0.0F);
            for (OutlineTarget outline : outlines) {
                BlockPos pos = outline.pos();
                poseStack.pushPose();
                poseStack.translate(pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z);
                submitNodeCollector.submitShapeOutline(poseStack, outline.shape(), RenderTypes.lines(), color, lineWidth, false);
                poseStack.popPose();
            }
            return false;
        });
    }

    private record OutlineTarget(BlockPos pos, VoxelShape shape) {}

    public record HasSoulProperty() implements ConditionalItemModelProperty {
        public static final MapCodec<HasSoulProperty> MAP_CODEC = MapCodec.unit(new HasSoulProperty());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return Data.has(stack, "Entity");
        }

        @Override
        public MapCodec<HasSoulProperty> type() {
            return MAP_CODEC;
        }
    }

    public record IsSandwichProperty() implements ConditionalItemModelProperty {
        public static final MapCodec<IsSandwichProperty> MAP_CODEC = MapCodec.unit(new IsSandwichProperty());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return Data.getBoolean(stack, "Sandwich");
        }

        @Override
        public MapCodec<IsSandwichProperty> type() {
            return MAP_CODEC;
        }
    }

    public record IsBrinsaProperty() implements ConditionalItemModelProperty {
        public static final MapCodec<IsBrinsaProperty> MAP_CODEC = MapCodec.unit(new IsBrinsaProperty());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return Data.has(stack, "Brinsa");
        }

        @Override
        public MapCodec<IsBrinsaProperty> type() {
            return MAP_CODEC;
        }
    }
}
