package com.dreadhollow;

import net.minecraftforge.common.ForgeConfigSpec;

/** Configuracao do servidor/mundo (config/dreadhollow-common.toml). */
public class DreadConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue SANITY_ENABLED;
    public static final ForgeConfigSpec.DoubleValue DRAIN_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue HALLUCINATIONS;
    public static final ForgeConfigSpec.BooleanValue JUMPSCARES;
    public static final ForgeConfigSpec.BooleanValue STALKER_NATURAL_SPAWN;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Dread Hollow - configuracao principal").push("general");

        SANITY_ENABLED = b.comment("Liga o sistema de sanidade.")
                .define("sanityEnabled", true);
        DRAIN_MULTIPLIER = b.comment("Multiplicador da perda de sanidade (0.1 = bem leve, 3.0 = brutal).")
                .defineInRange("drainMultiplier", 1.0D, 0.1D, 5.0D);
        HALLUCINATIONS = b.comment("Sons e eventos falsos quando a sanidade esta baixa.")
                .define("hallucinations", true);
        JUMPSCARES = b.comment("Permite o susto na tela quando o Espreitador te acerta.")
                .define("jumpscares", true);
        STALKER_NATURAL_SPAWN = b.comment("O Espreitador pode nascer naturalmente no escuro.")
                .define("stalkerNaturalSpawn", true);
        b.pop();
        SPEC = b.build();
    }
}
