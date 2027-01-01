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
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Conjuring.MOD_ID, value = Dist.CLIENT)
public final class ConjuringClient {

    public static final String KEY_CATEGORY = "key.category.conjuring_resummoned.main";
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
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ConjuringItems.CONJURING_FOCUS.get(), Conjuring.id("has_soul"),
                    (stack, level, entity, seed) -> Data.has(stack, "Entity") ? 1.0F : 0.0F);
            ItemProperties.register(ConjuringItems.STABILIZED_CONJURING_FOCUS.get(), Conjuring.id("has_soul"),
                    (stack, level, entity, seed) -> Data.has(stack, "Entity") ? 1.0F : 0.0F);
            ItemProperties.register(ConjuringItems.ENCHIRIDION.get(), Conjuring.id("is_sandwich"),
                    (stack, level, entity, seed) -> Data.getBoolean(stack, "Sandwich") ? 1.0F : 0.0F);
            ItemProperties.register(ConjuringItems.PIZZA.get(), Conjuring.id("is_brinsa"),
                    (stack, level, entity, seed) -> Data.has(stack, "Brinsa") ? 1.0F : 0.0F);
        });
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Conjuring.CONJURER_MENU_TYPE.get(), ConjurerScreen::new);
        event.register(Conjuring.SOULFIRE_FORGE_MENU_TYPE.get(), SoulfireForgeScreen::new);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        KeyMapping mapping = new KeyMapping("key.conjuring.toggle_tool_mode", GLFW.GLFW_KEY_LEFT_ALT, KEY_CATEGORY);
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
            PacketDistributor.sendToServer(ChangeToolModePacket.create());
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
            graphics.blitSprite(ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_full"), x, y, 16, 16);
        });
    }

    @SubscribeEvent
    public static void onRenderBlockHighlight(RenderHighlightEvent.Block event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        if (!SoulAlloyToolAbilities.canAoeDig(client.player)) return;
        if (!(client.player.getMainHandItem().getItem() instanceof SoulAlloyTool tool)) return;
        Level level = client.level;
        if (level == null) return;

        List<OutlineTarget> outlines = new ArrayList<>();
        for (BlockPos pos : SoulAlloyToolAbilities.getBlocksToDig(client.player, tool.getAoeToolOverridePredicate())) {
            BlockState blockState = level.getBlockState(pos);
            if (!blockState.isAir()) {
                VoxelShape shape = blockState.getShape(level, pos, CollisionContext.of(client.player));
                outlines.add(new OutlineTarget(pos.immutable(), shape));
            }
        }

        if (outlines.isEmpty()) return;

        Vec3 cameraPos = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        VertexConsumer consumer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        for (OutlineTarget outline : outlines) {
            BlockPos pos = outline.pos();
            for (AABB box : outline.shape().toAabbs()) {
                LevelRenderer.renderLineBox(poseStack, consumer,
                        box.minX + pos.getX() - cameraPos.x, box.minY + pos.getY() - cameraPos.y, box.minZ + pos.getZ() - cameraPos.z,
                        box.maxX + pos.getX() - cameraPos.x, box.maxY + pos.getY() - cameraPos.y, box.maxZ + pos.getZ() - cameraPos.z,
                        0.0F, 0.0F, 0.0F, 0.4F);
            }
        }
    }

    private record OutlineTarget(BlockPos pos, VoxelShape shape) {}
}
