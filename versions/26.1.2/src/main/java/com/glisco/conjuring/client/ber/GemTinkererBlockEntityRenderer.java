package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlockEntity;
import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class GemTinkererBlockEntityRenderer implements BlockEntityRenderer<GemTinkererBlockEntity, GemTinkererBlockEntityRenderer.State> {

    public static final SpriteId MODEL_TEXTURE = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Conjuring.id("block/gem_tinkerer"));

    private static final ModelPart columnModel;
    private static final ModelPart mainModel;

    static {
        columnModel = new ModelPart(List.of(
                new ModelPart.Cube(0, 0, 0, 0, 0, 2, 6, 2, 0, 0, 0, false, 32, 32, EnumSet.allOf(Direction.class))
        ), Map.of());

        mainModel = new ModelPart(List.of(
                new ModelPart.Cube(8, 0, 0, 0, 0, 4, 12, 4, 0, 0, 0, false, 32, 32, EnumSet.allOf(Direction.class))
        ), Map.of());
    }

    private static final double twoPi = Math.PI * 2;

    private final SpriteGetter sprites;
    private final ItemModelResolver itemModelResolver;

    public GemTinkererBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GemTinkererBlockEntity blockEntity, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.scalar = blockEntity.getScalar();
        state.particles = blockEntity.particles();

        NonNullList<ItemStack> inventory = blockEntity.getInventory();
        for (int i = 0; i < state.items.length; i++) {
            ItemStack stack = i < inventory.size() ? inventory.get(i) : ItemStack.EMPTY;
            this.itemModelResolver.updateForTopItem(state.items[i], stack, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        double scalar = state.scalar;
        ClientLevel world = Minecraft.getInstance().level;
        final boolean particles = state.particles;

        RenderType modelRenderType = MODEL_TEXTURE.renderType(RenderTypes::entitySolid);
        TextureAtlasSprite sprite = this.sprites.get(MODEL_TEXTURE);
        int light = state.lightCoords;
        int overlay = OverlayTexture.NO_OVERLAY;

        float itemRotation = (float) (System.currentTimeMillis() / 30d % 360);
        final float scaledRotation = (float) (itemRotation + Math.pow(scalar * 2, 1.5));

        // ---

        poseStack.pushPose();

        poseStack.translate(0.375, 0.2 + getHeight(scalar, 0) * 0.25, 0.375);
        submitNodeCollector.submitModelPart(mainModel, poseStack, modelRenderType, light, overlay, sprite);

        poseStack.translate(0.125, 0.85, 0.125);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(itemRotation));
        state.items[0].submit(poseStack, submitNodeCollector, light, overlay, 0);

        if (particles && world != null) {
            ClientParticles.setParticleCount(20);
            ClientParticles.spawnWithOffsetFromBlock(net.minecraft.core.particles.ParticleTypes.LAVA, world, state.blockPos, new Vec3(0.5, 1.05 + getHeight(scalar, 0), 0.5), 0.15);
        }

        ClientParticles.setParticleCount(5);
        ClientParticles.persist();

        poseStack.popPose();

        // ---

        submitColumn(state, poseStack, submitNodeCollector, modelRenderType, sprite, light, overlay, scaledRotation, world, particles,
                0.1, 0.5 + getHeight(scalar, 0.5 * twoPi), 0.45, 0.5 * twoPi, 1, 0.1, 0.45);

        // ---

        submitColumn(state, poseStack, submitNodeCollector, modelRenderType, sprite, light, overlay, scaledRotation, world, particles,
                0.45, 0.5 + getHeight(scalar, 1.5 * twoPi), 0.1, 1.5 * twoPi, 2, 0.45, 0.1);

        // ---

        submitColumn(state, poseStack, submitNodeCollector, modelRenderType, sprite, light, overlay, scaledRotation, world, particles,
                0.45, 0.5 + getHeight(scalar, twoPi), 0.8, twoPi, 3, 0.45, 0.8);

        // ---

        submitColumn(state, poseStack, submitNodeCollector, modelRenderType, sprite, light, overlay, scaledRotation, world, particles,
                0.8, 0.5 + getHeight(scalar, 0), 0.45, 0, 4, 0.8, 0.45);

        ClientParticles.reset();
    }

    private void submitColumn(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, RenderType modelRenderType,
                              TextureAtlasSprite sprite, int light, int overlay, float scaledRotation, @Nullable ClientLevel world,
                              boolean particles, double x, double y, double z, double offset, int itemIndex,
                              double particleX, double particleZ) {
        poseStack.pushPose();

        poseStack.translate(x, y, z);
        submitNodeCollector.submitModelPart(columnModel, poseStack, modelRenderType, light, overlay, sprite);

        poseStack.translate(0.0625, 0.425, 0.0625);
        poseStack.scale(0.25f, 0.25f, 0.25f);
        poseStack.mulPose(Axis.YP.rotationDegrees(scaledRotation));
        state.items[itemIndex].submit(poseStack, submitNodeCollector, light, overlay, 0);

        if (particles && world != null && !state.items[itemIndex].isEmpty()) {
            ClientParticles.spawnWithOffsetFromBlock(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, world, state.blockPos,
                    new Vec3(particleX + 0.0625, 1 + getHeight(state.scalar, offset), particleZ + 0.0625), 0.1);
        }

        poseStack.popPose();
    }

    private static double getHeight(double scalar, double offset) {
        return Math.sin((System.currentTimeMillis() / 800d + offset * twoPi) % (twoPi)) * 0.01 * scalar;
    }

    public static class State extends BlockEntityRenderState {
        public final ItemStackRenderState[] items = {
                new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState(),
                new ItemStackRenderState(), new ItemStackRenderState()
        };
        public double scalar = 800;
        public boolean particles;
    }
}
