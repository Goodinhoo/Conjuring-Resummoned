package com.glisco.conjuring.blocks;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

public interface RitualCore {

    boolean linkPedestal(BlockPos pedestal);

    boolean removePedestal(BlockPos pedestal, boolean pedestalActive);

    List<BlockPos> getPedestalPositions();

    boolean tryStartRitual(Player player);

    default void savePedestals(ValueOutput output, List<BlockPos> pedestals) {
        var list = output.list("Pedestals", Codec.INT.listOf());
        for (BlockPos p : pedestals) {
            list.add(List.of(p.getX(), p.getY(), p.getZ()));
        }
    }

    default void loadPedestals(ValueInput input, List<BlockPos> pedestals) {
        var list = input.listOrEmpty("Pedestals", Codec.INT.listOf());
        pedestals.clear();
        for (List<Integer> intPos : list) {
            if (intPos.size() < 3) continue;
            pedestals.add(new BlockPos(intPos.get(0), intPos.get(1), intPos.get(2)));
        }
    }
}
