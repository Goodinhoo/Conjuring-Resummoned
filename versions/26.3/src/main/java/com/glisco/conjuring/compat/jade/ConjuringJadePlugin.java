package com.glisco.conjuring.compat.jade;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.conjurer.ConjurerBlock;
import com.glisco.conjuring.blocks.gem_tinkerer.GemTinkererBlock;
import com.glisco.conjuring.blocks.soul_weaver.SoulWeaverBlock;
import com.glisco.conjuring.blocks.soulfire_forge.SoulfireForgeBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(Conjuring.MOD_ID)
public class ConjuringJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ConjuringMachineDataProvider.INSTANCE, SoulfireForgeBlock.class);
        registration.registerBlockDataProvider(ConjuringMachineDataProvider.INSTANCE, ConjurerBlock.class);
        registration.registerBlockDataProvider(ConjuringMachineDataProvider.INSTANCE, SoulWeaverBlock.class);
        registration.registerBlockDataProvider(ConjuringMachineDataProvider.INSTANCE, GemTinkererBlock.class);
        registration.registerBlockDataProvider(ConjuringMachineDataProvider.INSTANCE, com.glisco.conjuring.blocks.SoulFunnelBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ConjuringMachineProvider.INSTANCE, SoulfireForgeBlock.class);
        registration.registerBlockComponent(ConjuringMachineProvider.INSTANCE, ConjurerBlock.class);
        registration.registerBlockComponent(ConjuringMachineProvider.INSTANCE, SoulWeaverBlock.class);
        registration.registerBlockComponent(ConjuringMachineProvider.INSTANCE, GemTinkererBlock.class);
        registration.registerBlockComponent(ConjuringMachineProvider.INSTANCE, com.glisco.conjuring.blocks.SoulFunnelBlock.class);
    }
}
