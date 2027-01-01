package com.glisco.conjuring.blocks.conjurer;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.ConjuringFocus;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.shim.Data;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.SpawnData;

import java.util.Optional;

public class ConjurerHelper {

    public static void updateConjurerProperties(ConjurerBlockEntity conjurer) {
        int requiredPlayerRange = 16;
        int spawnCount = 4;
        int maxSpawnDelay = 800;
        int maxNearbyEntities = 6;

        ItemStack focus = conjurer.getItem(0);
        ItemStack hasteCharms = conjurer.getItem(1);
        ItemStack abundanceCharms = conjurer.getItem(2);
        ItemStack scopeCharms = conjurer.getItem(3);
        ItemStack ignoranceCharms = conjurer.getItem(4);

        if (focus.getItem() instanceof ConjuringFocus) {
            SpawnData entry = new SpawnData(Data.getCompound(focus, "Entity"), Optional.empty(), Optional.empty());

            conjurer.getLogic().setEntry(entry);
            conjurer.getLogic().setSpawnData(conjurer.getLevel(), conjurer.getBlockPos(), entry);
            conjurer.setActive(true);

            conjurer.setRequiresPlayer(focus.getItem() != ConjuringItems.STABILIZED_CONJURING_FOCUS.get());

        } else {
            conjurer.setActive(false);
            conjurer.setRequiresPlayer(true);
            return;
        }

        if (hasteCharms.getItem() == ConjuringItems.HASTE_CHARM.get()) {
            maxSpawnDelay = Math.max(10, Math.round(800 - hasteCharms.getCount() * Conjuring.CONFIG.conjurer_config.haste_multiplier()));
        }

        if (abundanceCharms.getItem() == ConjuringItems.ABUNDANCE_CHARM.get()) {
            spawnCount = 4 + abundanceCharms.getCount() * Conjuring.CONFIG.conjurer_config.abundance_multiplier();
        }

        if (scopeCharms.getItem() == ConjuringItems.SCOPE_CHARM.get()) {
            requiredPlayerRange = 16 + scopeCharms.getCount() * Conjuring.CONFIG.conjurer_config.scope_multiplier();
        }

        if (ignoranceCharms.getItem() == ConjuringItems.IGNORANCE_CHARM.get()) {
            maxNearbyEntities = 6 + ignoranceCharms.getCount() * Conjuring.CONFIG.conjurer_config.ignorance_multiplier();
        }

        conjurer.getLogic().setRequiredPlayerRange(requiredPlayerRange);
        conjurer.getLogic().setMaxNearbyEntities(maxNearbyEntities);
        conjurer.getLogic().setMaxSpawnDelay(maxSpawnDelay);
        conjurer.getLogic().setMinSpawnDelay(maxSpawnDelay / 4);
        conjurer.getLogic().setSpawnCount(spawnCount);
        conjurer.getLogic().updateSpawns(conjurer.getLevel(), conjurer.getBlockPos());
    }
}
