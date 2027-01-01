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
import com.mojang.serialization.MapCodec;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.ShapeRenderer;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Conjuring.MOD_ID, value = Dist.CLIENT)
public final class ConjuringClient {

    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Conjuring.id("main"));
    public static @Nullable KeyMapping TOGGLE_TOOL_MODE;

    private ConjuringClient() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ConjuringBlocks.Entities.CONJURER.get(), ConjurerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConjuringBlocks.Entities.BLACKSTONE_PEDESTAL.get(), BlackstonePedestalBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConjuringBlocks.Entities.SOUL_FUNNEL.get(), SoulFunnelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConjuringBlocks.Entities.SOUL_WEAVER.get(), SoulWeaverBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConjuringBlocks.Entities.GEM_TINKERER.get(), GemTinkererBlockEntityRenderer::new);

        event.registerEntityRenderer(Conjuring.SOUL_PROJECTILE.get(), SoulEntityRenderer::new);
        event.registerEntityRenderer(Conjuring.SOUL_DIGGER.get(), SoulEntityRenderer::new);
        event.registerEntityRenderer(Conjuring.SOUL_FELLER.get(), SoulEntityRenderer::new);
        event.registerEntityRenderer(Conjuring.SOUL_MAGNET.get(), SoulEntityRenderer::new);
        event.registerEntityRenderer(Conjuring.SOUL_HARVESTER.get(), SoulEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerConditionalProperties(RegisterConditionalItemModelPropertyEvent event) {
        event.register(Conjuring.id("has_soul"), HasSoulProperty.MAP_CODEC);
        event.register(Conjuring.id("is_sandwich"), IsSandwichProperty.MAP_CODEC);
        event.register(Conjuring.id("is_brinsa"), IsBrinsaProperty.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Conjuring.CONJURER_MENU_TYPE.get(), ConjurerScreen::new);
        event.register(Conjuring.SOULFIRE_FORGE_MENU_TYPE.get(), SoulfireForgeScreen::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        KeyMapping mapping = new KeyMapping("key.conjuring.toggle_tool_mode", GLFW.GLFW_KEY_LEFT_ALT, CATEGORY);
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
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.wrapLayer(VanillaGuiLayers.CROSSHAIR, original -> (graphics, deltaTracker) -> {
            original.render(graphics, deltaTracker);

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
            graphics.blitSprite(RenderPipelines.CROSSHAIR,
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

        event.addCustomRenderer((renderState, bufferSource, poseStack, translucentPass, levelRenderState) -> {
            if (!translucentPass) {
                Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
                float lineWidth = Minecraft.getInstance().gameRenderer.getGameRenderState().windowRenderState.appropriateLineWidth;
                var buffer = bufferSource.getBuffer(RenderTypes.lines());
                int color = ARGB.colorFromFloat(0.4F, 0.0F, 0.0F, 0.0F);
                for (OutlineTarget outline : outlines) {
                    BlockPos pos = outline.pos();
                    ShapeRenderer.renderShape(poseStack, buffer, outline.shape(),
                            pos.getX() - cameraPos.x, pos.getY() - cameraPos.y, pos.getZ() - cameraPos.z,
                            color, lineWidth);
                }
                bufferSource.endLastBatch();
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
