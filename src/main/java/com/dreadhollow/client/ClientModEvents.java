package com.dreadhollow.client;

import com.dreadhollow.DreadHollow;
import com.dreadhollow.entity.StalkerEntity;
import com.dreadhollow.entity.WatcherEntity;
import com.dreadhollow.registry.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registros so-cliente no barramento do mod. */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(HorrorRenderer.LAYER,
                () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 64));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModEntities.STALKER.get(),
                ctx -> new HorrorRenderer<StalkerEntity>(ctx, "stalker", 1.32F, 0.4F));
        e.registerEntityRenderer(ModEntities.WATCHER.get(),
                ctx -> new HorrorRenderer<WatcherEntity>(ctx, "watcher", 1.15F, 0.0F));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("dread_vignette", SanityOverlay.VIGNETTE_OVERLAY);
        e.registerAboveAll("dread_hud", SanityOverlay.HUD_OVERLAY);
    }
}
