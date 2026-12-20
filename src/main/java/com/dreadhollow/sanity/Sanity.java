package com.dreadhollow.sanity;

import com.dreadhollow.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/** Dados de sanidade do jogador (0..100), guardados no NBT persistente e sincronizados com o cliente. */
public final class Sanity {
    public static final float MAX = 100.0F;
    private static final String KEY = "dreadhollow_sanity";

    private Sanity() {}

    public static float get(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.contains(KEY) ? data.getFloat(KEY) : MAX;
    }

    public static void set(ServerPlayer player, float value) {
        float v = Mth.clamp(value, 0.0F, MAX);
        player.getPersistentData().putFloat(KEY, v);
        ModNetwork.sendSanity(player, v);
    }

    public static void add(ServerPlayer player, float delta) {
        set(player, get(player) + delta);
    }

    /** O jogador esta olhando de frente para essa entidade, com linha de visao livre? */
    public static boolean isWatchedBy(LivingEntity entity, Player player) {
        if (player.isSpectator() || player.hasEffect(MobEffects.BLINDNESS)) {
            return false;
        }
        Vec3 toEntity = entity.getEyePosition().subtract(player.getEyePosition());
        double dist = toEntity.length();
        if (dist > 64.0D || dist < 0.001D) {
            return dist < 0.001D;
        }
        double dot = player.getViewVector(1.0F).dot(toEntity.scale(1.0D / dist));
        return dot > 0.5D && player.hasLineOfSight(entity);
    }
}
