package com.glisco.conjuring.compat.jade;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.SoulFunnelBlockEntity;
import com.glisco.conjuring.blocks.conjurer.ConjurerBlockEntity;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlockEntity;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverBlockEntity;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public enum ConjuringMachineDataProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final String ACTIVE = "conjuring_active";
    public static final String RUNNING = "conjuring_running";
    public static final String PROGRESS = "conjuring_progress";
    public static final String LIT = "conjuring_lit";
    public static final String PEDESTALS = "conjuring_pedestals";
    public static final String COOLDOWN = "conjuring_cooldown";

    private static final ResourceLocation UID = Conjuring.id("machine_status");

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        switch (accessor.getBlockEntity()) {
            case SoulfireForgeBlockEntity forge -> {
                data.putBoolean(RUNNING, forge.isRunning());
                data.putInt(PROGRESS, forge.isRunning() ? Math.round(forge.getProgress() / 32.0F * 100.0F) : 0);
            }
            case ConjurerBlockEntity conjurer -> data.putBoolean(ACTIVE, conjurer.isActive());
            case GemTinkererBlockEntity tinkerer -> data.putBoolean(RUNNING, tinkerer.isRunning());
            case SoulWeaverBlockEntity weaver -> {
                data.putBoolean(RUNNING, weaver.isRunning());
                data.putBoolean(LIT, weaver.isLit());
                data.putInt(PEDESTALS, weaver.getPedestalPositions().size());
            }
            case SoulFunnelBlockEntity funnel -> {
                data.putBoolean(RUNNING, funnel.isRitualRunning());
                data.putBoolean(COOLDOWN, funnel.onCooldown());
                data.putInt(PEDESTALS, funnel.getPedestalPositions().size());
            }
            default -> {
            }
        }
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
