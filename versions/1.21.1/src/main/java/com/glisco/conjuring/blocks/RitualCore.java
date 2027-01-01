package com.glisco.conjuring.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public interface RitualCore {

    boolean linkPedestal(BlockPos pedestal);

    boolean removePedestal(BlockPos pedestal, boolean pedestalActive);

    List<BlockPos> getPedestalPositions();

    boolean tryStartRitual(Player player);

    default void savePedestals(CompoundTag tag, List<BlockPos> pedestals) {
        ListTag list = new ListTag();
        for (BlockPos p : pedestals) {
            list.add(new IntArrayTag(new int[]{p.getX(), p.getY(), p.getZ()}));
        }
        tag.put("Pedestals", list);
    }

    default void loadPedestals(CompoundTag tag, List<BlockPos> pedestals) {
        pedestals.clear();
        ListTag list = tag.getList("Pedestals", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size(); i++) {
            int[] intPos = list.getIntArray(i);
            if (intPos.length < 3) continue;
            pedestals.add(new BlockPos(intPos[0], intPos[1], intPos[2]));
        }
    }
}
