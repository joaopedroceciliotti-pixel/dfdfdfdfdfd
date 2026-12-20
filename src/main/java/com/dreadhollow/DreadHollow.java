package com.dreadhollow;

import com.dreadhollow.network.ModNetwork;
import com.dreadhollow.registry.ModBlocks;
import com.dreadhollow.registry.ModEntities;
import com.dreadhollow.registry.ModItems;
import com.dreadhollow.registry.ModSounds;
import com.dreadhollow.registry.ModTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(DreadHollow.MODID)
public class DreadHollow {
    public static final String MODID = "dreadhollow";

    public DreadHollow() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModTabs.TABS.register(bus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DreadConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, DreadClientConfig.SPEC);

        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
