package com.dreadhollow;

import com.dreadhollow.entity.StalkerEntity;
import com.dreadhollow.entity.WatcherEntity;
import com.dreadhollow.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registros comuns (cliente e servidor) no barramento do mod. */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.STALKER.get(), StalkerEntity.createAttributes().build());
        e.put(ModEntities.WATCHER.get(), WatcherEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawnPlacements(SpawnPlacementRegisterEvent e) {
        e.register(ModEntities.STALKER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, StalkerEntity::checkSpawnRules,
                SpawnPlacementRegisterEvent.Operation.OR);
    }
}
