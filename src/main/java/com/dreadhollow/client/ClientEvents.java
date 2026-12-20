package com.dreadhollow.client;

import com.dreadhollow.DreadClientConfig;
import com.dreadhollow.DreadHollow;
import com.dreadhollow.registry.ModSounds;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Eventos do cliente: batimentos, susto sonoro, neblina, cor do ceu e tremor de camera. */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static int heartbeatTimer = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) {
            return;
        }
        ClientSanity.tick();
        if (mc.player == null) {
            return;
        }

        if (ClientSanity.scareSoundPending) {
            ClientSanity.scareSoundPending = false;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.JUMPSCARE.get(), 1.0F, 1.0F));
        }

        float s = ClientSanity.displayed;
        if (DreadClientConfig.HEARTBEAT.get() && s < 45.0F && !mc.player.isCreative() && --heartbeatTimer <= 0) {
            float t = Mth.clamp(s / 45.0F, 0.0F, 1.0F);
            heartbeatTimer = (int) Mth.lerp(t, 16.0F, 55.0F);
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, 0.7F + (1.0F - t) * 0.3F, 0.9F));
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientSanity.reset();
        heartbeatTimer = 0;
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog e) {
        if (!DreadClientConfig.FOG.get() || e.getType() != FogType.NONE) {
            return;
        }
        float s = ClientSanity.displayed;
        if (s >= 70.0F) {
            return;
        }
        float f = Mth.clamp((70.0F - s) / 70.0F, 0.0F, 1.0F);
        f = f * f * (3.0F - 2.0F * f);
        e.setFarPlaneDistance(Mth.lerp(f, e.getFarPlaneDistance(), 18.0F));
        e.setNearPlaneDistance(Mth.lerp(f, e.getNearPlaneDistance(), 0.0F));
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        float s = ClientSanity.displayed;
        if (!DreadClientConfig.FOG.get() || s >= 70.0F) {
            return;
        }
        float f = Mth.clamp((70.0F - s) / 70.0F, 0.0F, 1.0F);
        e.setRed(e.getRed() * (1.0F - 0.65F * f) + 0.02F * f);
        e.setGreen(e.getGreen() * (1.0F - 0.80F * f));
        e.setBlue(e.getBlue() * (1.0F - 0.75F * f));
    }

    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
        if (!DreadClientConfig.CAMERA_SHAKE.get()) {
            return;
        }
        boolean calm = DreadClientConfig.REDUCE_FLASHING.get();
        float s = ClientSanity.displayed;
        float t = Util.getMillis() / 1000.0F;

        if (s < 30.0F) {
            float a = (30.0F - s) / 30.0F * (calm ? 0.3F : 0.8F);
            e.setRoll(e.getRoll() + Mth.sin(t * 3.1F) * a * 1.4F);
            e.setPitch(e.getPitch() + Mth.sin(t * 5.3F + 1.0F) * a * 0.5F);
        }
        if (ClientSanity.scareTicks > 0) {
            float life = (float) ClientSanity.scareTicks / ClientSanity.scareMax;
            float amp = life * (calm ? 1.0F : 6.0F);
            e.setRoll(e.getRoll() + (float) (Math.random() - 0.5D) * amp);
            e.setPitch(e.getPitch() + (float) (Math.random() - 0.5D) * amp * 0.6F);
            e.setYaw(e.getYaw() + (float) (Math.random() - 0.5D) * amp * 0.6F);
        }
    }
}
