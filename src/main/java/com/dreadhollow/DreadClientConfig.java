package com.dreadhollow;

import net.minecraftforge.common.ForgeConfigSpec;

/** Configuracao so do cliente (config/dreadhollow-client.toml). Inclui opcoes de acessibilidade. */
public class DreadClientConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue SHOW_HUD;
    public static final ForgeConfigSpec.BooleanValue FOG;
    public static final ForgeConfigSpec.BooleanValue CAMERA_SHAKE;
    public static final ForgeConfigSpec.BooleanValue HEARTBEAT;
    public static final ForgeConfigSpec.BooleanValue REDUCE_FLASHING;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Dread Hollow - opcoes do cliente").push("client");

        SHOW_HUD = b.comment("Mostra o olho/barra de sanidade.").define("showHud", true);
        FOG = b.comment("Neblina que fecha conforme a sanidade cai.").define("fog", true);
        CAMERA_SHAKE = b.comment("Tremor de camera com sanidade baixa.").define("cameraShake", true);
        HEARTBEAT = b.comment("Batimentos cardiacos com sanidade baixa.").define("heartbeat", true);
        REDUCE_FLASHING = b.comment("Acessibilidade: remove o clarao branco e reduz o tremor/piscar do susto.")
                .define("reduceFlashing", false);

        b.pop();
        SPEC = b.build();
    }
}
