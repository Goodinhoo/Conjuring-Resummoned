package com.glisco.conjuring.client.ber;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlockEntity;
import com.glisco.conjuring.shim.ClientParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

public class GemTinkererBlockEntityRenderer implements BlockEntityRenderer<GemTinkererBlockEntity> {

    public static final ResourceLocation MODEL_TEXTURE = Conjuring.id("textures/block/gem_tinkerer.png");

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

    private final ItemRenderer itemRenderer;

    public GemTinkererBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(GemTinkererBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        double scalar = blockEntity.getScalar();
        boolean particles = blockEntity.particles();
        ClientLevel world = Minecraft.getInstance().level;
        BlockPos blockPos = blockEntity.getBlockPos();
        NonNullList<ItemStack> inventory = blockEntity.getInventory();

        int light = packedLight;
        int overlay = OverlayTexture.NO_OVERLAY;

        float itemRotation = (float) (System.currentTimeMillis() / 30d % 360);
        final float scaledRotation = (float) (itemRotation + Math.pow(scalar * 2, 1.5));

        // ---

        poseStack.pushPose();

        poseStack.translate(0.375, 0.2 + getHeight(scalar, 0) * 0.25, 0.375);
        renderModel(mainModel, poseStack, bufferSource, light, overlay);

        poseStack.translate(0.125, 0.85, 0.125);
        poseStack.scale(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.YP.rotationDegrees(itemRotation));
        renderItem(inventory, 0, poseStack, bufferSource, light, overlay, world);

        if (particles && world != null) {
            ClientParticles.setParticleCount(20);
            ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.LAVA, world, blockPos, new Vec3(0.5, 1.05 + getHeight(scalar, 0), 0.5), 0.15);
        }

        ClientParticles.setParticleCount(5);
        ClientParticles.persist();

        poseStack.popPose();

        // ---

        renderColumn(blockEntity, inventory, poseStack, bufferSource, light, overlay, scaledRotation, world, particles,
                0.1, 0.5 + getHeight(scalar, 0.5 * twoPi), 0.45, 0.5 * twoPi, 1, 0.1, 0.45);

        // ---

        renderColumn(blockEntity, inventory, poseStack, bufferSource, light, overlay, scaledRotation, world, particles,
                0.45, 0.5 + getHeight(scalar, 1.5 * twoPi), 0.1, 1.5 * twoPi, 2, 0.45, 0.1);

        // ---

        renderColumn(blockEntity, inventory, poseStack, bufferSource, light, overlay, scaledRotation, world, particles,
                0.45, 0.5 + getHeight(scalar, twoPi), 0.8, twoPi, 3, 0.45, 0.8);

        // ---

        renderColumn(blockEntity, inventory, poseStack, bufferSource, light, overlay, scaledRotation, world, particles,
                0.8, 0.5 + getHeight(scalar, 0), 0.45, 0, 4, 0.8, 0.45);

        ClientParticles.reset();
    }

    private static void renderModel(ModelPart model, PoseStack poseStack, MultiBufferSource bufferSource, int light, int overlay) {
        model.render(poseStack, bufferSource.getBuffer(RenderType.entitySolid(MODEL_TEXTURE)), light, overlay);
    }

    private void renderItem(NonNullList<ItemStack> inventory, int index, PoseStack poseStack, MultiBufferSource bufferSource,
                            int light, int overlay, @Nullable ClientLevel world) {
        if (index >= inventory.size()) return;
        ItemStack stack = inventory.get(index);
        if (stack.isEmpty()) return;
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, poseStack, bufferSource, world, index);
    }

    private void renderColumn(GemTinkererBlockEntity blockEntity, NonNullList<ItemStack> inventory, PoseStack poseStack,
                              MultiBufferSource bufferSource, int light, int overlay, float scaledRotation,
                              @Nullable ClientLevel world, boolean particles,
                              double x, double y, double z, double offset, int itemIndex,
                              double particleX, double particleZ) {
        poseStack.pushPose();

        poseStack.translate(x, y, z);
        renderModel(columnModel, poseStack, bufferSource, light, overlay);

        poseStack.translate(0.0625, 0.425, 0.0625);
        poseStack.scale(0.25f, 0.25f, 0.25f);
        poseStack.mulPose(Axis.YP.rotationDegrees(scaledRotation));
        renderItem(inventory, itemIndex, poseStack, bufferSource, light, overlay, world);

        boolean hasItem = itemIndex < inventory.size() && !inventory.get(itemIndex).isEmpty();
        if (particles && world != null && hasItem) {
            ClientParticles.spawnWithOffsetFromBlock(ParticleTypes.SOUL_FIRE_FLAME, world, blockEntity.getBlockPos(),
                    new Vec3(particleX + 0.0625, 1 + getHeight(blockEntity.getScalar(), offset), particleZ + 0.0625), 0.1);
        }

        poseStack.popPose();
    }

    private static double getHeight(double scalar, double offset) {
        return Math.sin((System.currentTimeMillis() / 800d + offset * twoPi) % (twoPi)) * 0.01 * scalar;
    }
}
