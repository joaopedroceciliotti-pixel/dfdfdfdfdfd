package com.dreadhollow.client;

import net.minecraft.util.Mth;

/** Estado de sanidade no cliente. Sem imports de classes so-cliente: seguro de carregar em qualquer lado. */
public final class ClientSanity {
    public static float sanity = 100.0F;
    public static float displayed = 100.0F;
    public static float previous = 100.0F;
    public static int scareTicks = 0;
    public static int scareMax = 1;
    public static boolean scareSoundPending = false;

    private ClientSanity() {}

    public static void setSanity(float value) {
        sanity = Mth.clamp(value, 0.0F, 100.0F);
    }

    public static void startScare(int ticks) {
        scareTicks = ticks;
        scareMax = Math.max(1, ticks);
        scareSoundPending = true;
    }

    public static void tick() {
        previous = displayed;
        displayed += (sanity - displayed) * 0.12F;
        if (scareTicks > 0) {
            scareTicks--;
        }
    }

    public static float smooth(float partialTick) {
        return Mth.lerp(partialTick, previous, displayed);
    }

    public static void reset() {
        sanity = displayed = previous = 100.0F;
        scareTicks = 0;
        scareSoundPending = false;
    }
}
