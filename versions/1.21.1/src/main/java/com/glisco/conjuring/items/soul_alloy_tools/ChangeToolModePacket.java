package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ChangeToolModePacket implements CustomPacketPayload {

    public static final ResourceLocation ID = Conjuring.id("toggle_tool_mode");
    public static final Type<ChangeToolModePacket> TYPE = new Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeToolModePacket> CODEC = StreamCodec.unit(new ChangeToolModePacket());

    private static final ChangeToolModePacket INSTANCE = new ChangeToolModePacket();

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void onPacket(ChangeToolModePacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!player.isShiftKeyDown()) return;
            if (!(player.getMainHandItem().getItem() instanceof SoulAlloyTool)) return;

            SoulAlloyTool.toggleEnabledState(player.getMainHandItem());
            boolean enabled = SoulAlloyTool.isSecondaryEnabled(player.getMainHandItem());
            SoundEvent sound = enabled ? SoundEvents.RESPAWN_ANCHOR_SET_SPAWN : SoundEvents.RESPAWN_ANCHOR_DEPLETE.value();
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.5f + player.getRandom().nextFloat() * 0.5f);
        });
    }

    public static ChangeToolModePacket create() {
        return INSTANCE;
    }
}
