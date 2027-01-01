package com.glisco.conjuring.compat.jade;

import com.glisco.conjuring.Conjuring;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum ConjuringMachineProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = Conjuring.id("machine_status");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();

        if (data.contains(ConjuringMachineDataProvider.ACTIVE)) {
            tooltip.add(Component.translatable(data.getBooleanOr(ConjuringMachineDataProvider.ACTIVE, false)
                    ? "jade.conjuring_resummoned.status.active"
                    : "jade.conjuring_resummoned.status.inactive"));
        }

        if (data.contains(ConjuringMachineDataProvider.RUNNING)) {
            boolean running = data.getBooleanOr(ConjuringMachineDataProvider.RUNNING, false);
            tooltip.add(Component.translatable(running
                    ? "jade.conjuring_resummoned.status.running"
                    : "jade.conjuring_resummoned.status.idle"));

            if (running && data.contains(ConjuringMachineDataProvider.PROGRESS)) {
                tooltip.add(Component.translatable("jade.conjuring_resummoned.progress",
                        data.getIntOr(ConjuringMachineDataProvider.PROGRESS, 0)));
            }
        }

        if (data.contains(ConjuringMachineDataProvider.LIT)) {
            tooltip.add(Component.translatable(data.getBooleanOr(ConjuringMachineDataProvider.LIT, false)
                    ? "jade.conjuring_resummoned.status.lit"
                    : "jade.conjuring_resummoned.status.unlit"));
        }

        if (data.contains(ConjuringMachineDataProvider.PEDESTALS)) {
            tooltip.add(Component.translatable("jade.conjuring_resummoned.pedestals",
                    data.getIntOr(ConjuringMachineDataProvider.PEDESTALS, 0)));
        }

        if (data.contains(ConjuringMachineDataProvider.COOLDOWN)
                && data.getBooleanOr(ConjuringMachineDataProvider.COOLDOWN, false)) {
            tooltip.add(Component.translatable("jade.conjuring_resummoned.status.cooldown"));
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
